package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memories")
data class MemoryEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateString: String, // Format: yyyy-MM-dd
    val year: Int,
    val month: Int, // 1 - 12
    val dayOfMonth: Int,
    val dayOfWeek: String, // e.g., "Saturday"
    val title: String,
    val content: String,
    val mood: String, // Mood label e.g., "Joyful"
    val moodEmoji: String,
    val moodColorHex: String,
    val imageUris: String = "", // Comma-separated URIs or drawable res names
    val tags: String = "", // Comma-separated tags
    val location: String = "",
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getImageList(): List<String> {
        if (imageUris.isBlank()) return emptyList()
        return imageUris.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    fun getTagList(): List<String> {
        if (tags.isBlank()) return emptyList()
        return tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}
