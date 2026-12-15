package com.example.data.local.room

import android.content.Context
import com.example.data.ai.AiDailyPanchangDetails
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangInfo
import com.example.localization.IndianLanguage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.math.abs

data class OfflineRoomCacheStats(
    val cachedPanchangDays: Int = 0,
    val cachedFestivalRecords: Int = 0,
    val lastSyncedEpochMs: Long = 0L,
    val isWarmingCache: Boolean = false,
    val isOfflineFallbackReady: Boolean = false,
    val statusSummary: String = "Local Room SQLite fallback ready"
)

data class WarmOfflineCacheResult(
    val cachedPanchangCount: Int,
    val cachedFestivalCount: Int,
    val year: Int,
    val stateDisplayName: String,
    val languageNativeName: String
)

/**
 * Repository mediating between the local Room SQLite database ([DailyPanchangDao] &
 * [CachedFestivalDao]) and the deterministic astronomical/festival engines ([PanchangEngine] &
 * [HolidayDatabase]). Provides reactive [Flow] observation and transparent offline fallback
 * whenever live AI/cloud fetches are unavailable.
 */
class OfflinePanchangFestivalRepository(
    private val dailyPanchangDao: DailyPanchangDao,
    private val cachedFestivalDao: CachedFestivalDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    private val _isWarmingCache = MutableStateFlow(false)
    private val _statusOverride = MutableStateFlow<String?>(null)

    fun observeCacheStats(): Flow<OfflineRoomCacheStats> = combine(
        dailyPanchangDao.observeCachedCount(),
        cachedFestivalDao.observeCachedCount(),
        dailyPanchangDao.observeLastUpdatedEpochMs(),
        cachedFestivalDao.observeLastUpdatedEpochMs(),
        combine(_isWarmingCache, _statusOverride) { warming, overrideMsg -> warming to overrideMsg }
    ) { panchangCount, festivalCount, panchangTs, festivalTs, (warming, overrideMsg) ->
        val latestTs = maxOf(panchangTs ?: 0L, festivalTs ?: 0L)
        val ready = panchangCount > 0 || festivalCount > 0
        val defaultSummary = when {
            warming -> "Caching offline Panchang & festival calculations into Room SQLite…"
            ready -> "Room SQLite offline cache active · $panchangCount Panchang day(s), $festivalCount festival record(s)"
            else -> "Room SQLite offline fallback ready (caches automatically on load)"
        }
        OfflineRoomCacheStats(
            cachedPanchangDays = panchangCount,
            cachedFestivalRecords = festivalCount,
            lastSyncedEpochMs = latestTs,
            isWarmingCache = warming,
            isOfflineFallbackReady = ready,
            statusSummary = overrideMsg ?: defaultSummary
        )
    }

    fun observeCachedPanchang(
        dateIso: String,
        languageCode: String,
        state: IndianState
    ): Flow<PanchangInfo?> {
        val key = CachedDailyPanchangEntity.buildKey(dateIso, languageCode, state.code)
        return dailyPanchangDao.observePanchang(key).map { it?.toPanchangInfo() }
    }

    fun observeCachedFestivals(
        state: IndianState,
        year: Int
    ): Flow<List<HolidayRecord>> {
        val bucket = CachedFestivalEntity.bucketKey(state, year)
        return cachedFestivalDao.observeHolidaysForBucket(bucket).map { entities ->
            entities.map { it.toHolidayRecord() }
        }
    }

    suspend fun cacheCalculatedPanchang(
        panchang: PanchangInfo,
        languageCode: String,
        state: IndianState,
        aiInsightSummary: String = "",
        sourceTag: String = CachedDailyPanchangEntity.SOURCE_OFFLINE_CALC
    ) = withContext(ioDispatcher) {
        val existing = dailyPanchangDao.getPanchangOnce(
            CachedDailyPanchangEntity.buildKey(panchang.dateIso, languageCode, state.code)
        )
        val mergedInsight = aiInsightSummary.ifBlank { existing?.aiInsightSummary.orEmpty() }
        val mergedSource = if (sourceTag == CachedDailyPanchangEntity.SOURCE_ONLINE_AI) {
            sourceTag
        } else {
            existing?.sourceTag ?: sourceTag
        }
        val entity = CachedDailyPanchangEntity.fromPanchangInfo(
            info = panchang,
            languageCode = languageCode,
            stateCode = state.code,
            aiInsightSummary = mergedInsight,
            sourceTag = mergedSource
        )
        dailyPanchangDao.upsertPanchang(entity)
    }

    /**
     * Reads the cached Daily Panchang from Room SQLite when present and coordinate-aligned;
     * otherwise calculates deterministically via [PanchangEngine], stores it into Room, and returns it.
     */
    suspend fun getOrComputePanchang(
        year: Int,
        monthOneBased: Int,
        day: Int,
        language: IndianLanguage,
        state: IndianState,
        latitude: Double? = null,
        longitude: Double? = null,
        locationLabel: String? = null,
        isGpsLocation: Boolean = false,
        forceRecompute: Boolean = false
    ): PanchangInfo {
        val dateIso = "%04d-%02d-%02d".format(year, monthOneBased, day)
        val key = CachedDailyPanchangEntity.buildKey(dateIso, language.code, state.code)
        val expectedLat = latitude ?: state.centerLat
        val expectedLon = longitude ?: state.centerLon

        if (!forceRecompute) {
            val cached = withContext(ioDispatcher) { dailyPanchangDao.getPanchangOnce(key) }
            if (cached != null &&
                abs(cached.latitude - expectedLat) < 0.08 &&
                abs(cached.longitude - expectedLon) < 0.08
            ) {
                return cached.toPanchangInfo()
            }
        }

        val computed = withContext(computeDispatcher) {
            PanchangEngine.computeForDate(
                year = year,
                monthOneBased = monthOneBased,
                day = day,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude,
                locationLabel = locationLabel,
                isGpsLocation = isGpsLocation
            )
        }
        cacheCalculatedPanchang(
            panchang = computed,
            languageCode = language.code,
            state = state,
            sourceTag = CachedDailyPanchangEntity.SOURCE_OFFLINE_CALC
        )
        return computed
    }

    /**
     * Persists an online AI-verified Daily Panchang snapshot into Room so subsequent offline
     * visits for the same date, language, and state reuse the enriched details.
     */
    suspend fun cacheAiPanchangDetails(
        details: AiDailyPanchangDetails,
        basePanchang: PanchangInfo,
        state: IndianState
    ) = withContext(ioDispatcher) {
        val enriched = basePanchang.copy(
            tithiName = details.tithi.ifBlank { basePanchang.tithiName },
            pakshaName = details.paksha.ifBlank { basePanchang.pakshaName },
            nakshatraName = details.nakshatra.ifBlank { basePanchang.nakshatraName },
            yogaName = details.yoga.ifBlank { basePanchang.yogaName },
            karanaName = details.karana.ifBlank { basePanchang.karanaName },
            hinduMasaName = details.hinduMasa.ifBlank { basePanchang.hinduMasaName },
            sunriseTime = details.sunriseTime.ifBlank { basePanchang.sunriseTime },
            sunsetTime = details.sunsetTime.ifBlank { basePanchang.sunsetTime },
            abhijitMuhurat = details.abhijitMuhurat.ifBlank { basePanchang.abhijitMuhurat },
            rahuKaal = details.rahuKaal.ifBlank { basePanchang.rahuKaal }
        )
        val entity = CachedDailyPanchangEntity.fromPanchangInfo(
            info = enriched,
            languageCode = details.languageCode,
            stateCode = state.code,
            aiInsightSummary = details.aiInsight,
            sourceTag = CachedDailyPanchangEntity.SOURCE_ONLINE_AI,
            updatedAtEpochMs = details.fetchedEpochMs
        )
        dailyPanchangDao.upsertPanchang(entity)
    }

    /**
     * Builds an offline [AiDailyPanchangDetails] fallback backed by the local Room database.
     * Reuses any previously cached AI insight if available, or computes & persists the local
     * astronomical Panchang calculation into Room.
     */
    suspend fun getOrBuildOfflineAiPanchangFallback(
        year: Int,
        monthOneBased: Int,
        day: Int,
        language: IndianLanguage,
        state: IndianState,
        locationLabel: String,
        almanacName: String,
        latitude: Double? = null,
        longitude: Double? = null,
        isGpsLocation: Boolean = false
    ): AiDailyPanchangDetails {
        val dateIso = "%04d-%02d-%02d".format(year, monthOneBased, day)
        val key = CachedDailyPanchangEntity.buildKey(dateIso, language.code, state.code)
        val cachedEntity = withContext(ioDispatcher) { dailyPanchangDao.getPanchangOnce(key) }

        val resolvedEntity = if (cachedEntity != null) {
            cachedEntity
        } else {
            val computed = withContext(computeDispatcher) {
                PanchangEngine.computeForDate(
                    year = year,
                    monthOneBased = monthOneBased,
                    day = day,
                    language = language,
                    state = state,
                    latitude = latitude,
                    longitude = longitude,
                    locationLabel = locationLabel,
                    isGpsLocation = isGpsLocation
                )
            }
            val newEntity = CachedDailyPanchangEntity.fromPanchangInfo(
                info = computed,
                languageCode = language.code,
                stateCode = state.code,
                sourceTag = CachedDailyPanchangEntity.SOURCE_OFFLINE_CALC
            )
            withContext(ioDispatcher) { dailyPanchangDao.upsertPanchang(newEntity) }
            newEntity
        }

        val offlineInsight = resolvedEntity.aiInsightSummary.takeIf { it.isNotBlank() }
            ?: "Offline Room Panchang (${resolvedEntity.locationLabel}): ${resolvedEntity.tithiName} (${resolvedEntity.pakshaName}), " +
                "${resolvedEntity.nakshatraName} Nakshatra · Abhijit Muhurat ${resolvedEntity.abhijitMuhurat} · Rahu Kaal ${resolvedEntity.rahuKaal}."

        return AiDailyPanchangDetails(
            dateIso = resolvedEntity.dateIso,
            languageCode = language.code,
            stateName = state.displayName,
            locationLabel = resolvedEntity.locationLabel.ifBlank { locationLabel },
            almanacName = almanacName,
            tithi = resolvedEntity.tithiName,
            paksha = resolvedEntity.pakshaName,
            nakshatra = resolvedEntity.nakshatraName,
            yoga = resolvedEntity.yogaName,
            karana = resolvedEntity.karanaName,
            hinduMasa = resolvedEntity.hinduMasaName,
            sunriseTime = resolvedEntity.sunriseTime,
            sunsetTime = resolvedEntity.sunsetTime,
            abhijitMuhurat = resolvedEntity.abhijitMuhurat,
            rahuKaal = resolvedEntity.rahuKaal,
            aiInsight = offlineInsight,
            fetchedEpochMs = resolvedEntity.updatedAtEpochMs
        )
    }

    suspend fun cacheFestivalsForBucket(
        state: IndianState,
        year: Int,
        records: List<HolidayRecord>
    ) = withContext(ioDispatcher) {
        if (records.isEmpty()) return@withContext
        val bucket = CachedFestivalEntity.bucketKey(state, year)
        val nowMs = System.currentTimeMillis()
        val entities = records
            .distinctBy { it.id }
            .map { CachedFestivalEntity.fromHolidayRecord(bucket, it, nowMs) }
        cachedFestivalDao.deleteBucket(bucket)
        cachedFestivalDao.upsertAll(entities)
    }

    /**
     * Loads cached regional & national festivals for [state] and [year] from Room SQLite.
     * If the bucket is empty, seeds Room deterministically from [HolidayDatabase] for full offline access.
     */
    suspend fun getOrSeedFestivalsForStateAndYear(
        state: IndianState,
        year: Int
    ): List<HolidayRecord> {
        val bucket = CachedFestivalEntity.bucketKey(state, year)
        val cached = withContext(ioDispatcher) { cachedFestivalDao.getHolidaysForBucketOnce(bucket) }
        if (cached.isNotEmpty()) {
            return cached.map { it.toHolidayRecord() }
        }
        val seeded = withContext(computeDispatcher) {
            HolidayDatabase.forStateAndYear(state, year)
        }
        if (seeded.isNotEmpty()) {
            cacheFestivalsForBucket(state, year, seeded)
        }
        return seeded
    }

    /**
     * Pre-computes and persists a rolling window of Daily Panchang calculations plus the full
     * year's regional & national festival records into Room SQLite for instant offline fallback.
     */
    suspend fun warmOfflineWindow(
        centerYear: Int,
        centerMonth: Int,
        centerDay: Int,
        language: IndianLanguage,
        state: IndianState,
        latitude: Double? = null,
        longitude: Double? = null,
        locationLabel: String? = null,
        isGpsLocation: Boolean = false,
        daysBefore: Int = 15,
        daysAfter: Int = 30
    ): WarmOfflineCacheResult {
        _isWarmingCache.value = true
        _statusOverride.value = null
        try {
            val panchangEntities = withContext(computeDispatcher) {
                val baseCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, centerYear)
                    set(Calendar.MONTH, (centerMonth - 1).coerceIn(0, 11))
                    set(Calendar.DAY_OF_MONTH, centerDay.coerceIn(1, 31))
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val nowMs = System.currentTimeMillis()
                buildList {
                    for (offset in -daysBefore..daysAfter) {
                        val iterCal = (baseCal.clone() as Calendar).apply {
                            add(Calendar.DAY_OF_MONTH, offset)
                        }
                        val y = iterCal.get(Calendar.YEAR)
                        val m = iterCal.get(Calendar.MONTH) + 1
                        val d = iterCal.get(Calendar.DAY_OF_MONTH)
                        val info = PanchangEngine.computeForDate(
                            year = y,
                            monthOneBased = m,
                            day = d,
                            language = language,
                            state = state,
                            latitude = latitude,
                            longitude = longitude,
                            locationLabel = locationLabel,
                            isGpsLocation = isGpsLocation
                        )
                        add(
                            CachedDailyPanchangEntity.fromPanchangInfo(
                                info = info,
                                languageCode = language.code,
                                stateCode = state.code,
                                sourceTag = CachedDailyPanchangEntity.SOURCE_OFFLINE_CALC,
                                updatedAtEpochMs = nowMs
                            )
                        )
                    }
                }
            }

            withContext(ioDispatcher) {
                dailyPanchangDao.upsertAllPanchang(panchangEntities)
            }

            val existingFestivals = withContext(ioDispatcher) {
                cachedFestivalDao.getHolidaysForBucketOnce(CachedFestivalEntity.bucketKey(state, centerYear))
            }
            val festivalCount = if (existingFestivals.isEmpty()) {
                val seeded = withContext(computeDispatcher) {
                    HolidayDatabase.forStateAndYear(state, centerYear)
                }
                cacheFestivalsForBucket(state, centerYear, seeded)
                seeded.size
            } else {
                existingFestivals.size
            }

            return WarmOfflineCacheResult(
                cachedPanchangCount = panchangEntities.size,
                cachedFestivalCount = festivalCount,
                year = centerYear,
                stateDisplayName = state.displayName,
                languageNativeName = language.nativeName
            )
        } finally {
            _isWarmingCache.value = false
        }
    }

    suspend fun clearAllCache() = withContext(ioDispatcher) {
        dailyPanchangDao.clearAll()
        cachedFestivalDao.clearAll()
        _statusOverride.value = "Offline Room cache cleared; fresh calculations will re-cache automatically"
    }

    companion object {
        @Volatile
        private var instance: OfflinePanchangFestivalRepository? = null

        fun getInstance(context: Context): OfflinePanchangFestivalRepository {
            return instance ?: synchronized(this) {
                instance ?: run {
                    val db = BharatOfflineDatabase.getInstance(context)
                    OfflinePanchangFestivalRepository(
                        dailyPanchangDao = db.dailyPanchangDao(),
                        cachedFestivalDao = db.cachedFestivalDao()
                    ).also { instance = it }
                }
            }
        }
    }
}
