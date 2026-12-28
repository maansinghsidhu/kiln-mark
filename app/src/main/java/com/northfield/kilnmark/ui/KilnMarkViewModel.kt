package com.northfield.kilnmark.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.kilnmark.KilnMarkApp
import com.northfield.kilnmark.MainActivity
import com.northfield.kilnmark.data.ai.MacroDecodeReport
import com.northfield.kilnmark.data.billing.BillingUiState
import com.northfield.kilnmark.data.export.ProvenancePdfGenerator
import com.northfield.kilnmark.data.local.EstateLotEntity
import com.northfield.kilnmark.data.local.MakerBookmarkEntity
import com.northfield.kilnmark.data.local.ThriftFindEntity
import com.northfield.kilnmark.data.sync.CloudSyncState
import com.northfield.kilnmark.domain.AtlasMode
import com.northfield.kilnmark.domain.CategoryFlipMetric
import com.northfield.kilnmark.domain.DecodedAssayResult
import com.northfield.kilnmark.domain.DecodedDiamondResult
import com.northfield.kilnmark.domain.DiamondClass
import com.northfield.kilnmark.domain.ExportFormatter
import com.northfield.kilnmark.domain.FlipCalculationInput
import com.northfield.kilnmark.domain.FlipCalculationResult
import com.northfield.kilnmark.domain.FlipMarginCalculator
import com.northfield.kilnmark.domain.ItemCategory
import com.northfield.kilnmark.domain.MotifCategory
import com.northfield.kilnmark.domain.PlatformPreset
import com.northfield.kilnmark.domain.PorcelainBackstampEngine
import com.northfield.kilnmark.domain.SilverAssayEngine
import com.northfield.kilnmark.widget.KilnMarkGlanceWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

enum class ActiveSheet {
    NONE,
    STAMP_MATRIX,
    FLIP_AND_LOG,
    AI_MACRO,
    WATCHLIST,
    SETTINGS,
    PAYWALL,
}

enum class MatrixTab {
    DATE_LETTERS,
    ELECTROPLATE,
    PORCELAIN_MOTIFS,
    KILN_CODES,
}

data class KilnMarkUiState(
    val mode: AtlasMode = AtlasMode.SILVER_ASSAY,
    val selectedOfficeId: String = "london",
    val selectedYear: Int = 1887,
    val diamondClass: DiamondClass = DiamondClass.CLASS_IV_EARTHENWARE,
    val diamondMonth: Int = 5,
    val diamondDay: Int = 14,
    val diamondParcel: Int = 3,
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val matrixTab: MatrixTab = MatrixTab.DATE_LETTERS,
    val selectedMotifFilter: MotifCategory? = null,
    val matrixQuery: String = "",
    val rdNumberInput: String = "215400",
    val wedgwoodCodeInput: String = "WJL",
    val flipPurchaseText: String = "18",
    val flipSaleText: String = "95",
    val flipShippingText: String = "9",
    val flipRestorationText: String = "0",
    val flipPlatform: PlatformPreset = PlatformPreset.EBAY,
    val selectedPhotoUri: String? = null,
    val macroBitmap: Bitmap? = null,
    val macroHintText: String = "",
    val isAiDecoding: Boolean = false,
    val macroReport: MacroDecodeReport? = null,
    val watchMakerInput: String = "",
    val watchMaxPriceText: String = "45",
    val useDynamicColor: Boolean = false,
    val finds: List<ThriftFindEntity> = emptyList(),
    val bookmarks: List<MakerBookmarkEntity> = emptyList(),
    val estateLots: List<EstateLotEntity> = emptyList(),
    val billing: BillingUiState = BillingUiState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val snackbarMessage: String? = null,
    val latestPdfFile: File? = null,
) {
    val decodedAssay: DecodedAssayResult
        get() = SilverAssayEngine.decodeByOfficeAndYear(selectedOfficeId, selectedYear)

    val decodedDiamond: DecodedDiamondResult
        get() = PorcelainBackstampEngine.decodeDiamondForYear(
            year = selectedYear,
            monthNumber = diamondMonth,
            dayOfMonth = diamondDay,
            parcelNumber = diamondParcel,
            diamondClass = diamondClass,
        )

    val flipCalculation: FlipCalculationResult
        get() = FlipMarginCalculator.calculate(
            FlipCalculationInput(
                purchasePrice = flipPurchaseText.toDoubleOrNull() ?: 0.0,
                expectedSalePrice = flipSaleText.toDoubleOrNull() ?: 0.0,
                platformFeePercent = flipPlatform.feePercent,
                shippingAndPackingCost = flipShippingText.toDoubleOrNull() ?: 0.0,
                restorationCost = flipRestorationText.toDoubleOrNull() ?: 0.0,
            ),
        )

    val categoryAnalytics: List<CategoryFlipMetric>
        get() = ItemCategory.entries.map { cat ->
            val matching = finds.filter { it.toCategory() == cat }
            val invested = matching.sumOf { it.purchasePrice + it.shippingCost }
            val estVal = matching.sumOf { it.estimatedValue }
            val net = matching.sumOf {
                FlipMarginCalculator.calculate(
                    FlipCalculationInput(
                        purchasePrice = it.purchasePrice,
                        expectedSalePrice = it.estimatedValue,
                        platformFeePercent = it.platformFeePercent,
                        shippingAndPackingCost = it.shippingCost,
                    ),
                ).netProfit
            }
            CategoryFlipMetric(
                category = cat,
                itemCount = matching.size,
                totalInvested = invested,
                totalEstimatedValue = estVal,
                estimatedNetProfit = net,
            )
        }
}

class KilnMarkViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {
    private val app = application as KilnMarkApp
    private val dao = app.database.kilnMarkDao()
    private val prefs = app.preferences
    private val billing = app.billingRepository
    private val aiDecoder = app.aiDecoder
    private val cloudSync = app.cloudSyncRepository

    private val mutableState = MutableStateFlow(
        KilnMarkUiState(
            mode = savedStateHandle.get<String>(KEY_MODE)?.let {
                AtlasMode.entries.firstOrNull { m -> m.name == it }
            } ?: AtlasMode.SILVER_ASSAY,
            selectedOfficeId = savedStateHandle.get<String>(KEY_OFFICE) ?: "london",
            selectedYear = savedStateHandle.get<Int>(KEY_YEAR) ?: 1887,
            diamondClass = savedStateHandle.get<String>(KEY_DIAMOND_CLASS)?.let {
                DiamondClass.entries.firstOrNull { d -> d.name == it }
            } ?: DiamondClass.CLASS_IV_EARTHENWARE,
            activeSheet = savedStateHandle.get<String>(KEY_SHEET)?.let {
                ActiveSheet.entries.firstOrNull { s -> s.name == it }
            } ?: ActiveSheet.NONE,
            matrixTab = savedStateHandle.get<String>(KEY_MATRIX_TAB)?.let {
                MatrixTab.entries.firstOrNull { t -> t.name == it }
            } ?: MatrixTab.DATE_LETTERS,
            rdNumberInput = savedStateHandle.get<String>(KEY_RD_INPUT) ?: "215400",
            wedgwoodCodeInput = savedStateHandle.get<String>(KEY_WEDGWOOD) ?: "WJL",
            flipPurchaseText = savedStateHandle.get<String>(KEY_FLIP_PURCHASE) ?: "18",
            flipSaleText = savedStateHandle.get<String>(KEY_FLIP_SALE) ?: "95",
            flipShippingText = savedStateHandle.get<String>(KEY_FLIP_SHIPPING) ?: "9",
            flipPlatform = savedStateHandle.get<String>(KEY_FLIP_PLATFORM)?.let {
                PlatformPreset.entries.firstOrNull { p -> p.name == it }
            } ?: PlatformPreset.EBAY,
            macroHintText = savedStateHandle.get<String>(KEY_MACRO_HINT) ?: "",
        ),
    )
    val uiState: StateFlow<KilnMarkUiState> = mutableState.asStateFlow()

    init {
        billing.start()
        cloudSync.refreshAuthState()
        restorePersistedCursorIfFresh()
        observeStreams()
    }

    private fun restorePersistedCursorIfFresh() {
        if (savedStateHandle.contains(KEY_MODE)) return
        viewModelScope.launch {
            val snap = prefs.snapshot()
            val mode = AtlasMode.entries.firstOrNull { it.name == snap.selectedMode }
                ?: AtlasMode.SILVER_ASSAY
            mutableState.update {
                it.copy(
                    mode = mode,
                    selectedOfficeId = snap.selectedOfficeId,
                    selectedYear = snap.selectedYear,
                )
            }
        }
    }

