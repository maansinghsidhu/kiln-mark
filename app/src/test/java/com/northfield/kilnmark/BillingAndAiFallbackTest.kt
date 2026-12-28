package com.northfield.kilnmark

import androidx.test.core.app.ApplicationProvider
import com.northfield.kilnmark.data.ai.HallmarkAiDecoder
import com.northfield.kilnmark.data.billing.BillingRepository
import com.northfield.kilnmark.data.sync.CloudSyncRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndAiFallbackTest {
    @Test
    fun offline_ai_decoder_handles_epns_and_porcelain_hints_deterministically() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val decoder = HallmarkAiDecoder(context)

        val epns = decoder.decodeHallmark(null, "EPNS Sheffield")
        assertEquals("ELECTROPLATE", epns.category)
        assertEquals("HIGH", epns.reproductionRisk)
        assertFalse(epns.isLiveGeminiAi)

        val meissen = decoder.decodeHallmark(null, "Meissen crossed swords")
        assertEquals("PORCELAIN", meissen.category)
        assertTrue(meissen.maker.contains("Meissen"))
    }

    @Test
    fun ai_decoder_parses_fenced_gemini_json_response() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val decoder = HallmarkAiDecoder(context)
        val fenced = """
            ```json
            {
              "maker": "Mappin & Webb",
              "category": "SILVER",
              "assayCityOrKiln": "Sheffield",
              "purityOrBody": "Sterling (.925)",
              "yearWindowStart": 1912,
              "yearWindowEnd": 1912,
              "markCode": "u",
              "reproductionRisk": "LOW",
              "reproductionNotes": "Crisp Lion Passant punch.",
              "confidencePercent": 93,
              "appraisalGuidance": "Strong collector demand."
            }
            ```
        """.trimIndent()
        val parsed = decoder.parseStructuredJson(fenced)
        assertNotNull(parsed)
        assertEquals("Mappin & Webb", parsed?.maker)
        assertEquals(1912, parsed?.yearWindowStart)
        assertEquals(93, parsed?.confidencePercent)
    }

    @Test
    fun billing_debug_preview_toggles_pro_entitlement_safely() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val billing = BillingRepository(context, initialDebugPreview = false)
        assertFalse(billing.state.value.isProUnlocked)
        billing.setDebugProPreview(true)
        assertTrue(billing.state.value.isProUnlocked)
    }

    @Test
    fun cloud_sync_degrades_gracefully_when_firebase_unconfigured() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sync = CloudSyncRepository(context)
        sync.refreshAuthState()
        assertFalse(sync.state.value.isSignedIn)
        val res = sync.syncRecords(emptyList(), emptyList(), emptyList())
        assertTrue(res.isFailure)
    }
}
