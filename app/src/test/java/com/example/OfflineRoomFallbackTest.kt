package com.example

import com.example.data.ai.AiDailyPanchangDetails
import com.example.data.holidays.CulturalSignificance
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.local.room.CachedDailyPanchangEntity
import com.example.data.local.room.CachedFestivalDao
import com.example.data.local.room.CachedFestivalEntity
import com.example.data.local.room.DailyPanchangDao
import com.example.data.local.room.OfflinePanchangFestivalRepository
import com.example.localization.IndianLanguageRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineRoomFallbackTest {

    private class FakeDailyPanchangDao : DailyPanchangDao {
        private val table = MutableStateFlow<Map<String, CachedDailyPanchangEntity>>(emptyMap())

        override fun observePanchang(cacheKey: String): Flow<CachedDailyPanchangEntity?> =
            table.map { it[cacheKey] }

        override fun observeMonthPanchang(
            yearMonthPrefix: String,
            languageCode: String,
            stateCode: String
        ): Flow<List<CachedDailyPanchangEntity>> = table.map { map ->
            map.values
                .filter {
                    it.dateIso.startsWith(yearMonthPrefix) &&
                        it.languageCode == languageCode &&
                        it.stateCode == stateCode
                }
                .sortedBy { it.dateIso }
        }

        override fun observeCachedCount(): Flow<Int> = table.map { it.size }

        override fun observeLastUpdatedEpochMs(): Flow<Long?> =
            table.map { map -> map.values.maxOfOrNull { it.updatedAtEpochMs } }

        override suspend fun getPanchangOnce(cacheKey: String): CachedDailyPanchangEntity? =
            table.value[cacheKey]

        override suspend fun upsertPanchang(entity: CachedDailyPanchangEntity) {
            table.value = table.value + (entity.cacheKey to entity)
        }

        override suspend fun upsertAllPanchang(entities: List<CachedDailyPanchangEntity>) {
            val next = table.value.toMutableMap()
            entities.forEach { next[it.cacheKey] = it }
            table.value = next
        }

        override suspend fun deleteOlderThan(cutoffEpochMs: Long) {
            table.value = table.value.filterValues { it.updatedAtEpochMs >= cutoffEpochMs }
        }

        override suspend fun clearAll() {
            table.value = emptyMap()
        }
    }

    private class FakeCachedFestivalDao : CachedFestivalDao {
        private val table = MutableStateFlow<Map<String, CachedFestivalEntity>>(emptyMap())

        override fun observeHolidaysForBucket(bucketKey: String): Flow<List<CachedFestivalEntity>> =
            table.map { map ->
                map.values
                    .filter { it.bucketKey == bucketKey }
                    .sortedWith(compareBy({ it.month }, { it.day }, { it.defaultName }))
            }

        override fun observeHolidaysForMonth(bucketKey: String, month: Int): Flow<List<CachedFestivalEntity>> =
            table.map { map ->
                map.values
                    .filter { it.bucketKey == bucketKey && it.month == month }
                    .sortedWith(compareBy({ it.day }, { it.defaultName }))
            }

        override fun observeCachedCount(): Flow<Int> = table.map { it.size }

        override fun observeLastUpdatedEpochMs(): Flow<Long?> =
            table.map { map -> map.values.maxOfOrNull { it.updatedAtEpochMs } }

        override suspend fun getHolidaysForBucketOnce(bucketKey: String): List<CachedFestivalEntity> =
            table.value.values
                .filter { it.bucketKey == bucketKey }
                .sortedWith(compareBy({ it.month }, { it.day }, { it.defaultName }))

        override suspend fun upsertAll(entities: List<CachedFestivalEntity>) {
            val next = table.value.toMutableMap()
            entities.forEach { next[it.recordKey] = it }
            table.value = next
        }

        override suspend fun deleteBucket(bucketKey: String) {
            table.value = table.value.filterValues { it.bucketKey != bucketKey }
        }

        override suspend fun clearAll() {
            table.value = emptyMap()
        }
    }

    @Test
    fun entityRoundTrips_preserveFullPanchangAndLocalizedFestivalData() {
        val hi = IndianLanguageRegistry.byCode("hi")
        val panchang = PanchangEngine.computeForDate(
            year = 2026,
            monthOneBased = 11,
            day = 8,
            language = hi,
            state = IndianState.UTTAR_PRADESH
        )

        val panchangEntity = CachedDailyPanchangEntity.fromPanchangInfo(
            info = panchang,
            languageCode = hi.code,
            stateCode = IndianState.UTTAR_PRADESH.code,
            aiInsightSummary = "शुभ दीपावली पंचांग सारांश",
            sourceTag = CachedDailyPanchangEntity.SOURCE_ONLINE_AI
        )
        val restoredPanchang = panchangEntity.toPanchangInfo()

        assertEquals(panchang.dateIso, restoredPanchang.dateIso)
        assertEquals(panchang.tithiName, restoredPanchang.tithiName)
        assertEquals(panchang.nakshatraName, restoredPanchang.nakshatraName)
        assertEquals(panchang.abhijitMuhurat, restoredPanchang.abhijitMuhurat)
        assertEquals(panchang.rahuKaal, restoredPanchang.rahuKaal)
        assertEquals(panchang.auspiciousTimings.size, restoredPanchang.auspiciousTimings.size)
        assertEquals(panchang.inauspiciousTimings.size, restoredPanchang.inauspiciousTimings.size)

        val holiday = HolidayRecord(
            id = "diwali_2026_room_test",
            year = 2026,
            month = 11,
            day = 8,
            defaultName = "Diwali",
            localizedNames = mapOf("hi" to "दीपावली", "ta" to "தீபாவளி", "bn" to "দীপাবলি"),
            states = setOf(IndianState.ALL_INDIA, IndianState.MAHARASHTRA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Hindu Festival of Lights",
            description = "Deepavali celebration with lamps and Lakshmi Puja.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            isLiveFetched = true
        )
        val bucket = CachedFestivalEntity.bucketKey(IndianState.MAHARASHTRA, 2026)
        val restoredHoliday = CachedFestivalEntity.fromHolidayRecord(bucket, holiday).toHolidayRecord()

        assertEquals(holiday.id, restoredHoliday.id)
        assertEquals("दीपावली", restoredHoliday.localizedNames["hi"])
        assertEquals("தீபாவளி", restoredHoliday.localizedNames["ta"])
        assertEquals(holiday.states, restoredHoliday.states)
        assertEquals(holiday.religion, restoredHoliday.religion)
        assertEquals(holiday.significance, restoredHoliday.significance)
        assertTrue(restoredHoliday.gazetted)
        assertTrue(restoredHoliday.isLiveFetched)
    }

    @Test
    fun repository_computesCachesAndServesOfflinePanchangAndFestivalFallbacks() = runTest {
        val panchangDao = FakeDailyPanchangDao()
        val festivalDao = FakeCachedFestivalDao()
        val repo = OfflinePanchangFestivalRepository(
            dailyPanchangDao = panchangDao,
            cachedFestivalDao = festivalDao,
            ioDispatcher = Dispatchers.Unconfined,
            computeDispatcher = Dispatchers.Unconfined
        )

        val ta = IndianLanguageRegistry.byCode("ta")
        val state = IndianState.TAMIL_NADU

        // 1. Panchang cache miss computes & persists into Room
        val computed = repo.getOrComputePanchang(
            year = 2026,
            monthOneBased = 1,
            day = 14,
            language = ta,
            state = state
        )
        assertEquals("2026-01-14", computed.dateIso)
        val observedPanchang = repo.observeCachedPanchang("2026-01-14", "ta", state).first()
        assertNotNull(observedPanchang)
        assertEquals(computed.tithiName, observedPanchang!!.tithiName)

        // 2. AI enrichment persists into Room and is served back offline
        val onlineAi = AiDailyPanchangDetails(
            dateIso = "2026-01-14",
            languageCode = "ta",
            stateName = state.displayName,
            locationLabel = state.displayName,
            almanacName = "Tamil Panchangam",
            tithi = computed.tithiName,
            paksha = computed.pakshaName,
            nakshatra = computed.nakshatraName,
            yoga = computed.yogaName,
            karana = computed.karanaName,
            hinduMasa = computed.hinduMasaName,
            sunriseTime = computed.sunriseTime,
            sunsetTime = computed.sunsetTime,
            abhijitMuhurat = computed.abhijitMuhurat,
            rahuKaal = computed.rahuKaal,
            aiInsight = "தைப்பொங்கல் நல்வாழ்த்துக்கள் — அபிஜித் முகூர்த்தம் மிகவும் சுபம்."
        )
        repo.cacheAiPanchangDetails(onlineAi, computed, state)

        val offlineAi = repo.getOrBuildOfflineAiPanchangFallback(
            year = 2026,
            monthOneBased = 1,
            day = 14,
            language = ta,
            state = state,
            locationLabel = state.displayName,
            almanacName = "Tamil Panchangam"
        )
        assertEquals(onlineAi.aiInsight, offlineAi.aiInsight)

        // 3. Offline fallback on an uncached date computes & persists deterministically
        val coldOfflineAi = repo.getOrBuildOfflineAiPanchangFallback(
            year = 2026,
            monthOneBased = 4,
            day = 14,
            language = ta,
            state = state,
            locationLabel = state.displayName,
            almanacName = "Tamil Panchangam"
        )
        assertEquals("2026-04-14", coldOfflineAi.dateIso)
        assertTrue(coldOfflineAi.aiInsight.contains("Offline Room Panchang"))

        // 4. Festival seeding & reactive observation
        val seededFestivals = repo.getOrSeedFestivalsForStateAndYear(state, 2026)
        assertTrue("Expected seeded Tamil Nadu 2026 holidays", seededFestivals.isNotEmpty())
        val observedFestivals = repo.observeCachedFestivals(state, 2026).first()
        assertEquals(seededFestivals.size, observedFestivals.size)

        // 5. Rolling offline cache warm & stats flow
        val warmResult = repo.warmOfflineWindow(
            centerYear = 2026,
            centerMonth = 10,
            centerDay = 15,
            language = ta,
            state = state,
            daysBefore = 5,
            daysAfter = 5
        )
        assertEquals(11, warmResult.cachedPanchangCount)
        assertTrue(warmResult.cachedFestivalCount > 0)

        val stats = repo.observeCacheStats().first()
        assertTrue(stats.isOfflineFallbackReady)
        assertTrue(stats.cachedPanchangDays >= 11)
        assertEquals(seededFestivals.size, stats.cachedFestivalRecords)

        // 6. Clear cache resets Room tables cleanly
        repo.clearAllCache()
        val clearedStats = repo.observeCacheStats().first()
        assertEquals(0, clearedStats.cachedPanchangDays)
        assertEquals(0, clearedStats.cachedFestivalRecords)
        assertFalse(clearedStats.isOfflineFallbackReady)
    }
}
