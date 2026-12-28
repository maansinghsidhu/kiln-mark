package com.northfield.kilnmark

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.kilnmark.data.local.KilnMarkDatabase
import com.northfield.kilnmark.data.local.ThriftFindEntity
import com.northfield.kilnmark.domain.AtlasMode
import com.northfield.kilnmark.domain.ItemCategory
import com.northfield.kilnmark.ui.KilnMarkUiState
import com.northfield.kilnmark.ui.screens.AtlasStudioScreen
import com.northfield.kilnmark.ui.theme.KilnMarkTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class KilnMarkUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun atlas_studio_switches_between_silver_and_porcelain_diamond_and_steps_years() {
        composeRule.setContent {
            var uiState by remember { mutableStateOf(KilnMarkUiState()) }
            val snackbarHostState = remember { SnackbarHostState() }
            KilnMarkTheme {
                AtlasStudioScreen(
                    state = uiState,
                    snackbarHostState = snackbarHostState,
                    onSelectMode = { mode ->
                        val nextYear = if (mode == AtlasMode.PORCELAIN_DIAMOND) {
                            uiState.selectedYear.coerceIn(1842, 1883)
                        } else {
                            uiState.selectedYear
                        }
                        uiState = uiState.copy(mode = mode, selectedYear = nextYear)
                    },
                    onSelectOffice = { id -> uiState = uiState.copy(selectedOfficeId = id) },
                    onSelectDiamondClass = { cls -> uiState = uiState.copy(diamondClass = cls) },
                    onYearChange = { yr -> uiState = uiState.copy(selectedYear = yr) },
                    onScrubDelta = { d -> uiState = uiState.copy(selectedYear = uiState.selectedYear + d) },
                    onOpenSheet = {},
                    onQuickSaveFind = {},
                    onWatchCurrentMaker = {},
                )
            }
        }

        composeRule.onNodeWithTag("canvas_hallmark_scrubber").assertIsDisplayed()
        composeRule.onNodeWithTag("txt_decoded_date_letter").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("tab_mode_porcelain").performScrollTo().performClick()
        composeRule.onNodeWithTag("card_decoded_diamond").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("btn_year_prev").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_selected_year").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun room_database_upserts_and_reads_thrift_finds() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, KilnMarkDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.kilnMarkDao()
            val find = ThriftFindEntity(
                id = "t1",
                title = "Sheffield 1898 Sugar Bowl",
                category = ItemCategory.SILVER.name,
                makerName = "Walker & Hall",
                origin = "Sheffield",
                yearStart = 1898,
                yearEnd = 1898,
                dateLetterOrCode = "f",
                purityOrBody = "Sterling (.925)",
                purchasePrice = 14.0,
                estimatedValue = 85.0,
                platformFeePercent = 13.25,
                shippingCost = 8.0,
                notes = "Monogrammed",
                photoUri = null,
                reproductionWarning = "",
                updatedAtMillis = 1234567L,
            )
            dao.upsertFind(find)
            val all = dao.observeFinds().first()
            assertEquals(1, all.size)
            assertEquals("Sheffield 1898 Sugar Bowl", all.first().title)
        } finally {
            db.close()
        }
    }
}
