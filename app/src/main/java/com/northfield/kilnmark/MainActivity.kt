package com.northfield.kilnmark

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.kilnmark.ui.ActiveSheet
import com.northfield.kilnmark.ui.KilnMarkViewModel
import com.northfield.kilnmark.ui.screens.AtlasStudioScreen
import com.northfield.kilnmark.ui.sheets.AiMacroDecoderSheet
import com.northfield.kilnmark.ui.sheets.FlipAndLogSheet
import com.northfield.kilnmark.ui.sheets.PaywallSheet
import com.northfield.kilnmark.ui.sheets.SettingsSheet
import com.northfield.kilnmark.ui.sheets.StampMatrixSheet
import com.northfield.kilnmark.ui.sheets.WatchlistAndAnalyticsSheet
import com.northfield.kilnmark.ui.theme.KilnMarkTheme

class MainActivity : ComponentActivity() {
    private val viewModel: KilnMarkViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleShortcutAction(intent?.action)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            KilnMarkTheme(useDynamicColor = state.useDynamicColor) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { testTagsAsResourceId = true },
                ) {
                    KilnMarkRoot(
                        activity = this,
                        viewModel = viewModel,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleShortcutAction(intent.action)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    companion object {
        const val ACTION_MACRO_SCAN = "com.northfield.kilnmark.ACTION_MACRO_SCAN"
        const val ACTION_STAMP_MATRIX = "com.northfield.kilnmark.ACTION_STAMP_MATRIX"
    }
}

@Composable
private fun KilnMarkRoot(
    activity: ComponentActivity,
    viewModel: KilnMarkViewModel,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val findPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        viewModel.attachPhotoUri(uri)
    }

    val macroPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val bmp = decodeBitmapFromUri(context, uri)
            viewModel.setMacroBitmap(bmp)
        }
    }

    val macroCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.setMacroBitmap(bitmap)
        }
    }

    val csvCreateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(viewModel.buildCsvExport().toByteArray(Charsets.UTF_8))
            }
        }
    }

    val jsonCreateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(viewModel.buildBackupJson().toByteArray(Charsets.UTF_8))
            }
        }
    }

    val jsonImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                input.readBytes()
            }
            if (bytes != null) {
                viewModel.importBackupJson(bytes)
            }
        }
    }

    AtlasStudioScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onSelectMode = viewModel::selectMode,
        onSelectOffice = viewModel::selectOffice,
        onSelectDiamondClass = viewModel::selectDiamondClass,
        onYearChange = viewModel::selectYear,
        onScrubDelta = viewModel::scrubDeltaYears,
        onOpenSheet = viewModel::openSheet,
        onQuickSaveFind = viewModel::logCurrentAtlasFind,
        onWatchCurrentMaker = {
            val name = if (state.mode == com.northfield.kilnmark.domain.AtlasMode.SILVER_ASSAY) {
                "${state.decodedAssay.office.name} ${state.decodedAssay.dateLetter}"
            } else {
                "Class ${state.decodedDiamond.diamondClass.roman} (${state.decodedDiamond.year})"
            }
            viewModel.addMakerBookmark(prefillName = name)
        },
    )

    when (state.activeSheet) {
        ActiveSheet.NONE -> Unit
        ActiveSheet.STAMP_MATRIX -> StampMatrixSheet(
            state = state,
            onDismiss = { viewModel.openSheet(ActiveSheet.NONE) },
            onSelectTab = viewModel::selectMatrixTab,
            onQueryChange = viewModel::updateMatrixQuery,
            onSelectMotif = viewModel::selectMotifFilter,
            onSnapToAssayYear = viewModel::snapToAssayYear,
            onRdNumberChange = viewModel::updateRdNumberInput,
            onWedgwoodCodeChange = viewModel::updateWedgwoodCodeInput,
        )
        ActiveSheet.FLIP_AND_LOG -> FlipAndLogSheet(
            state = state,
            onDismiss = { viewModel.openSheet(ActiveSheet.NONE) },
            onUpdateFlipField = viewModel::updateFlipField,
            onPickPhoto = {
                findPhotoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onLogCurrentFind = viewModel::logCurrentAtlasFind,
            onDeleteFind = viewModel::deleteFind,
            onExportCsv = { csvCreateLauncher.launch("kilnmark_finds.csv") },
            onExportPlainText = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, viewModel.buildPlainTextExport())
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share KilnMark Ledger"))
            },
            onExportPdf = {
                viewModel.exportEstatePdf { pdfFile ->
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        pdfFile,
                    )
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(intent, "Share Appraisal PDF"))
                    }
                }
            },
            onExportJson = { jsonCreateLauncher.launch("kilnmark_backup.json") },
            onImportJson = { jsonImportLauncher.launch(arrayOf("application/json")) },
        )
        ActiveSheet.AI_MACRO -> AiMacroDecoderSheet(
            state = state,
            onDismiss = { viewModel.openSheet(ActiveSheet.NONE) },
            onCaptureCamera = { macroCameraLauncher.launch(null) },
            onPickPhoto = {
                macroPhotoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onHintChange = viewModel::updateMacroHint,
            onRunDecode = viewModel::runAiMacroDecode,
            onSaveAiFind = viewModel::saveAiReportToLedger,
            onOpenPaywall = { viewModel.openSheet(ActiveSheet.PAYWALL) },
        )
        ActiveSheet.WATCHLIST -> WatchlistAndAnalyticsSheet(
            state = state,
            onDismiss = { viewModel.openSheet(ActiveSheet.NONE) },
            onUpdateWatchInputs = viewModel::updateWatchInputs,
            onAddWatch = { viewModel.addMakerBookmark() },
            onDeleteWatch = viewModel::deleteBookmark,
        )
        ActiveSheet.SETTINGS -> SettingsSheet(
            state = state,
            onDismiss = { viewModel.openSheet(ActiveSheet.NONE) },
            onOpenPaywall = { viewModel.openSheet(ActiveSheet.PAYWALL) },
            onToggleDebugProPreview = viewModel::setDebugProPreview,
            onToggleDynamicColor = viewModel::setDynamicColor,
            onSignInGoogle = { viewModel.signInWithGoogle(activity) },
            onSignOut = viewModel::signOut,
            onSyncNow = viewModel::syncCloudNow,
        )
        ActiveSheet.PAYWALL -> PaywallSheet(
            state = state,
            onDismiss = { viewModel.openSheet(ActiveSheet.NONE) },
            onSelectPlan = { sku -> viewModel.launchBillingPlan(activity, sku) },
            onRestorePurchases = viewModel::restorePurchases,
            onToggleDebugProPreview = viewModel::setDebugProPreview,
        )
    }
}

private fun decodeBitmapFromUri(context: android.content.Context, uri: Uri) = runCatching {
    context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream)
    }
}.getOrNull()
