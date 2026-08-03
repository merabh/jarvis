package com.example.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "knowledge")
data class KnowledgeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fileName: String,
    val contentChunk: String,
    val category: String,
    val sourcePath: String,
    val createdAt: Long = System.currentTimeMillis()
)
