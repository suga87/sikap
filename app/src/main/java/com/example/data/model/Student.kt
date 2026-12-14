package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey val nisn: String,
    val name: String,
    val className: String,
    val gender: String = "L", // "L" or "P"
    val parentPhone: String = "",
    val parentName: String = "",
    val positivePoints: Int = 0,
    val violationPoints: Int = 0,
    val redeemedPoints: Int = 0,
    val currentPoints: Int = 0,
    val avatarColorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastUpdated: Long = System.currentTimeMillis()
) {
    val characterLevel: String
        get() = when {
            currentPoints >= 150 -> "Bintang Emas (Teladan Utama)"
            currentPoints >= 100 -> "Bintang Perak (Siswa Berbudi)"
            currentPoints >= 50 -> "Bintang Perunggu (Disiplin Baik)"
            currentPoints >= 0 -> "Tunas Karakter (Standar)"
            else -> "Perlu Bimbingan Konseling"
        }
}
