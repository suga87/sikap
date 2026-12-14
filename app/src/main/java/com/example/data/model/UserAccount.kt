package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole {
    ADMIN,
    GURU,
    SISWA
}

@Entity(tableName = "users")
data class UserAccount(
    @PrimaryKey val username: String,
    val passwordHash: String,
    val fullName: String,
    val role: UserRole,
    val studentNisn: String? = null,
    val phoneNumber: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
