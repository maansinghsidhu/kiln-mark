package com.northfield.kilnmark.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.kilnmark.BuildConfig
import com.northfield.kilnmark.data.local.EstateLotEntity
import com.northfield.kilnmark.data.local.MakerBookmarkEntity
import com.northfield.kilnmark.data.local.ThriftFindEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val userUid: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
)

class CloudSyncRepository(private val context: Context) {
    private val mutableState = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = mutableState.asStateFlow()

    fun refreshAuthState() {
        val ready = isFirebaseAvailable()
        if (!ready) {
            mutableState.update {
                it.copy(
                    isFirebaseConfigured = false,
                    isSignedIn = false,
                    userEmail = null,
                    userUid = null,
                )
            }
            return
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        mutableState.update {
            it.copy(
                isFirebaseConfigured = true,
                isSignedIn = user != null,
                userEmail = user?.email,
                userUid = user?.uid,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isFirebaseAvailable()) {
            val msg = "Firebase cloud config unavailable in offline/CI build."
            mutableState.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        val webClientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (webClientIdRes == 0) {
            val msg = "Google OAuth Web Client ID not configured in google-services.json yet."
            mutableState.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        val webClientId = context.getString(webClientIdRes)
        return@withContext runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = credentialManager.getCredential(activity, request)
            val cred = response.credential
            if (cred !is CustomCredential ||
                cred.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                throw IllegalStateException("Unexpected credential type returned.")
            }
            val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val auth = getTenantAuth() ?: throw IllegalStateException("FirebaseAuth unavailable")
            auth.signInWithCredential(firebaseCred).await()
            refreshAuthState()
            mutableState.update { it.copy(statusMessage = "Signed in to KilnMark cloud vault.") }
        }.onFailure { err ->
            mutableState.update {
                it.copy(statusMessage = err.message ?: "Google Sign-In failed.")
            }
        }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
        refreshAuthState()
        mutableState.update { it.copy(statusMessage = "Signed out of cloud sync.") }
    }

    suspend fun syncRecords(
        finds: List<ThriftFindEntity>,
        bookmarks: List<MakerBookmarkEntity>,
        lots: List<EstateLotEntity>,
    ): Result<Int> = withContext(Dispatchers.IO) {
        if (!isFirebaseAvailable()) {
            val msg = "Offline mode: local Room ledger saved. Cloud sync requires Play Firebase config."
            mutableState.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        val auth = getTenantAuth()
        val uid = auth?.currentUser?.uid
        if (uid == null) {
            val msg = "Sign in with Google first to sync records to your private cloud vault."
            mutableState.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        mutableState.update { it.copy(isSyncing = true, statusMessage = null) }
        return@withContext runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            var count = 0
            for (find in finds) {
                val payload = mapOf(
                    "id" to find.id,
                    "title" to find.title,
                    "category" to find.category,
                    "makerName" to find.makerName,
                    "origin" to find.origin,
                    "yearStart" to find.yearStart,
                    "yearEnd" to find.yearEnd,
                    "dateLetterOrCode" to find.dateLetterOrCode,
                    "purityOrBody" to find.purityOrBody,
                    "purchasePrice" to find.purchasePrice,
                    "estimatedValue" to find.estimatedValue,
                    "platformFeePercent" to find.platformFeePercent,
                    "shippingCost" to find.shippingCost,
                    "notes" to find.notes,
                    "reproductionWarning" to find.reproductionWarning,
                    "updatedAtMillis" to find.updatedAtMillis,
                )
                db.collection("users").document(uid)
                    .collection("records").document("thrift_finds")
                    .collection("items").document(find.id)
                    .set(payload, SetOptions.merge())
                    .await()
                count++
            }
            for (bm in bookmarks) {
                val payload = mapOf(
                    "id" to bm.id,
                    "makerName" to bm.makerName,
                    "category" to bm.category,
                    "origin" to bm.origin,
                    "eraSummary" to bm.eraSummary,
                    "watchMaxPrice" to bm.watchMaxPrice,
                    "notes" to bm.notes,
                    "createdAtMillis" to bm.createdAtMillis,
                )
                db.collection("users").document(uid)
                    .collection("records").document("maker_bookmarks")
                    .collection("items").document(bm.id)
                    .set(payload, SetOptions.merge())
                    .await()
                count++
            }
            for (lot in lots) {
                val payload = mapOf(
                    "id" to lot.id,
                    "lotName" to lot.lotName,
                    "clientName" to lot.clientName,
                    "itemCount" to lot.itemCount,
                    "totalPurchaseCost" to lot.totalPurchaseCost,
                    "totalEstimatedValue" to lot.totalEstimatedValue,
                    "notes" to lot.notes,
                    "updatedAtMillis" to lot.updatedAtMillis,
                )
                db.collection("users").document(uid)
                    .collection("records").document("estate_lots")
                    .collection("items").document(lot.id)
                    .set(payload, SetOptions.merge())
                    .await()
                count++
            }
            mutableState.update {
                it.copy(isSyncing = false, statusMessage = "Synced $count records to cloud vault.")
            }
            count
        }.onFailure { err ->
            mutableState.update {
                it.copy(isSyncing = false, statusMessage = err.message ?: "Cloud sync failed.")
            }
        }
    }

    private fun isFirebaseAvailable(): Boolean {
        return runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
    }

    private fun getTenantAuth(): FirebaseAuth? {
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }
}
