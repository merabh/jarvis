package com.example.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_commands")
data class CommandEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val commandPattern: String,
    val actionType: String,
    val parameters: String,
    val language: String = "en",
    val enabled: Boolean = true
)
