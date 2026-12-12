package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BetSlipDao {
    @Query("SELECT * FROM bet_slips ORDER BY createdAtMillis DESC")
    fun observeAllSlips(): Flow<List<BetSlipEntity>>

    @Query("SELECT * FROM bet_slips WHERE isSaved = 1 ORDER BY createdAtMillis DESC")
    fun observeSavedSlips(): Flow<List<BetSlipEntity>>

    @Query(
        "SELECT * FROM bet_slips WHERE dateKey = :dateKey AND oddsTarget = :oddsTarget AND sportFilter = :sportFilter ORDER BY createdAtMillis DESC LIMIT 1"
    )
    suspend fun findDailySlip(
        dateKey: String,
        oddsTarget: String,
        sportFilter: String
    ): BetSlipEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSlip(entity: BetSlipEntity)

    @Query("UPDATE bet_slips SET status = :status WHERE id = :slipId")
    suspend fun updateStatus(slipId: String, status: String)

    @Query("UPDATE bet_slips SET isSaved = :isSaved WHERE id = :slipId")
    suspend fun updateSaved(slipId: String, isSaved: Boolean)

    @Query("DELETE FROM bet_slips WHERE id = :slipId")
    suspend fun deleteSlip(slipId: String)
}
