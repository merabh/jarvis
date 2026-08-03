package com.example.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KnowledgeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChunk(knowledge: KnowledgeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChunks(knowledgeList: List<KnowledgeEntity>)

    @Query("SELECT * FROM knowledge ORDER BY createdAt DESC")
    fun getAllKnowledgeFlow(): Flow<List<KnowledgeEntity>>

    @Query("SELECT DISTINCT fileName FROM knowledge ORDER BY createdAt DESC")
    fun getAllDocumentNamesFlow(): Flow<List<String>>

    @Query("SELECT * FROM knowledge WHERE fileName = :fileName")
    suspend fun getChunksForDocument(fileName: String): List<KnowledgeEntity>

    // Simple keyword search for Retrieval
    @Query("SELECT * FROM knowledge WHERE contentChunk LIKE '%' || :query || '%' OR fileName LIKE '%' || :query || '%' LIMIT 5")
    suspend fun searchKnowledge(query: String): List<KnowledgeEntity>

    @Query("DELETE FROM knowledge WHERE fileName = :fileName")
    suspend fun deleteDocument(fileName: String)

    @Query("DELETE FROM knowledge")
    suspend fun clearAll()
}
