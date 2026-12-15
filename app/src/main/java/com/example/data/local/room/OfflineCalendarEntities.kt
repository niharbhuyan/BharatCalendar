package com.example.data.local.room

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.holidays.CulturalSignificance
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.holidays.PanchangTimingKind
import com.example.data.holidays.PanchangTimingSlot

/**
 * Room entity persisting calculated (and optionally AI-enriched) Daily Panchang records locally
 * for offline fallback across dates, Indian languages, and states.
 */
@Entity(
    tableName = "cached_daily_panchang",
    indices = [
        Index(value = ["dateIso"]),
        Index(value = ["languageCode", "stateCode"]),
        Index(value = ["updatedAtEpochMs"])
    ]
)
data class CachedDailyPanchangEntity(
    @PrimaryKey val cacheKey: String,
    val dateIso: String,
    val languageCode: String,
    val stateCode: String,
    val locationLabel: String,
    val latitude: Double,
    val longitude: Double,
    val isGpsLocation: Boolean,
    val tithiName: String,
    val tithiNumber: Int,
    val pakshaName: String,
    val hinduMasaName: String,
    val nakshatraName: String,
    val yogaName: String,
    val karanaName: String,
    val sunriseTime: String,
    val sunsetTime: String,
    val vikramSamvat: Int,
    val sakaSamvat: Int,
    val abhijitMuhurat: String,
    val rahuKaal: String,
    val regionalEraLabel: String,
    val regionalEraYear: Int,
    val nakshatraIndex: Int,
    val moonRashiIndex: Int,
    val tithiIndex: Int,
    val tithiEndTimeIst: String,
    val nextTithiName: String,
    val tithiProgressPercent: Int,
    val nakshatraPada: Int,
    val nakshatraEndTimeIst: String,
    val nextNakshatraName: String,
    val nakshatraProgressPercent: Int,
    val yogaIndex: Int,
    val yogaEndTimeIst: String,
    val nextYogaName: String,
    val yogaProgressPercent: Int,
    val karanaIndex: Int,
    val karanaEndTimeIst: String,
    val nextKaranaName: String,
    val karanaProgressPercent: Int,
    val moonRashiName: String,
    val sunRashiName: String,
    val solarNoonTime: String,
    val brahmaMuhurta: String,
    val yamagandaKaal: String,
    val gulikaKaal: String,
    val dayLengthLabel: String,
    val coordinatesLabel: String,
    val elongationDeg: Double,
    val moonSiderealLonDeg: Double,
    val sunSiderealLonDeg: Double,
    val varaName: String,
    val varaLordName: String,
    val ayanaName: String,
    val rituName: String,
    val pratahSandhya: String,
    val vijayMuhurat: String,
    val amritKaal: String,
    val godhuliMuhurat: String,
    val sayahnaSandhya: String,
    val nishitaMuhurat: String,
    val durMuhurat: String,
    val varjyam: String,
    val auspiciousTimingsJson: String,
    val inauspiciousTimingsJson: String,
    val aiInsightSummary: String = "",
    val sourceTag: String = SOURCE_OFFLINE_CALC,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
) {
    fun toPanchangInfo(): PanchangInfo = PanchangInfo(
        dateIso = dateIso,
        locationLabel = locationLabel,
        latitude = latitude,
        longitude = longitude,
        isGpsLocation = isGpsLocation,
        tithiName = tithiName,
        tithiNumber = tithiNumber,
        pakshaName = pakshaName,
        hinduMasaName = hinduMasaName,
        nakshatraName = nakshatraName,
        yogaName = yogaName,
        karanaName = karanaName,
        sunriseTime = sunriseTime,
        sunsetTime = sunsetTime,
        vikramSamvat = vikramSamvat,
        sakaSamvat = sakaSamvat,
        abhijitMuhurat = abhijitMuhurat,
        rahuKaal = rahuKaal,
        regionalEraLabel = regionalEraLabel,
        regionalEraYear = regionalEraYear,
        nakshatraIndex = nakshatraIndex,
        moonRashiIndex = moonRashiIndex,
        tithiIndex = tithiIndex,
        tithiEndTimeIst = tithiEndTimeIst,
        nextTithiName = nextTithiName,
        tithiProgressPercent = tithiProgressPercent,
        nakshatraPada = nakshatraPada,
        nakshatraEndTimeIst = nakshatraEndTimeIst,
        nextNakshatraName = nextNakshatraName,
        nakshatraProgressPercent = nakshatraProgressPercent,
        yogaIndex = yogaIndex,
        yogaEndTimeIst = yogaEndTimeIst,
        nextYogaName = nextYogaName,
        yogaProgressPercent = yogaProgressPercent,
        karanaIndex = karanaIndex,
        karanaEndTimeIst = karanaEndTimeIst,
        nextKaranaName = nextKaranaName,
        karanaProgressPercent = karanaProgressPercent,
        moonRashiName = moonRashiName,
        sunRashiName = sunRashiName,
        solarNoonTime = solarNoonTime,
        brahmaMuhurta = brahmaMuhurta,
        yamagandaKaal = yamagandaKaal,
        gulikaKaal = gulikaKaal,
        dayLengthLabel = dayLengthLabel,
        coordinatesLabel = coordinatesLabel,
        elongationDeg = elongationDeg,
        moonSiderealLonDeg = moonSiderealLonDeg,
        sunSiderealLonDeg = sunSiderealLonDeg,
        varaName = varaName,
        varaLordName = varaLordName,
        ayanaName = ayanaName,
        rituName = rituName,
        pratahSandhya = pratahSandhya,
        vijayMuhurat = vijayMuhurat,
        amritKaal = amritKaal,
        godhuliMuhurat = godhuliMuhurat,
        sayahnaSandhya = sayahnaSandhya,
        nishitaMuhurat = nishitaMuhurat,
        durMuhurat = durMuhurat,
        varjyam = varjyam,
        auspiciousTimings = decodeTimingSlots(auspiciousTimingsJson),
        inauspiciousTimings = decodeTimingSlots(inauspiciousTimingsJson)
    )

    companion object {
        const val SOURCE_OFFLINE_CALC = "OFFLINE_CALC"
        const val SOURCE_ONLINE_AI = "ONLINE_AI"
        private const val RECORD_SEP = "\u001E"
        private const val FIELD_SEP = "\u001F"

        fun buildKey(dateIso: String, languageCode: String, stateCode: String): String =
            "${dateIso.trim()}_${languageCode.trim().lowercase()}_${stateCode.trim().uppercase()}"

        fun fromPanchangInfo(
            info: PanchangInfo,
            languageCode: String,
            stateCode: String,
            aiInsightSummary: String = "",
            sourceTag: String = SOURCE_OFFLINE_CALC,
            updatedAtEpochMs: Long = System.currentTimeMillis()
        ): CachedDailyPanchangEntity = CachedDailyPanchangEntity(
            cacheKey = buildKey(info.dateIso, languageCode, stateCode),
            dateIso = info.dateIso,
            languageCode = languageCode.trim().lowercase(),
            stateCode = stateCode.trim().uppercase(),
            locationLabel = info.locationLabel,
            latitude = info.latitude,
            longitude = info.longitude,
            isGpsLocation = info.isGpsLocation,
            tithiName = info.tithiName,
            tithiNumber = info.tithiNumber,
            pakshaName = info.pakshaName,
            hinduMasaName = info.hinduMasaName,
            nakshatraName = info.nakshatraName,
            yogaName = info.yogaName,
            karanaName = info.karanaName,
            sunriseTime = info.sunriseTime,
            sunsetTime = info.sunsetTime,
            vikramSamvat = info.vikramSamvat,
            sakaSamvat = info.sakaSamvat,
            abhijitMuhurat = info.abhijitMuhurat,
            rahuKaal = info.rahuKaal,
            regionalEraLabel = info.regionalEraLabel,
            regionalEraYear = info.regionalEraYear,
            nakshatraIndex = info.nakshatraIndex,
            moonRashiIndex = info.moonRashiIndex,
            tithiIndex = info.tithiIndex,
            tithiEndTimeIst = info.tithiEndTimeIst,
            nextTithiName = info.nextTithiName,
            tithiProgressPercent = info.tithiProgressPercent,
            nakshatraPada = info.nakshatraPada,
            nakshatraEndTimeIst = info.nakshatraEndTimeIst,
            nextNakshatraName = info.nextNakshatraName,
            nakshatraProgressPercent = info.nakshatraProgressPercent,
            yogaIndex = info.yogaIndex,
            yogaEndTimeIst = info.yogaEndTimeIst,
            nextYogaName = info.nextYogaName,
            yogaProgressPercent = info.yogaProgressPercent,
            karanaIndex = info.karanaIndex,
            karanaEndTimeIst = info.karanaEndTimeIst,
            nextKaranaName = info.nextKaranaName,
            karanaProgressPercent = info.karanaProgressPercent,
            moonRashiName = info.moonRashiName,
            sunRashiName = info.sunRashiName,
            solarNoonTime = info.solarNoonTime,
            brahmaMuhurta = info.brahmaMuhurta,
            yamagandaKaal = info.yamagandaKaal,
            gulikaKaal = info.gulikaKaal,
            dayLengthLabel = info.dayLengthLabel,
            coordinatesLabel = info.coordinatesLabel,
            elongationDeg = info.elongationDeg,
            moonSiderealLonDeg = info.moonSiderealLonDeg,
            sunSiderealLonDeg = info.sunSiderealLonDeg,
            varaName = info.varaName,
            varaLordName = info.varaLordName,
            ayanaName = info.ayanaName,
            rituName = info.rituName,
            pratahSandhya = info.pratahSandhya,
            vijayMuhurat = info.vijayMuhurat,
            amritKaal = info.amritKaal,
            godhuliMuhurat = info.godhuliMuhurat,
            sayahnaSandhya = info.sayahnaSandhya,
            nishitaMuhurat = info.nishitaMuhurat,
            durMuhurat = info.durMuhurat,
            varjyam = info.varjyam,
            auspiciousTimingsJson = encodeTimingSlots(info.auspiciousTimings),
            inauspiciousTimingsJson = encodeTimingSlots(info.inauspiciousTimings),
            aiInsightSummary = aiInsightSummary,
            sourceTag = sourceTag,
            updatedAtEpochMs = updatedAtEpochMs
        )

        internal fun encodeTimingSlots(slots: List<PanchangTimingSlot>): String {
            if (slots.isEmpty()) return ""
            return slots.joinToString(RECORD_SEP) { slot ->
                listOf(
                    slot.kind.name,
                    sanitizeField(slot.title),
                    sanitizeField(slot.timeRange),
                    sanitizeField(slot.guidanceNote),
                    slot.isAuspicious.toString()
                ).joinToString(FIELD_SEP)
            }
        }

        internal fun decodeTimingSlots(raw: String): List<PanchangTimingSlot> {
            if (raw.isBlank()) return emptyList()
            return raw.split(RECORD_SEP).mapNotNull { entry ->
                val parts = entry.split(FIELD_SEP)
                if (parts.size < 4) return@mapNotNull null
                val kind = runCatching { PanchangTimingKind.valueOf(parts[0]) }.getOrNull()
                    ?: return@mapNotNull null
                val isAusp = parts.getOrNull(4)?.toBooleanStrictOrNull() ?: kind.isAuspicious
                PanchangTimingSlot(
                    kind = kind,
                    title = parts[1],
                    timeRange = parts[2],
                    guidanceNote = parts[3],
                    isAuspicious = isAusp
                )
            }
        }

        private fun sanitizeField(value: String): String =
            value.replace(RECORD_SEP, " ").replace(FIELD_SEP, " ")
    }
}

