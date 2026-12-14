package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.RewardItem
import com.example.data.model.RewardRedemption
import kotlinx.coroutines.flow.Flow

@Dao
interface RewardDao {
    @Query("SELECT * FROM rewards WHERE isActive = 1 ORDER BY pointsCost ASC")
    fun getAllRewardsFlow(): Flow<List<RewardItem>>

    @Query("SELECT * FROM rewards ORDER BY pointsCost ASC")
    suspend fun getAllRewardsList(): List<RewardItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReward(item: RewardItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRewards(items: List<RewardItem>)

    @Update
    suspend fun updateReward(item: RewardItem)

    @Delete
    suspend fun deleteReward(item: RewardItem)

    @Query("SELECT COUNT(*) FROM rewards")
    suspend fun getRewardCount(): Int

    // Redemptions
    @Query("SELECT * FROM reward_redemptions ORDER BY timestamp DESC")
    fun getAllRedemptionsFlow(): Flow<List<RewardRedemption>>

    @Query("SELECT * FROM reward_redemptions WHERE studentNisn = :nisn ORDER BY timestamp DESC")
    fun getRedemptionsForStudentFlow(nisn: String): Flow<List<RewardRedemption>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRedemption(redemption: RewardRedemption)

    @Update
    suspend fun updateRedemption(redemption: RewardRedemption)

    @Query("UPDATE reward_redemptions SET status = :status WHERE id = :id")
    suspend fun updateRedemptionStatus(id: Long, status: String)
}