    private fun observeStreams() {
        viewModelScope.launch {
            val prefsFlow = prefs.preferencesFlow
            val findsFlow = dao.observeFinds()
            val bookmarksFlow = dao.observeBookmarks()
            val lotsFlow = dao.observeEstateLots()

            combine(
                prefsFlow,
                findsFlow,
                bookmarksFlow,
                lotsFlow,
                billing.state,
            ) { userPrefs, finds, bookmarks, lots, billingState ->
                PrefBundle(userPrefs, finds, bookmarks, lots, billingState)
            }.combine(cloudSync.state) { bundle, syncState ->
                bundle to syncState
            }.collect { (bundle, syncState) ->
                billing.setDebugProPreview(bundle.userPrefs.debugProPreview)
                mutableState.update { current ->
                    current.copy(
                        useDynamicColor = bundle.userPrefs.useDynamicColor,
                        finds = bundle.finds,
                        bookmarks = bundle.bookmarks,
                        estateLots = bundle.lots,
                        billing = bundle.billingState,
                        cloudSync = syncState,
                    )
                }
            }
        }
    }

    fun onResume() {
        billing.refreshPurchases()
        cloudSync.refreshAuthState()
    }

    fun handleShortcutAction(action: String?) {
        when (action) {
            MainActivity.ACTION_MACRO_SCAN -> openSheet(ActiveSheet.AI_MACRO)
            MainActivity.ACTION_STAMP_MATRIX -> openSheet(ActiveSheet.STAMP_MATRIX)
        }
    }

    fun selectMode(mode: AtlasMode) {
        savedStateHandle[KEY_MODE] = mode.name
        val clampedYear = if (mode == AtlasMode.PORCELAIN_DIAMOND) {
            mutableState.value.selectedYear.coerceIn(1842, 1883)
        } else {
            mutableState.value.selectedYear.coerceIn(1824, 1999)
        }
        savedStateHandle[KEY_YEAR] = clampedYear
        mutableState.update { it.copy(mode = mode, selectedYear = clampedYear) }
        persistCursor()
    }

    fun selectOffice(officeId: String) {
        savedStateHandle[KEY_OFFICE] = officeId
        mutableState.update { it.copy(selectedOfficeId = officeId) }
        persistCursor()
    }

    fun selectYear(year: Int) {
        val currentMode = mutableState.value.mode
        val clamped = if (currentMode == AtlasMode.PORCELAIN_DIAMOND) {
            year.coerceIn(1842, 1883)
        } else {
            year.coerceIn(1824, 1999)
        }
        savedStateHandle[KEY_YEAR] = clamped
        mutableState.update { it.copy(selectedYear = clamped) }
        persistCursor()
    }

    fun scrubDeltaYears(delta: Int) {
        if (delta != 0) {
            selectYear(mutableState.value.selectedYear + delta)
        }
    }

    fun selectDiamondClass(diamondClass: DiamondClass) {
        savedStateHandle[KEY_DIAMOND_CLASS] = diamondClass.name
        mutableState.update { it.copy(diamondClass = diamondClass) }
    }

    fun selectDiamondMonth(month: Int) {
        mutableState.update { it.copy(diamondMonth = month.coerceIn(1, 12)) }
    }

    fun selectDiamondDay(day: Int) {
        mutableState.update { it.copy(diamondDay = day.coerceIn(1, 31)) }
    }

    fun openSheet(sheet: ActiveSheet) {
        savedStateHandle[KEY_SHEET] = sheet.name
        mutableState.update { it.copy(activeSheet = sheet) }
    }

    fun selectMatrixTab(tab: MatrixTab) {
        savedStateHandle[KEY_MATRIX_TAB] = tab.name
        mutableState.update { it.copy(matrixTab = tab) }
    }

    fun updateMatrixQuery(query: String) {
        mutableState.update { it.copy(matrixQuery = query) }
    }

    fun selectMotifFilter(motif: MotifCategory?) {
        mutableState.update { it.copy(selectedMotifFilter = motif) }
    }

    fun updateRdNumberInput(value: String) {
        val clean = value.filter { ch -> ch.isDigit() }.take(8)
        savedStateHandle[KEY_RD_INPUT] = clean
        mutableState.update { it.copy(rdNumberInput = clean) }
    }

