package com.northfield.kilnmark.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.kilnmark.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BillingPlanType {
    MONTHLY,
    YEARLY,
    LIFETIME,
}

data class ProPlanDisplay(
    val productId: String,
    val planType: BillingPlanType,
    val fallbackPrice: String,
    val formattedPrice: String,
    val isBestValue: Boolean,
)

data class BillingUiState(
    val isPlayConnected: Boolean = false,
    val hasPlayProEntitlement: Boolean = false,
    val isDebugProPreview: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val activePlanId: String? = null,
    val statusMessage: String? = null,
    val plans: List<ProPlanDisplay> = defaultPlans(),
) {
    val isProUnlocked: Boolean
        get() = hasPlayProEntitlement ||
            (isDebugProPreview && (BuildConfig.DEBUG || !BuildConfig.BILLING_ENABLED))

    companion object {
        const val SKU_MONTHLY = "kilnmark_pro_monthly"
        const val SKU_YEARLY = "kilnmark_pro_yearly"
        const val SKU_LIFETIME = "kilnmark_pro_lifetime"

        fun defaultPlans(): List<ProPlanDisplay> = listOf(
            ProPlanDisplay(
                productId = SKU_YEARLY,
                planType = BillingPlanType.YEARLY,
                fallbackPrice = "$29.99 / yr",
                formattedPrice = "$29.99 / yr",
                isBestValue = true,
            ),
            ProPlanDisplay(
                productId = SKU_MONTHLY,
                planType = BillingPlanType.MONTHLY,
                fallbackPrice = "$4.99 / mo",
                formattedPrice = "$4.99 / mo",
                isBestValue = false,
            ),
            ProPlanDisplay(
                productId = SKU_LIFETIME,
                planType = BillingPlanType.LIFETIME,
                fallbackPrice = "$54.99 once",
                formattedPrice = "$54.99 once",
                isBestValue = false,
            ),
        )
    }
}

class BillingRepository(
    context: Context,
    initialDebugPreview: Boolean = false,
) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val mutableState = MutableStateFlow(
        BillingUiState(isDebugProPreview = initialDebugPreview),
    )
    val state: StateFlow<BillingUiState> = mutableState.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    fun start() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            mutableState.update { it.copy(isPlayConnected = true) }
                            queryCatalogAndPurchases()
                        } else {
                            mutableState.update {
                                it.copy(
                                    isPlayConnected = false,
                                    statusMessage = null,
                                )
                            }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        mutableState.update { it.copy(isPlayConnected = false) }
                    }
                },
            )
        }
    }

    fun refreshPurchases() {
        if (!billingClient.isReady) {
            start()
            return
        }
        queryActivePurchases()
    }

    fun setDebugProPreview(enabled: Boolean) {
        mutableState.update { it.copy(isDebugProPreview = enabled) }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsMap[productId]
        if (!billingClient.isReady || details == null) {
            mutableState.update {
                it.copy(
                    statusMessage = "Google Play Billing unavailable offline. Use Pro Preview to test Pro features.",
                )
            }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            mutableState.update {
                it.copy(statusMessage = "Purchase could not start (${result.debugMessage}).")
            }
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            mutableState.update {
                it.copy(statusMessage = "Connect to Google Play to restore prior purchases.")
            }
            start()
            return
        }
        queryActivePurchases(announceRestore = true)
    }

    fun clearStatusMessage() {
        mutableState.update { it.copy(statusMessage = null) }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (!purchases.isNullOrEmpty()) {
                    processPurchases(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                mutableState.update { it.copy(statusMessage = "Purchase cancelled.") }
            }
            else -> {
                mutableState.update {
                    it.copy(statusMessage = "Play Billing status: ${result.debugMessage}")
                }
            }
        }
    }

    private fun queryCatalogAndPurchases() {
        querySubsDetails()
        queryInAppDetails()
        queryActivePurchases()
    }

    private fun querySubsDetails() {
        val products = listOf(BillingUiState.SKU_MONTHLY, BillingUiState.SKU_YEARLY).map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
        billingClient.queryProductDetailsAsync(params) { result, productList ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val list = productList.productDetailsList
                list.forEach { details -> productDetailsMap[details.productId] = details }
                updateFormattedPrices()
            }
        }
    }

    private fun queryInAppDetails() {
        val products = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingUiState.SKU_LIFETIME)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        )
        val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
        billingClient.queryProductDetailsAsync(params) { result, productList ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val list = productList.productDetailsList
                list.forEach { details -> productDetailsMap[details.productId] = details }
                updateFormattedPrices()
            }
        }
    }

    private fun updateFormattedPrices() {
        mutableState.update { current ->
            val updatedPlans = current.plans.map { plan ->
                val details = productDetailsMap[plan.productId]
                val livePrice = when (plan.planType) {
                    BillingPlanType.LIFETIME ->
                        details?.oneTimePurchaseOfferDetails?.formattedPrice
                    BillingPlanType.MONTHLY, BillingPlanType.YEARLY ->
                        details?.subscriptionOfferDetails?.firstOrNull()
                            ?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice
                }
                plan.copy(formattedPrice = livePrice ?: plan.fallbackPrice)
            }
            current.copy(plans = updatedPlans)
        }
    }

    private fun queryActivePurchases(announceRestore: Boolean = false) {
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsParams) { subsRes, subsList ->
            billingClient.queryPurchasesAsync(inAppParams) { inAppRes, inAppList ->
                val bothOk = subsRes.responseCode == BillingClient.BillingResponseCode.OK &&
                    inAppRes.responseCode == BillingClient.BillingResponseCode.OK
                if (bothOk) {
                    val combined = subsList + inAppList
                    processPurchases(combined)
                    if (announceRestore) {
                        val msg = if (combined.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }) {
                            "Restored active Google Play Pro purchase."
                        } else {
                            "No active Google Play Pro purchases found."
                        }
                        mutableState.update { it.copy(statusMessage = msg) }
                    }
                } else if (announceRestore) {
                    mutableState.update {
                        it.copy(statusMessage = "Could not verify Google Play purchases right now.")
                    }
                }
            }
        }
    }

    internal fun processPurchases(purchases: List<Purchase>) {
        var hasPurchased = false
        var hasPending = false
        var activeSku: String? = null

        for (purchase in purchases) {
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    hasPurchased = true
                    activeSku = purchase.products.firstOrNull()
                    if (!purchase.isAcknowledged) {
                        acknowledgePurchase(purchase.purchaseToken)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    hasPending = true
                }
            }
        }

        mutableState.update { current ->
            current.copy(
                hasPlayProEntitlement = hasPurchased,
                hasPendingPurchase = hasPending && !hasPurchased,
                activePlanId = activeSku,
            )
        }
    }

    private fun acknowledgePurchase(token: String) {
        scope.launch {
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(token)
                .build()
            billingClient.acknowledgePurchase(params) { }
        }
    }
}
