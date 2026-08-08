package com.example.data.repository

import com.example.data.database.MemoryDao
import com.example.data.model.MemoryEntry
import kotlinx.coroutines.flow.Flow

class MemoryRepository(private val memoryDao: MemoryDao) {

    val allMemories: Flow<List<MemoryEntry>> = memoryDao.getAllMemories()
    val favoriteMemories: Flow<List<MemoryEntry>> = memoryDao.getFavoriteMemories()

    fun getMemoriesForMonth(year: Int, month: Int): Flow<List<MemoryEntry>> {
        return memoryDao.getMemoriesForMonth(year, month)
    }

    fun getMemoryForDate(dateString: String): Flow<MemoryEntry?> {
        return memoryDao.getMemoryForDate(dateString)
    }

    fun searchMemories(query: String): Flow<List<MemoryEntry>> {
        return memoryDao.searchMemories(query)
    }

    fun getMemoriesByMood(mood: String): Flow<List<MemoryEntry>> {
        return memoryDao.getMemoriesByMood(mood)
    }

    suspend fun saveMemory(memory: MemoryEntry): Long {
        return memoryDao.insertMemory(memory)
    }

    suspend fun updateMemory(memory: MemoryEntry) {
        memoryDao.updateMemory(memory)
    }

    suspend fun deleteMemory(memory: MemoryEntry) {
        memoryDao.deleteMemory(memory)
    }

    suspend fun deleteMemoryById(id: Long) {
        memoryDao.deleteMemoryById(id)
    }
}
