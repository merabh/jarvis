package com.example.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // e.g. "USER_PROFILE", "PREFERENCE", "CONVERSATION"
    val memoryKey: String, // e.g. "name", "language", "interaction_style"
    val memoryValue: String,
    val timestamp: Long = System.currentTimeMillis(),
    val importance: Int = 1 // 1=low, 2=medium, 3=high
)
