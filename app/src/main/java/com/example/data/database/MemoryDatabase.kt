package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.MemoryEntry
import com.example.data.model.Mood
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Database(entities = [MemoryEntry::class], version = 1, exportSchema = false)
abstract class MemoryDatabase : RoomDatabase() {

    abstract fun memoryDao(): MemoryDao

    companion object {
        @Volatile
        private var INSTANCE: MemoryDatabase? = null

        fun getDatabase(context: Context): MemoryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MemoryDatabase::class.java,
                    "memory_calendar_db"
                )
                    .addCallback(DatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val context: Context
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.memoryDao())
                    }
                }
            }

            private suspend fun populateInitialData(dao: MemoryDao) {
                if (dao.getMemoryCount() > 0) return

                val today = LocalDate.now()
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

                // Sample 1: Today
                val memoryToday = MemoryEntry(
                    dateString = today.format(formatter),
                    year = today.year,
                    month = today.monthValue,
                    dayOfMonth = today.dayOfMonth,
                    dayOfWeek = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                    title = "Beautiful Morning Coffee & Journaling",
                    content = "Started the day early with a warm cup of coffee and fresh journal notes. Sunlight streaming into the living room made everything feel peaceful and energized.",
                    mood = Mood.PEACEFUL.label,
                    moodEmoji = Mood.PEACEFUL.emoji,
                    moodColorHex = Mood.PEACEFUL.colorHex,
                    imageUris = "android.resource://${context.packageName}/drawable/sample_coffee_memory_1786189647755",
                    tags = "morning, coffee, reflection, peaceful",
                    location = "Home Cafe",
                    isFavorite = true
                )

                // Sample 2: Yesterday
                val yesterday = today.minusDays(1)
                val memoryYesterday = MemoryEntry(
                    dateString = yesterday.format(formatter),
                    year = yesterday.year,
                    month = yesterday.monthValue,
                    dayOfMonth = yesterday.dayOfMonth,
                    dayOfWeek = yesterday.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                    title = "Sunset Stroll by the Lakeside",
                    content = "Took a long relaxing evening walk by the lake. The golden hour reflection on the calm water was breathtaking. Took photos to remember this sunset.",
                    mood = Mood.NOSTALGIC.label,
                    moodEmoji = Mood.NOSTALGIC.emoji,
                    moodColorHex = Mood.NOSTALGIC.colorHex,
                    imageUris = "android.resource://${context.packageName}/drawable/sample_sunset_memory_1786189633147",
                    tags = "sunset, lake, nature, goldenhour",
                    location = "Erie Waterfront Park",
                    isFavorite = true
                )

                // Sample 3: 3 days ago
                val threeDaysAgo = today.minusDays(3)
                val memoryThreeDaysAgo = MemoryEntry(
                    dateString = threeDaysAgo.format(formatter),
                    year = threeDaysAgo.year,
                    month = threeDaysAgo.monthValue,
                    dayOfMonth = threeDaysAgo.dayOfMonth,
                    dayOfWeek = threeDaysAgo.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                    title = "Family Sunday Dinner & Laughs",
                    content = "Gathered with family for homemade pasta and berry pie. Played board games until late. Grateful for these warm moments together.",
                    mood = Mood.GRATEFUL.label,
                    moodEmoji = Mood.GRATEFUL.emoji,
                    moodColorHex = Mood.GRATEFUL.colorHex,
                    imageUris = "",
                    tags = "family, dinner, gratitude, weekend",
                    location = "Grandma's House",
                    isFavorite = false
                )

                // Sample 4: 5 days ago
                val fiveDaysAgo = today.minusDays(5)
                val memoryFiveDaysAgo = MemoryEntry(
                    dateString = fiveDaysAgo.format(formatter),
                    year = fiveDaysAgo.year,
                    month = fiveDaysAgo.monthValue,
                    dayOfMonth = fiveDaysAgo.dayOfMonth,
                    dayOfWeek = fiveDaysAgo.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                    title = "Achieved New Project Milestone",
                    content = "Completed the core architectural launch for our app design! Feeling immensely inspired and eager for the next phase.",
                    mood = Mood.INSPIRED.label,
                    moodEmoji = Mood.INSPIRED.emoji,
                    moodColorHex = Mood.INSPIRED.colorHex,
                    imageUris = "",
                    tags = "coding, milestone, success, excitement",
                    location = "Tech Studio",
                    isFavorite = false
                )

                dao.insertMemory(memoryToday)
                dao.insertMemory(memoryYesterday)
                dao.insertMemory(memoryThreeDaysAgo)
                dao.insertMemory(memoryFiveDaysAgo)
            }
        }
    }
}
