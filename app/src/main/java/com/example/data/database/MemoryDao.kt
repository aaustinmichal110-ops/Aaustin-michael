package com.example.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.MemoryEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {

    @Query("SELECT * FROM memories ORDER BY dateString DESC, timestamp DESC")
    fun getAllMemories(): Flow<List<MemoryEntry>>

    @Query("SELECT * FROM memories WHERE year = :year AND month = :month ORDER BY dateString ASC")
    fun getMemoriesForMonth(year: Int, month: Int): Flow<List<MemoryEntry>>

    @Query("SELECT * FROM memories WHERE dateString = :dateString LIMIT 1")
    fun getMemoryForDate(dateString: String): Flow<MemoryEntry?>

    @Query("SELECT * FROM memories WHERE dateString = :dateString LIMIT 1")
    suspend fun getMemoryForDateSync(dateString: String): MemoryEntry?

    @Query("SELECT * FROM memories WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' ORDER BY dateString DESC")
    fun searchMemories(query: String): Flow<List<MemoryEntry>>

    @Query("SELECT * FROM memories WHERE mood = :mood ORDER BY dateString DESC")
    fun getMemoriesByMood(mood: String): Flow<List<MemoryEntry>>

    @Query("SELECT * FROM memories WHERE isFavorite = 1 ORDER BY dateString DESC")
    fun getFavoriteMemories(): Flow<List<MemoryEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: MemoryEntry): Long

    @Update
    suspend fun updateMemory(memory: MemoryEntry)

    @Delete
    suspend fun deleteMemory(memory: MemoryEntry)

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun deleteMemoryById(id: Long)

    @Query("SELECT COUNT(*) FROM memories")
    suspend fun getMemoryCount(): Int
}
