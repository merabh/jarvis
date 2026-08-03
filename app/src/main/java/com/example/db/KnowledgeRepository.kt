package com.example.db

import kotlinx.coroutines.flow.Flow

class KnowledgeRepository(private val knowledgeDao: KnowledgeDao) {
    val allKnowledge: Flow<List<KnowledgeEntity>> = knowledgeDao.getAllKnowledgeFlow()
    val allDocumentNames: Flow<List<String>> = knowledgeDao.getAllDocumentNamesFlow()

    suspend fun insertChunks(chunks: List<KnowledgeEntity>) {
        knowledgeDao.insertChunks(chunks)
    }

    suspend fun getChunksForDocument(fileName: String): List<KnowledgeEntity> {
        return knowledgeDao.getChunksForDocument(fileName)
    }

    suspend fun searchKnowledge(query: String): List<KnowledgeEntity> {
        return knowledgeDao.searchKnowledge(query)
    }

    suspend fun deleteDocument(fileName: String) {
        knowledgeDao.deleteDocument(fileName)
    }

    suspend fun clearAll() {
        knowledgeDao.clearAll()
    }
}
