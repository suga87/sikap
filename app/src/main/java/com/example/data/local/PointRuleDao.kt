package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.PointRule
import com.example.data.model.RuleType
import kotlinx.coroutines.flow.Flow

@Dao
interface PointRuleDao {
    @Query("SELECT * FROM point_rules ORDER BY type ASC, category ASC, title ASC")
    fun getAllRulesFlow(): Flow<List<PointRule>>

    @Query("SELECT * FROM point_rules WHERE type = :type ORDER BY category ASC, points DESC")
    fun getRulesByTypeFlow(type: RuleType): Flow<List<PointRule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: PointRule)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<PointRule>)

    @Update
    suspend fun updateRule(rule: PointRule)

    @Delete
    suspend fun deleteRule(rule: PointRule)

    @Query("SELECT COUNT(*) FROM point_rules")
    suspend fun getRuleCount(): Int
}