    fun updateWedgwoodCodeInput(value: String) {
        val clean = value.uppercase().filter { ch -> ch.isLetter() }.take(3)
        savedStateHandle[KEY_WEDGWOOD] = clean
        mutableState.update { it.copy(wedgwoodCodeInput = clean) }
    }

    fun snapToAssayYear(officeId: String, year: Int) {
        selectMode(AtlasMode.SILVER_ASSAY)
        selectOffice(officeId)
        selectYear(year)
        openSheet(ActiveSheet.NONE)
    }

    fun updateFlipField(
        purchase: String? = null,
        sale: String? = null,
        shipping: String? = null,
        restoration: String? = null,
        platform: PlatformPreset? = null,
    ) {
        if (purchase != null) savedStateHandle[KEY_FLIP_PURCHASE] = purchase
        if (sale != null) savedStateHandle[KEY_FLIP_SALE] = sale
        if (shipping != null) savedStateHandle[KEY_FLIP_SHIPPING] = shipping
        if (platform != null) savedStateHandle[KEY_FLIP_PLATFORM] = platform.name
        mutableState.update { cur ->
            cur.copy(
                flipPurchaseText = purchase ?: cur.flipPurchaseText,
                flipSaleText = sale ?: cur.flipSaleText,
                flipShippingText = shipping ?: cur.flipShippingText,
                flipRestorationText = restoration ?: cur.flipRestorationText,
                flipPlatform = platform ?: cur.flipPlatform,
            )
        }
    }

    fun attachPhotoUri(uri: Uri?) {
        mutableState.update { it.copy(selectedPhotoUri = uri?.toString()) }
    }

