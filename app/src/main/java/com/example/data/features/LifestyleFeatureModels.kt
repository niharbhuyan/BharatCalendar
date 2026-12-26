package com.example.data.features

import com.example.data.holidays.IndianState

enum class SmartSuiteFeatureTab(
    val id: String,
    val shortTitle: String,
    val fullTitle: String
) {
    CALENDAR_SYNC("calendar_sync", "Cal Sync", "System Calendar Sync"),
    MUHURAT_CHECK("muhurat_check", "Muhurat Check", "Muhurat Conflict Checker"),
    GUIDED_PUJA("guided_puja", "Guided Puja", "Interactive Guided Puja"),
    VOICE_BRIEFING("voice_briefing", "Briefing", "Morning Voice Briefing"),
    KIDS_STORIES("kids_stories", "Stories & Quiz", "Kids' Stories & Family Quiz"),
    RANGOLI_STUDIO("rangoli_studio", "Rangoli", "Rangoli & Decor Studio"),
    TEMPLE_GUIDE("temple_guide", "Temples", "Temple & Aarti Directory"),
    VRAT_PLANNER("vrat_planner", "Vrat Meals", "Vrat Meal & Hydration"),
    OFFLINE_PACKS("offline_packs", "Offline Packs", "Offline Regional Packs"),
    DIASPORA_TZ("diaspora_tz", "Global TZ", "Travel & Time-Zone Adjuster")
}

enum class MuhuratConflictStatus(val label: String) {
    FREE("Free & Auspicious"),
    PARTIAL_OVERLAP("Partial Overlap"),
    CONFLICT("Schedule Conflict")
}

data class MuhuratConflictReport(
    val title: String,
    val dateIso: String,
    val timeWindowLabel: String,
    val gradeLabel: String,
    val status: MuhuratConflictStatus,
    val conflictingEventTitles: List<String>,
    val recommendation: String
)

data class PujaStep(
    val stepNumber: Int,
    val title: String,
    val durationSeconds: Int,
    val instruction: String,
    val mantra: String,
    val meaning: String
)

data class GuidedPujaProtocol(
    val id: String,
    val title: String,
    val deity: String,
    val occasion: String,
    val totalMinutes: Int,
    val samagriItems: List<String>,
    val steps: List<PujaStep>
)

data class KidsQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

data class FestivalStoryPack(
    val id: String,
    val festivalTitle: String,
    val monthHint: Int, // 1..12
    val regionLabel: String,
    val readingMinutes: Int,
    val moralLesson: String,
    val storyParagraphs: List<String>,
    val funFact: String,
    val quiz: List<KidsQuizQuestion>
)

enum class RangoliPatternStyle(val label: String) {
    LOTUS_MANDALA("Lotus Mandala"),
    STAR_KOLAM("Star Kolam"),
    DIYA_CHAKRA("Diya Chakra"),
    PEACOCK_SPIRAL("Peacock Spiral"),
    FESTIVE_TORAN("Festive Toran")
}

enum class RangoliPalettePreset(
    val label: String,
    val hexColors: List<String>
) {
    MARIGOLD("Marigold", listOf("#FF6F00", "#FFB300", "#C62828", "#FFF8E1", "#2E7D32")),
    LOTUS_ROSE("Lotus Rose", listOf("#AD1457", "#EC407A", "#FFD54F", "#FCE4EC", "#6A1B9A")),
    ROYAL_PEACOCK("Peacock", listOf("#00695C", "#0288D1", "#FFB300", "#E0F2F1", "#1A237E")),
    SANDAL_GOLD("Sandal Gold", listOf("#8D6E63", "#D4A017", "#FFECB3", "#4E342E", "#F57C00")),
    STENCIL_OUTLINE("Printable Outline", listOf("#212121", "#424242", "#616161", "#FFFFFF", "#000000"))
}

data class TempleDirectoryEntry(
    val id: String,
    val name: String,
    val city: String,
    val state: IndianState,
    val deity: String,
    val dailyAartiTimings: String,
    val darshanHours: String,
    val majorFestivalHighlight: String,
    val processionOrSpecialNote: String
)

data class VratMealSlot(
    val slotName: String,
    val timeHint: String,
    val dishTitle: String,
    val ingredientsSummary: String,
    val nutritionNote: String
)

data class VratNutritionPlan(
    val id: String,
    val fastName: String,
    val targetHydrationGlasses: Int,
    val rulesSummary: String,
    val meals: List<VratMealSlot>,
    val groceryItems: List<String>
)

data class DiasporaCityHub(
    val id: String,
    val cityName: String,
    val countryLabel: String,
    val timeZoneId: String,
    val latitude: Double,
    val longitude: Double,
    val flagEmoji: String
)

data class DiasporaSolarSchedule(
    val hub: DiasporaCityHub,
    val dateIso: String,
    val utcOffsetLabel: String,
    val sunriseLocal: String,
    val solarNoonLocal: String,
    val sunsetLocal: String,
    val abhijitMuhuratLocal: String,
    val rahuKaalLocal: String,
    val dayLengthLabel: String
)

data class OfflinePackMetadata(
    val packId: String,
    val stateCode: String,
    val stateDisplayName: String,
    val languageCode: String,
    val year: Int,
    val holidaysCount: Int,
    val templesCount: Int,
    val storiesCount: Int,
    val fileSizeBytes: Long,
    val updatedAtEpochMs: Long
)

data class MorningBriefingPayload(
    val headline: String,
    val spokenScript: String,
    val bulletHighlights: List<String>,
    val dateIso: String,
    val languageCode: String
)

data class SmartSuiteAutoConfig(
    val autoUpdateEnabled: Boolean = true,
    val autoDetectTimeZone: Boolean = true,
    val selectedDiasporaHubId: String = "india_delhi",
    val morningBriefingHour: Int = 7,
    val lastAutoSyncEpochMs: Long = 0L,
    val hydrationGlassesToday: Int = 0,
    val hydrationDateIso: String = "",
    val checkedGroceryItems: Set<String> = emptySet(),
    val checkedSamagriItems: Set<String> = emptySet(),
    val rangoliStyle: RangoliPatternStyle = RangoliPatternStyle.LOTUS_MANDALA,
    val rangoliPalette: RangoliPalettePreset = RangoliPalettePreset.MARIGOLD,
    val rangoliPetals: Int = 10,
    val rangoliStencilMode: Boolean = false
)
