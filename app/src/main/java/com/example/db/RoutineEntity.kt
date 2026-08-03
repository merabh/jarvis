package com.example.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val routineName: String,
    val triggerPhrase: String,
    val actionsJson: String, // e.g. [{"action":"SET_VOLUME", "parameter":"20"}, ...]
    val createdAt: Long = System.currentTimeMillis(),
    val enabled: Boolean = true
)