    fun logCurrentAtlasFind() {
        val state = mutableState.value
        val calc = state.flipCalculation
        val purchase = state.flipPurchaseText.toDoubleOrNull() ?: 0.0
        val sale = state.flipSaleText.toDoubleOrNull() ?: 0.0
        val shipping = state.flipShippingText.toDoubleOrNull() ?: 0.0

        val entity = if (state.mode == AtlasMode.SILVER_ASSAY) {
            val assay = state.decodedAssay
            ThriftFindEntity(
                id = UUID.randomUUID().toString(),
                title = "${assay.office.name} ${assay.dateLetter} (${assay.year}) Silver Piece",
                category = ItemCategory.SILVER.name,
                makerName = "${assay.office.name} Assay",
                origin = "${assay.office.name}, ${assay.office.region}",
                yearStart = assay.year,
                yearEnd = assay.year,
                dateLetterOrCode = assay.dateLetter,
                purityOrBody = assay.purity.displayLabel,
                purchasePrice = purchase,
                estimatedValue = sale,
                platformFeePercent = state.flipPlatform.feePercent,
                shippingCost = shipping,
                notes = assay.dutyMarkNote,
                photoUri = state.selectedPhotoUri,
                reproductionWarning = if (assay.isEstimatedCycle) "Cycle boundary estimated" else "",
                updatedAtMillis = System.currentTimeMillis(),
            )
        } else {
            val dia = state.decodedDiamond
            ThriftFindEntity(
                id = UUID.randomUUID().toString(),
                title = "Porcelain Rd. ${dia.monthName.take(3)} ${dia.dayOfMonth}, ${dia.year}",
                category = ItemCategory.PORCELAIN.name,
                makerName = "British Registered Pattern",
                origin = "Staffordshire / England",
                yearStart = dia.year,
                yearEnd = dia.year,
                dateLetterOrCode = "Class ${dia.diamondClass.roman} · ${dia.yearCode}/${dia.monthCode}",
                purityOrBody = dia.diamondClass.label,
                purchasePrice = purchase,
                estimatedValue = sale,
                platformFeePercent = state.flipPlatform.feePercent,
                shippingCost = shipping,
                notes = dia.ambiguityNote ?: "Patent Office Registration Diamond verified.",
                photoUri = state.selectedPhotoUri,
                reproductionWarning = dia.ambiguityNote.orEmpty(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        }

        viewModelScope.launch {
            dao.upsertFind(entity)
            KilnMarkGlanceWidget.refreshAll(app.applicationContext)
            val formattedNet = String.format(java.util.Locale.US, "%.2f", calc.netProfit)
            mutableState.update {
                it.copy(snackbarMessage = "Logged find (Net $$formattedNet)")
            }
        }
    }

    fun deleteFind(id: String) {
        viewModelScope.launch {
            dao.deleteFindById(id)
            KilnMarkGlanceWidget.refreshAll(app.applicationContext)
        }
    }

    fun setMacroBitmap(bitmap: Bitmap?, hint: String? = null) {
        mutableState.update { cur ->
            cur.copy(
                macroBitmap = bitmap,
                macroHintText = hint ?: cur.macroHintText,
            )
        }
    }

    fun updateMacroHint(hint: String) {
        savedStateHandle[KEY_MACRO_HINT] = hint
        mutableState.update { it.copy(macroHintText = hint) }
    }

    fun runAiMacroDecode() {
        val state = mutableState.value
        if (!state.billing.isProUnlocked) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        viewModelScope.launch {
            mutableState.update { it.copy(isAiDecoding = true) }
            val report = aiDecoder.decodeHallmark(state.macroBitmap, state.macroHintText)
            mutableState.update {
                it.copy(
                    isAiDecoding = false,
                    macroReport = report,
                )
            }
        }
    }

    fun saveAiReportToLedger() {
        val state = mutableState.value
        val report = state.macroReport ?: return
        val category = ItemCategory.entries.firstOrNull { it.name == report.category }
            ?: ItemCategory.SILVER
        val entity = ThriftFindEntity(
            id = UUID.randomUUID().toString(),
            title = "${report.maker} (${report.markCode})",
            category = category.name,
            makerName = report.maker,
            origin = report.assayCityOrKiln,
            yearStart = report.yearWindowStart,
            yearEnd = report.yearWindowEnd,
            dateLetterOrCode = report.markCode,
            purityOrBody = report.purityOrBody,
            purchasePrice = state.flipPurchaseText.toDoubleOrNull() ?: 20.0,
            estimatedValue = state.flipSaleText.toDoubleOrNull() ?: 110.0,
            platformFeePercent = state.flipPlatform.feePercent,
            shippingCost = state.flipShippingText.toDoubleOrNull() ?: 9.0,
            notes = report.appraisalGuidance,
            photoUri = state.selectedPhotoUri,
            reproductionWarning = "${report.reproductionRisk}: ${report.reproductionNotes}",
            updatedAtMillis = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            dao.upsertFind(entity)
            KilnMarkGlanceWidget.refreshAll(app.applicationContext)
            mutableState.update { it.copy(snackbarMessage = "Saved AI Macro find to ledger.") }
        }
    }

    fun exportEstatePdf(onReady: (File) -> Unit) {
        val state = mutableState.value
        if (!state.billing.isProUnlocked) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        viewModelScope.launch {
            val file = ProvenancePdfGenerator.generateDossierPdf(
                context = app.applicationContext,
                finds = state.finds,
                cropBitmap = state.macroBitmap,
            )
            mutableState.update {
                it.copy(
                    latestPdfFile = file,
                    snackbarMessage = "Generated Estate Appraisal PDF (${file.name}).",
                )
            }
            onReady(file)
        }
    }

    fun buildCsvExport(): String = ExportFormatter.toCsv(mutableState.value.finds.map { it.toExportable() })

    fun buildPlainTextExport(): String =
        ExportFormatter.toPlainTextSummary(mutableState.value.finds.map { it.toExportable() })

    fun buildBackupJson(): String =
        ExportFormatter.toBackupJson(
            finds = mutableState.value.finds.map { it.toExportable() },
            nowMillis = System.currentTimeMillis(),
        )

    fun importBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val bytes = withContext(Dispatchers.IO) {
                readBoundedBytes(uri, ExportFormatter.MAX_IMPORT_BYTES + 1)
            }
            if (bytes != null) {
                importBackupJson(bytes)
            } else {
                mutableState.update { it.copy(snackbarMessage = "Could not open backup file.") }
            }
        }
    }

    private fun readBoundedBytes(uri: Uri, maxBytes: Int): ByteArray? =
        runCatching {
            app.contentResolver.openInputStream(uri)?.use { input ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0
                while (total < maxBytes) {
                    val read = input.read(buf, 0, minOf(buf.size, maxBytes - total))
                    if (read <= 0) break
                    out.write(buf, 0, read)
                    total += read
                }
                out.toByteArray()
            }
        }.getOrNull()

