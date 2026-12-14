package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rewards")
data class RewardItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val pointsCost: Int = 50,
    val stock: Int = 10,
    val iconKey: String = "medal",
    val isActive: Boolean = true
)

@Entity(tableName = "reward_redemptions")
data class RewardRedemption(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentNisn: String,
    val studentName: String,
    val rewardId: Long,
    val rewardTitle: String,
    val pointsCost: Int,
    val status: String = "MENUNGGU", // MENUNGGU, DISETUJUI, DITOLAK
    val timestamp: Long = System.currentTimeMillis()
)
