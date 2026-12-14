package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "point_transactions")
data class PointTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentNisn: String,
    val studentName: String,
    val className: String,
    val ruleTitle: String,
    val category: String,
    val points: Int,
    val recordedBy: String,
    val recordedByRole: String = "GURU",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isSyncedToSheet: Boolean = false
)
