package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RuleType {
    POSITIVE,
    VIOLATION
}

@Entity(tableName = "point_rules")
data class PointRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val title: String,
    val description: String = "",
    val category: String,
    val type: RuleType,
    val points: Int // positive value for POSITIVE, negative or deduction amount for VIOLATION
)
