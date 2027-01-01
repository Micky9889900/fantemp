package com.frostcore.fantemp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TempSampleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sample: TempSampleEntity)

    @Query("SELECT * FROM temp_samples WHERE timestampMs >= :sinceMs ORDER BY timestampMs ASC")
    fun observeSince(sinceMs: Long): Flow<List<TempSampleEntity>>

    @Query("SELECT * FROM temp_samples ORDER BY timestampMs DESC LIMIT 1")
    suspend fun getLatest(): TempSampleEntity?

    @Query("SELECT * FROM temp_samples ORDER BY timestampMs DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<TempSampleEntity>

    @Query("DELETE FROM temp_samples WHERE timestampMs < :olderThanMs")
    suspend fun pruneOlderThan(olderThanMs: Long)
}
