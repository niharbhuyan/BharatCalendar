package com.example.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyPanchangDao {

    @Query("SELECT * FROM cached_daily_panchang WHERE cacheKey = :cacheKey LIMIT 1")
    fun observePanchang(cacheKey: String): Flow<CachedDailyPanchangEntity?>

    @Query(
        "SELECT * FROM cached_daily_panchang " +
            "WHERE dateIso LIKE :yearMonthPrefix || '%' " +
            "AND languageCode = :languageCode " +
            "AND stateCode = :stateCode " +
            "ORDER BY dateIso ASC"
    )
    fun observeMonthPanchang(
        yearMonthPrefix: String,
        languageCode: String,
        stateCode: String
    ): Flow<List<CachedDailyPanchangEntity>>

    @Query("SELECT COUNT(*) FROM cached_daily_panchang")
    fun observeCachedCount(): Flow<Int>

    @Query("SELECT MAX(updatedAtEpochMs) FROM cached_daily_panchang")
    fun observeLastUpdatedEpochMs(): Flow<Long?>

    @Query("SELECT * FROM cached_daily_panchang WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getPanchangOnce(cacheKey: String): CachedDailyPanchangEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPanchang(entity: CachedDailyPanchangEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllPanchang(entities: List<CachedDailyPanchangEntity>)

    @Query("DELETE FROM cached_daily_panchang WHERE updatedAtEpochMs < :cutoffEpochMs")
    suspend fun deleteOlderThan(cutoffEpochMs: Long)

    @Query("DELETE FROM cached_daily_panchang")
    suspend fun clearAll()
}

@Dao
interface CachedFestivalDao {

    @Query("SELECT * FROM cached_festivals WHERE bucketKey = :bucketKey ORDER BY month ASC, day ASC, defaultName ASC")
    fun observeHolidaysForBucket(bucketKey: String): Flow<List<CachedFestivalEntity>>

    @Query(
        "SELECT * FROM cached_festivals " +
            "WHERE bucketKey = :bucketKey AND month = :month " +
            "ORDER BY day ASC, defaultName ASC"
    )
    fun observeHolidaysForMonth(bucketKey: String, month: Int): Flow<List<CachedFestivalEntity>>

    @Query("SELECT COUNT(*) FROM cached_festivals")
    fun observeCachedCount(): Flow<Int>

    @Query("SELECT MAX(updatedAtEpochMs) FROM cached_festivals")
    fun observeLastUpdatedEpochMs(): Flow<Long?>

    @Query("SELECT * FROM cached_festivals WHERE bucketKey = :bucketKey ORDER BY month ASC, day ASC, defaultName ASC")
    suspend fun getHolidaysForBucketOnce(bucketKey: String): List<CachedFestivalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CachedFestivalEntity>)

    @Query("DELETE FROM cached_festivals WHERE bucketKey = :bucketKey")
    suspend fun deleteBucket(bucketKey: String)

    @Query("DELETE FROM cached_festivals")
    suspend fun clearAll()
}
