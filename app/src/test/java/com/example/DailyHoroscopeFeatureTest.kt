package com.example

import com.example.data.panchang.HoroscopeAutoStore
import com.example.data.panchang.HoroscopeLiveSyncService
import com.example.data.panchang.HoroscopePeriod
import com.example.data.panchang.LiveAiHoroscopeSnapshot
import com.example.data.panchang.RashiElementGroup
import com.example.data.panchang.VedicHoroscopeEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DailyHoroscopeFeatureTest {

    @Test
    fun elementGroups_categorizeAllTwelveRashisEvenly() {
        val grouped = VedicRashi.entries.groupBy { VedicHoroscopeEngine.elementGroupFor(it) }
        assertEquals(3, grouped[RashiElementGroup.FIRE]?.size)
        assertEquals(3, grouped[RashiElementGroup.EARTH]?.size)
        assertEquals(3, grouped[RashiElementGroup.AIR]?.size)
        assertEquals(3, grouped[RashiElementGroup.WATER]?.size)
    }

    @Test
    fun computeAllRashis_returnsAllTwelveWithValidHexLuckyColors() {
        val en = IndianLanguageRegistry.byCode("en")
        val all = VedicHoroscopeEngine.computeAllRashis(
            period = HoroscopePeriod.DAILY,
            year = 2026,
            monthOneBased = 12,
            day = 23,
            language = en
        )
        assertEquals(12, all.size)
        val hexRegex = Regex("^#[0-9A-Fa-f]{6}$")
        all.forEach { report ->
            assertTrue("Lucky color name missing for ${report.rashi}", report.luckyColor.isNotBlank())
            assertTrue(
                "Invalid hex '${report.luckyColorHex}' for ${report.rashi}",
                hexRegex.matches(report.luckyColorHex)
            )
        }
    }

    @Test
    fun sanitizeHexColor_normalizesValidAndFallsBackOnInvalid() {
        assertEquals("#E85D4A", HoroscopeLiveSyncService.sanitizeHexColor("#e85d4a", "Coral Red"))
        assertEquals("#1F8A5B", HoroscopeLiveSyncService.sanitizeHexColor("1f8a5b", "Gold"))
        assertEquals(
            VedicHoroscopeEngine.resolveLuckyColorHex("Emerald Green"),
            HoroscopeLiveSyncService.sanitizeHexColor("not-a-hex", "Emerald Green")
        )
    }

    @Test
    fun parseHoroscopeSnapshotJson_parsesPredictionAndLuckyColorFields() {
        val hi = IndianLanguageRegistry.byCode("hi")
        val report = VedicHoroscopeEngine.computeHoroscope(
            rashi = VedicRashi.MESHA,
            period = HoroscopePeriod.DAILY,
            year = 2026,
            monthOneBased = 12,
            day = 23,
            language = hi
        )
        val prompt = HoroscopeLiveSyncService.buildPrompt(report, hi)
        assertTrue(prompt.contains("Mesha"))
        assertTrue(prompt.contains("luckyColorHex"))
        assertTrue(prompt.contains("luckyColorReason"))

        val rawJson = """
            {
              "headline": "Radiant Confidence Guides Your Day",
              "moodTag": "Auspicious",
              "dailyPrediction": "With Mars energizing your initiatives, calm planning leads to meaningful progress.",
              "weeklyOutlook": "Steady gains arrive mid-week through teamwork.",
              "careerAdvice": "Present key ideas before lunch.",
              "loveAndFamilyAdvice": "Warm words strengthen family trust.",
              "healthAndRemedy": "Practice 10 minutes of dawn pranayama.",
              "luckyTip": "Wear saffron during your morning meeting.",
              "luckyColorName": "Saffron Gold",
              "luckyColorHex": "#f57c00",
              "luckyColorReason": "Harmonizes with Mangal and energizes positive momentum.",
              "luckyNumber": 9,
              "luckyDirection": "East",
              "luckyTimeWindow": "11:45 AM – 12:30 PM IST"
            }
        """.trimIndent()

        val parsed = HoroscopeLiveSyncService.parseHoroscopeSnapshotJson(
            rawJson = rawJson,
            report = report,
            languageCode = hi.code,
            modelUsed = HoroscopeLiveSyncService.PRIMARY_MODEL_NAME
        )

        assertEquals("Radiant Confidence Guides Your Day", parsed.headline)
        assertEquals("Auspicious", parsed.moodTag)
        assertEquals("Saffron Gold", parsed.luckyColorName)
        assertEquals("#F57C00", parsed.luckyColorHex)
        assertEquals("Harmonizes with Mangal and energizes positive momentum.", parsed.luckyColorReason)
        assertEquals(9, parsed.luckyNumber)
        assertEquals("East", parsed.luckyDirection)
        assertEquals("11:45 AM – 12:30 PM IST", parsed.luckyTimeWindow)
    }

    @Test
    fun serializeSnapshots_preservesMultipleRashisSeparately() {
        val mesha = LiveAiHoroscopeSnapshot(
            dateIso = "2026-12-23",
            rashiIndex = 0,
            languageCode = "en",
            headline = "Bold Mesha Start",
            dailyPrediction = "Lead with patience.",
            weeklyOutlook = "Good momentum.",
            careerAdvice = "Focus on priorities.",
            loveAndFamilyAdvice = "Listen calmly.",
            healthAndRemedy = "Hydrate well.",
            luckyTip = "Carry coral accent.",
            updatedEpochMs = 100L,
            luckyColorName = "Coral Red",
            luckyColorHex = "#E85D4A",
            luckyColorReason = "Aligns with Mars.",
            luckyNumber = 9,
            luckyDirection = "East",
            moodTag = "Energized"
        )
        val meena = mesha.copy(
            rashiIndex = 11,
            headline = "Serene Meena Day",
            luckyColorName = "Turmeric Yellow",
            luckyColorHex = "#E6A817",
            luckyNumber = 3,
            moodTag = "Harmonious"
        )

        val encoded = HoroscopeAutoStore.serializeSnapshots(listOf(mesha, meena))
        val decoded = HoroscopeAutoStore.deserializeSnapshots(encoded)

        assertEquals(2, decoded.size)
        val restoredMesha = decoded[HoroscopeAutoStore.buildCacheKey("2026-12-23", 0, "en")]
        val restoredMeena = decoded[HoroscopeAutoStore.buildCacheKey("2026-12-23", 11, "en")]
        assertNotNull(restoredMesha)
        assertNotNull(restoredMeena)
        assertEquals("Coral Red", restoredMesha?.luckyColorName)
        assertEquals("#E6A817", restoredMeena?.luckyColorHex)
        assertEquals(3, restoredMeena?.luckyNumber)
    }
}
