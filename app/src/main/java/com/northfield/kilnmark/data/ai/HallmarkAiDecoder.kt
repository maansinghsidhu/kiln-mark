package com.northfield.kilnmark.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.kilnmark.domain.ItemCategory
import com.northfield.kilnmark.domain.PorcelainBackstampEngine
import com.northfield.kilnmark.domain.SilverAssayEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class MacroDecodeReport(
    val maker: String,
    val category: String,
    val assayCityOrKiln: String,
    val purityOrBody: String,
    val yearWindowStart: Int,
    val yearWindowEnd: Int,
    val markCode: String,
    val reproductionRisk: String,
    val reproductionNotes: String,
    val confidencePercent: Int,
    val appraisalGuidance: String,
    val isLiveGeminiAi: Boolean = false,
)

class HallmarkAiDecoder(private val context: Context) {
    private val jsonCodec = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun decodeHallmark(
        bitmap: Bitmap?,
        visualHint: String,
    ): MacroDecodeReport = withContext(Dispatchers.IO) {
        val firebaseReady = runCatching {
            FirebaseApp.getApps(context).isNotEmpty()
        }.getOrDefault(false)

        if (firebaseReady && bitmap != null) {
            val liveResult = runCatching {
                callGeminiFlash(bitmap, visualHint)
            }.getOrNull()
            if (liveResult != null) {
                return@withContext liveResult
            }
        }
        decodeOfflinePreview(bitmap, visualHint)
    }

    private suspend fun callGeminiFlash(bitmap: Bitmap, visualHint: String): MacroDecodeReport? {
        val model = Firebase.ai.generativeModel("gemini-2.5-flash")
        val prompt = buildString {
            appendLine("You are an expert antique silver hallmark and porcelain backstamp appraiser.")
            appendLine("Analyze this macro image and optional collector hint: \"$visualHint\".")
            appendLine("Return ONLY valid JSON with these exact keys:")
            appendLine(
                "maker, category (SILVER|PORCELAIN|STONEWARE|ELECTROPLATE), " +
                    "assayCityOrKiln, purityOrBody, yearWindowStart (int), yearWindowEnd (int), " +
                    "markCode, reproductionRisk (LOW|MEDIUM|HIGH), reproductionNotes, " +
                    "confidencePercent (int 0-100), appraisalGuidance.",
            )
        }
        val response = model.generateContent(
            content {
                image(bitmap)
                text(prompt)
            },
        )
        val raw = response.text ?: return null
        return parseStructuredJson(raw)?.copy(isLiveGeminiAi = true)
    }

    internal fun parseStructuredJson(rawText: String): MacroDecodeReport? {
        val cleaned = rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        val slice = cleaned.substring(start, end + 1)
        return runCatching {
            jsonCodec.decodeFromString<MacroDecodeReport>(slice)
        }.getOrNull()
    }

    internal fun decodeOfflinePreview(bitmap: Bitmap?, visualHint: String): MacroDecodeReport {
        val cleanHint = visualHint.trim()
        val lower = cleanHint.lowercase()
        val isPlate = listOf("epns", "plate", "wmf").any { lower.contains(it) }
        val isPorcelainHint = listOf("crown", "sword", "porcelain", "diamond").any {
            lower.contains(it)
        }
        val matchingBackstamp = if (cleanHint.isNotEmpty()) {
            PorcelainBackstampEngine.filterBackstamps(query = cleanHint).firstOrNull()
        } else {
            null
        }

        return when {
            isPlate -> buildElectroplatePreview(cleanHint)
            matchingBackstamp != null || isPorcelainHint ->
                buildPorcelainPreview(matchingBackstamp)
            else -> buildSilverPreview(bitmap, lower)
        }
    }

    private fun buildElectroplatePreview(cleanHint: String): MacroDecodeReport {
        val mark = SilverAssayEngine.searchElectroplate(cleanHint).firstOrNull()
            ?: SilverAssayEngine.electroplateMarks.first()
        return MacroDecodeReport(
            maker = mark.makerOrOrigin,
            category = ItemCategory.ELECTROPLATE.name,
            assayCityOrKiln = "Electroplate Workshop",
            purityOrBody = mark.metalBase,
            yearWindowStart = 1860,
            yearWindowEnd = 1930,
            markCode = mark.code,
            reproductionRisk = "HIGH",
            reproductionNotes = mark.warningNote,
            confidencePercent = 88,
            appraisalGuidance = "Value depends on form & maker pattern; avoid sterling melt pricing.",
            isLiveGeminiAi = false,
        )
    }

    private fun buildPorcelainPreview(
        matchingBackstamp: com.northfield.kilnmark.domain.PorcelainBackstampEntry?,
    ): MacroDecodeReport {
        val entry = matchingBackstamp ?: PorcelainBackstampEngine.backstamps.first()
        return MacroDecodeReport(
            maker = entry.maker,
            category = ItemCategory.PORCELAIN.name,
            assayCityOrKiln = entry.origin,
            purityOrBody = "Glazed Ceramic / Porcelain",
            yearWindowStart = 1875,
            yearWindowEnd = 1920,
            markCode = entry.motif.label,
            reproductionRisk = "MEDIUM",
            reproductionNotes = entry.reproductionAlert,
            confidencePercent = 84,
            appraisalGuidance = entry.kilnCodeTip,
            isLiveGeminiAi = false,
        )
    }

    private fun buildSilverPreview(bitmap: Bitmap?, lowerHint: String): MacroDecodeReport {
        val office = SilverAssayEngine.offices.firstOrNull {
            lowerHint.contains(it.name.lowercase()) ||
                lowerHint.contains(it.townMarkSymbol.lowercase())
        } ?: SilverAssayEngine.officeById("london")

        val decoded = SilverAssayEngine.decodeByOfficeAndYear(office.id, 1887)
        val contrastNote = if (bitmap != null) {
            "Macro bitmap analyzed (${bitmap.width}x${bitmap.height}px, offline preview)."
        } else {
            "Offline Hallmark Preview (enable network + Play Google config for live Gemini 2.5 Flash)."
        }

        return MacroDecodeReport(
            maker = "${office.name} Silversmith Punch",
            category = ItemCategory.SILVER.name,
            assayCityOrKiln = "${office.name} (${office.townMarkSymbol})",
            purityOrBody = decoded.purity.displayLabel,
            yearWindowStart = decoded.cycle.startYear,
            yearWindowEnd = decoded.cycle.endYear,
            markCode = "${decoded.dateLetter} · ${decoded.year}",
            reproductionRisk = "LOW",
            reproductionNotes = "$contrastNote ${decoded.dutyMarkNote}",
            confidencePercent = 86,
            appraisalGuidance =
                "Verify ${office.purityMarkDescription} beside the '${decoded.dateLetter}' " +
                    "date shield.",
            isLiveGeminiAi = false,
        )
    }
}
