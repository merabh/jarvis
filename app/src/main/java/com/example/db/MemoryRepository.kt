package com.example.db

import kotlinx.coroutines.flow.Flow

class MemoryRepository(private val memoryDao: MemoryDao) {
    val allMemories: Flow<List<MemoryEntity>> = memoryDao.getAllMemories()

    suspend fun saveMemory(category: String, key: String, value: String, importance: Int = 1) {
        val existing = memoryDao.getMemoryByKey(key)
        if (existing != null) {
            memoryDao.updateMemoryValue(key, value)
        } else {
            val memory = MemoryEntity(
                category = category,
                memoryKey = key,
                memoryValue = value,
                importance = importance
            )
            memoryDao.insertMemory(memory)
        }
    }
    
    suspend fun getMemoryContextString(): String {
        val memories = memoryDao.getMemoriesByCategory("USER_PROFILE") + 
                       memoryDao.getMemoriesByCategory("PREFERENCE") + 
                       memoryDao.getMemoriesByCategory("CONVERSATION")
        if (memories.isEmpty()) return "No memories saved yet."
        
        return memories.joinToString("; ") { "${it.memoryKey}: ${it.memoryValue}" }
    }

    suspend fun deleteMemory(id: Int) {
        memoryDao.deleteMemoryById(id)
    }

    suspend fun clearAll() {
        memoryDao.clearAllMemories()
    }
}