    fun importBackupJson(rawBytes: ByteArray) {
        viewModelScope.launch {
            val parsed = ExportFormatter.parseBackupJson(rawBytes)
            parsed.onSuccess { list ->
                dao.upsertFinds(list.map { ThriftFindEntity.fromExportable(it) })
                KilnMarkGlanceWidget.refreshAll(app.applicationContext)
                mutableState.update { it.copy(snackbarMessage = "Imported ${list.size} finds cleanly.") }
            }.onFailure { err ->
                mutableState.update { it.copy(snackbarMessage = err.message ?: "Import failed.") }
            }
        }
    }

    fun updateWatchInputs(name: String? = null, maxPrice: String? = null) {
        mutableState.update {
            it.copy(
                watchMakerInput = name ?: it.watchMakerInput,
                watchMaxPriceText = maxPrice ?: it.watchMaxPriceText,
            )
        }
    }

    fun addMakerBookmark(prefillName: String? = null, prefillOrigin: String? = null) {
        val state = mutableState.value
        if (!state.billing.isProUnlocked) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        val name = (prefillName ?: state.watchMakerInput).trim()
        if (name.isEmpty()) return
        val maxPrice = state.watchMaxPriceText.toDoubleOrNull() ?: 50.0
        val entity = MakerBookmarkEntity(
            id = UUID.randomUUID().toString(),
            makerName = name,
            category = if (state.mode == AtlasMode.SILVER_ASSAY) {
                ItemCategory.SILVER.name
            } else {
                ItemCategory.PORCELAIN.name
            },
            origin = prefillOrigin ?: state.decodedAssay.office.name,
            eraSummary = "${state.selectedYear} era",
            watchMaxPrice = maxPrice,
            notes = "Target max buy $$maxPrice",
            createdAtMillis = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            dao.upsertBookmark(entity)
            mutableState.update {
                it.copy(
                    watchMakerInput = "",
                    snackbarMessage = "Added $name to Watchlist.",
                )
            }
        }
    }

    fun deleteBookmark(id: String) {
        viewModelScope.launch { dao.deleteBookmarkById(id) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefs.setUseDynamicColor(enabled) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setDebugProPreview(enabled)
            billing.setDebugProPreview(enabled)
        }
    }

    fun launchBillingPlan(activity: Activity, productId: String) {
        billing.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billing.restorePurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSync.signInWithGoogle(activity)
        }
    }

    fun signOut() {
        cloudSync.signOut()
    }

    fun syncCloudNow() {
        val state = mutableState.value
        if (!state.billing.isProUnlocked) {
            openSheet(ActiveSheet.PAYWALL)
            return
        }
        viewModelScope.launch {
            val result = cloudSync.syncRecords(state.finds, state.bookmarks, state.estateLots)
            result.onSuccess { count ->
                prefs.updateLastSync(System.currentTimeMillis())
                mutableState.update { it.copy(snackbarMessage = "Synced $count records.") }
            }.onFailure { err ->
                mutableState.update { it.copy(snackbarMessage = err.message) }
            }
        }
    }

    fun clearSnackbar() {
        mutableState.update { it.copy(snackbarMessage = null) }
        billing.clearStatusMessage()
    }

    private fun persistCursor() {
        val st = mutableState.value
        viewModelScope.launch {
            prefs.saveAtlasCursor(st.selectedOfficeId, st.selectedYear, st.mode.name)
        }
    }

    private data class PrefBundle(
        val userPrefs: com.northfield.kilnmark.data.prefs.UserPreferencesState,
        val finds: List<ThriftFindEntity>,
        val bookmarks: List<MakerBookmarkEntity>,
        val lots: List<EstateLotEntity>,
        val billingState: BillingUiState,
    )

    companion object {
        private const val KEY_MODE = "kiln_mode"
        private const val KEY_OFFICE = "kiln_office"
        private const val KEY_YEAR = "kiln_year"
        private const val KEY_DIAMOND_CLASS = "kiln_diamond_class"
        private const val KEY_SHEET = "kiln_sheet"
        private const val KEY_MATRIX_TAB = "kiln_matrix_tab"
        private const val KEY_RD_INPUT = "kiln_rd_input"
        private const val KEY_WEDGWOOD = "kiln_wedgwood"
        private const val KEY_FLIP_PURCHASE = "kiln_flip_purchase"
        private const val KEY_FLIP_SALE = "kiln_flip_sale"
        private const val KEY_FLIP_SHIPPING = "kiln_flip_shipping"
        private const val KEY_FLIP_PLATFORM = "kiln_flip_platform"
        private const val KEY_MACRO_HINT = "kiln_macro_hint"
    }
}
