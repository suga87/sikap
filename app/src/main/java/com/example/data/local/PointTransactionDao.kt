package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.PointTransaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PointTransactionDao {
    @Query("SELECT * FROM point_transactions ORDER BY timestamp DESC")
    fun getAllTransactionsFlow(): Flow<List<PointTransaction>>

    @Query("SELECT * FROM point_transactions ORDER BY timestamp DESC")
    suspend fun getAllTransactionsList(): List<PointTransaction>

    @Query("SELECT * FROM point_transactions WHERE studentNisn = :nisn ORDER BY timestamp DESC")
    fun getTransactionsForStudentFlow(nisn: String): Flow<List<PointTransaction>>

    @Query("SELECT * FROM point_transactions WHERE studentNisn = :nisn ORDER BY timestamp DESC")
    suspend fun getTransactionsForStudentList(nisn: String): List<PointTransaction>

    @Query("SELECT * FROM point_transactions WHERE isSyncedToSheet = 0")
    suspend fun getUnsyncedTransactions(): List<PointTransaction>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: PointTransaction): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<PointTransaction>)

    @Query("UPDATE point_transactions SET isSyncedToSheet = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Long>)

    @Query("DELETE FROM point_transactions")
    suspend fun deleteAllTransactions()

    @Query("SELECT COUNT(*) FROM point_transactions")
    fun getTransactionCountFlow(): Flow<Int>
}