/**
 * Room entity persisting regional & national Indian holidays/festivals per (state, year) bucket
 * so both curated and live-fetched festival catalogs remain queryable offline via SQLite.
 */
@Entity(
    tableName = "cached_festivals",
    indices = [
        Index(value = ["bucketKey"]),
        Index(value = ["bucketKey", "month"]),
        Index(value = ["year", "month", "day"])
    ]
)
data class CachedFestivalEntity(
    @PrimaryKey val recordKey: String,
    val bucketKey: String,
    val id: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val defaultName: String,
    val localizedNamesJson: String,
    val stateCodesCsv: String,
    val significance: String,
    val tradition: String,
    val description: String,
    val gazetted: Boolean,
    val religion: String,
    val isLiveFetched: Boolean,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
) {
    fun toHolidayRecord(): HolidayRecord {
        val parsedStates = stateCodesCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .map { IndianState.fromCode(it) }
            .toSet()
            .ifEmpty { setOf(IndianState.ALL_INDIA) }

        val parsedLocalized = decodeLocalizedNames(localizedNamesJson)
        val parsedSignificance = runCatching {
            CulturalSignificance.valueOf(significance)
        }.getOrDefault(CulturalSignificance.REGIONAL_STATE)
        val parsedReligion = runCatching {
            HolidayReligion.valueOf(religion)
        }.getOrElse {
            HolidayReligion.fromRaw(religion, tradition, defaultName)
        }

        return HolidayRecord(
            id = id,
            year = year,
            month = month,
            day = day,
            defaultName = defaultName,
            localizedNames = parsedLocalized,
            states = parsedStates,
            significance = parsedSignificance,
            tradition = tradition,
            description = description,
            gazetted = gazetted,
            religion = parsedReligion,
            isLiveFetched = isLiveFetched
        )
    }

    companion object {
        fun bucketKey(state: IndianState, year: Int): String = "${state.code.uppercase()}_$year"

        fun fromHolidayRecord(
            bucketKey: String,
            record: HolidayRecord,
            updatedAtEpochMs: Long = System.currentTimeMillis()
        ): CachedFestivalEntity = CachedFestivalEntity(
            recordKey = "${bucketKey}_${record.id}",
            bucketKey = bucketKey,
            id = record.id,
            year = record.year,
            month = record.month,
            day = record.day,
            defaultName = record.defaultName,
            localizedNamesJson = encodeLocalizedNames(record.localizedNames),
            stateCodesCsv = record.states.joinToString(",") { it.code },
            significance = record.significance.name,
            tradition = record.tradition,
            description = record.description,
            gazetted = record.gazetted,
            religion = record.religion.name,
            isLiveFetched = record.isLiveFetched,
            updatedAtEpochMs = updatedAtEpochMs
        )

        private const val MAP_ENTRY_SEP = "\u001E"
        private const val MAP_KV_SEP = "\u001F"

        internal fun encodeLocalizedNames(map: Map<String, String>): String {
            if (map.isEmpty()) return ""
            return map.entries
                .filter { it.key.isNotBlank() && it.value.isNotBlank() }
                .joinToString(MAP_ENTRY_SEP) { (k, v) ->
                    val safeK = k.replace(MAP_ENTRY_SEP, " ").replace(MAP_KV_SEP, " ")
                    val safeV = v.replace(MAP_ENTRY_SEP, " ").replace(MAP_KV_SEP, " ")
                    "$safeK$MAP_KV_SEP$safeV"
                }
        }

        internal fun decodeLocalizedNames(raw: String): Map<String, String> {
            if (raw.isBlank()) return emptyMap()
            return buildMap {
                raw.split(MAP_ENTRY_SEP).forEach { entry ->
                    val idx = entry.indexOf(MAP_KV_SEP)
                    if (idx > 0 && idx < entry.length - 1) {
                        val k = entry.substring(0, idx)
                        val v = entry.substring(idx + 1)
                        if (k.isNotBlank() && v.isNotBlank()) put(k, v)
                    }
                }
            }
        }
    }
}
