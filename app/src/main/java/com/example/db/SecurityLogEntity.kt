package com.example.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "security_logs")
data class SecurityLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val actionType: String,
    val parameters: String,
    val riskLevel: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String // "EXECUTED", "BLOCKED", "CONFIRMED", "DENIED"
)
