package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangLocalization
import com.example.localization.IndianLanguage
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.floor

enum class LunarAnniversaryType(
    val id: String,
    val label: String,
    val nativeHint: String
) {
    JANMA_TITHI("janma_tithi", "Janma-Tithi (Lunar Birthday)", "जन्म तिथि / ଜନ୍ମ ତିଥି"),
    SHRADDHA_BARSHIKA("shraddha", "Shraddha / Barshika", "श्राद्ध / ବାର୍ଷିକ ଶ୍ରାଦ୍ଧ"),
    VIVAH_TITHI("vivah_tithi", "Vivah-Tithi (Anniversary)", "विवाह तिथि / ବିବାହ ତିଥି"),
    KULADEVATA_PUJA("kuladevata", "Kuladevata / Annual Puja", "कुलदेवता पूजा / କୁଳଦେବତା")
}

data class LunarAnniversaryRecord(
    val id: String,
    val title: String,
    val personName: String,
    val type: LunarAnniversaryType,
    val masaIndex: Int, // 0..11 matching IndianLanguage.DEFAULT_HINDU_MONTHS
    val isShukla: Boolean,
    val tithiNumber: Int, // 1..15 (15 = Purnima if Shukla, Amavasya if Krishna)
    val notes: String = "",
    val reminderLeadDays: Int = 2
)

data class ResolvedLunarAnniversary(
    val record: LunarAnniversaryRecord,
    val nextDateIso: String,
    val nextYear: Int,
    val nextMonth: Int,
    val nextDay: Int,
    val daysUntil: Int,
    val masaLabel: String,
    val pakshaLabel: String,
    val tithiLabel: String,
    val nakshatraOnDate: String
)

/**
 * Resolves lunar-calendar family anniversaries (Janma-Tithi, Shraddha/Barshika, Vivah-Tithi)
 * from (Masa, Paksha, Tithi) into the exact upcoming Gregorian date using PanchangEngine,
 * automatically rolling forward whenever the current date advances past an occurrence.
 */
object LunarAnniversaryEngine {

    fun tithiIndexFromPakshaAndNumber(isShukla: Boolean, tithiNumber: Int): Int {
        val clamped = tithiNumber.coerceIn(1, 15)
        return if (isShukla) clamped - 1 else 15 + (clamped - 1)
    }

    fun resolveUpcoming(
        record: LunarAnniversaryRecord,
        fromYear: Int,
        fromMonth: Int,
        fromDay: Int,
        language: IndianLanguage,
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null
    ): ResolvedLunarAnniversary {
        val targetMasaIdx = record.masaIndex.coerceIn(0, 11)
        val targetTithiNum = record.tithiNumber.coerceIn(1, 15)
        val targetTithiIdx = tithiIndexFromPakshaAndNumber(record.isShukla, targetTithiNum)
        val targetMasaName = language.hinduMonths.getOrElse(targetMasaIdx) {
            IndianLanguage.DEFAULT_HINDU_MONTHS[targetMasaIdx]
        }
        val targetPakshaName = PanchangLocalization.pakshaName(language.code, record.isShukla)
        val targetTithiName = PanchangLocalization.tithiName(language.code, targetTithiIdx)

        val startCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, fromYear)
            set(Calendar.MONTH, fromMonth - 1)
            set(Calendar.DAY_OF_MONTH, fromDay)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startMillis = startCal.timeInMillis

        var bestMatchCal: Calendar? = null
        var bestNakshatra = ""
        var fallbackNearMatchCal: Calendar? = null
        var fallbackNakshatra = ""

        val probe = startCal.clone() as Calendar
        for (offset in 0..405) {
            val y = probe.get(Calendar.YEAR)
            val m = probe.get(Calendar.MONTH) + 1
            val d = probe.get(Calendar.DAY_OF_MONTH)
            val info = PanchangEngine.computeForDate(
                year = y,
                monthOneBased = m,
                day = d,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude
            )
            val masaMatches = info.hinduMasaName == targetMasaName
            val pakshaMatches = info.pakshaName == targetPakshaName
            val tithiMatches = info.tithiNumber == targetTithiNum

            if (masaMatches && pakshaMatches && tithiMatches) {
                bestMatchCal = probe.clone() as Calendar
                bestNakshatra = info.nakshatraName
                break
            }
            // Handle rare Kshaya Tithi where the target Tithi skips sunrise by catching adjacent Tithi in same Masa+Paksha
            if (fallbackNearMatchCal == null && masaMatches && pakshaMatches &&
                kotlin.math.abs(info.tithiNumber - targetTithiNum) == 1
            ) {
                fallbackNearMatchCal = probe.clone() as Calendar
                fallbackNakshatra = info.nakshatraName
            }
            probe.add(Calendar.DAY_OF_MONTH, 1)
        }

        val chosenCal = bestMatchCal ?: fallbackNearMatchCal ?: startCal
        val chosenNakshatra = if (bestMatchCal != null) bestNakshatra else fallbackNakshatra
        val nextY = chosenCal.get(Calendar.YEAR)
        val nextM = chosenCal.get(Calendar.MONTH) + 1
        val nextD = chosenCal.get(Calendar.DAY_OF_MONTH)
        val daysUntil = TimeUnit.MILLISECONDS.toDays(chosenCal.timeInMillis - startMillis)
            .toInt()
            .coerceAtLeast(0)

        return ResolvedLunarAnniversary(
            record = record,
            nextDateIso = "%04d-%02d-%02d".format(nextY, nextM, nextD),
            nextYear = nextY,
            nextMonth = nextM,
            nextDay = nextD,
            daysUntil = daysUntil,
            masaLabel = targetMasaName,
            pakshaLabel = targetPakshaName,
            tithiLabel = targetTithiName,
            nakshatraOnDate = chosenNakshatra
        )
    }

    fun resolveAllSorted(
        records: List<LunarAnniversaryRecord>,
        fromYear: Int,
        fromMonth: Int,
        fromDay: Int,
        language: IndianLanguage,
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null
    ): List<ResolvedLunarAnniversary> {
        return records.map { rec ->
            resolveUpcoming(
                record = rec,
                fromYear = fromYear,
                fromMonth = fromMonth,
                fromDay = fromDay,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude
            )
        }.sortedWith(compareBy({ it.daysUntil }, { it.record.title }))
    }

    fun masaIndexForPanchang(masaName: String, language: IndianLanguage): Int {
        val idx = language.hinduMonths.indexOfFirst { it.equals(masaName, ignoreCase = true) }
        if (idx >= 0) return idx
        val fallback = IndianLanguage.DEFAULT_HINDU_MONTHS.indexOfFirst { it.equals(masaName, ignoreCase = true) }
        return if (fallback >= 0) fallback else floor(0.0).toInt()
    }
}
