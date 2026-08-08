package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.MemoryDatabase
import com.example.data.model.MemoryEntry
import com.example.data.model.Mood
import com.example.data.repository.MemoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

data class CalendarUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val currentMonth: YearMonth = YearMonth.now(),
    val memoriesMap: Map<String, MemoryEntry> = emptyMap(),
    val selectedDateMemory: MemoryEntry? = null,
    val allMemories: List<MemoryEntry> = emptyList(),
    val filteredMemories: List<MemoryEntry> = emptyList(),
    val searchQuery: String = "",
    val selectedMoodFilter: Mood? = null,
    val isEditorOpen: Boolean = false,
    val activeScreen: Int = 0, // 0 = Calendar, 1 = Timeline, 2 = Insights
    val selectedImagePreviewUri: String? = null
)

class MemoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MemoryRepository
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    val selectedDate = MutableStateFlow(LocalDate.now())
    val currentMonth = MutableStateFlow(YearMonth.now())
    val searchQuery = MutableStateFlow("")
    val selectedMoodFilter = MutableStateFlow<Mood?>(null)
    val isEditorOpen = MutableStateFlow(false)
    val activeScreen = MutableStateFlow(0)
    val selectedImagePreviewUri = MutableStateFlow<String?>(null)

    init {
        val db = MemoryDatabase.getDatabase(application)
        repository = MemoryRepository(db.memoryDao())
    }

    // All memories flow
    val allMemories: StateFlow<List<MemoryEntry>> = repository.allMemories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Month memories flow
    @OptIn(ExperimentalCoroutinesApi::class)
    val monthMemoriesMap: Flow<Map<String, MemoryEntry>> = currentMonth.flatMapLatest { month ->
        repository.getMemoriesForMonth(month.year, month.monthValue).map { list ->
            list.associateBy { it.dateString }
        }
    }

    // Filtered memories for timeline/search
    val filteredMemories: StateFlow<List<MemoryEntry>> = combine(
        allMemories, searchQuery, selectedMoodFilter
    ) { list, query, mood ->
        list.filter { entry ->
            val matchesQuery = query.isBlank() ||
                    entry.title.contains(query, ignoreCase = true) ||
                    entry.content.contains(query, ignoreCase = true) ||
                    entry.tags.contains(query, ignoreCase = true) ||
                    entry.location.contains(query, ignoreCase = true)
            val matchesMood = mood == null || entry.mood.equals(mood.label, ignoreCase = true)
            matchesQuery && matchesMood
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Combined UI state
    val uiState: StateFlow<CalendarUiState> = combine(
        selectedDate,
        currentMonth,
        monthMemoriesMap,
        allMemories,
        filteredMemories,
        searchQuery,
        selectedMoodFilter,
        isEditorOpen,
        activeScreen,
        selectedImagePreviewUri
    ) { params ->
        val selDate = params[0] as LocalDate
        val currMonth = params[1] as YearMonth
        @Suppress("UNCHECKED_CAST")
        val monthMap = params[2] as Map<String, MemoryEntry>
        @Suppress("UNCHECKED_CAST")
        val allList = params[3] as List<MemoryEntry>
        @Suppress("UNCHECKED_CAST")
        val filtList = params[4] as List<MemoryEntry>
        val query = params[5] as String
        val mood = params[6] as Mood?
        val edOpen = params[7] as Boolean
        val screen = params[8] as Int
        val previewUri = params[9] as String?

        val dateKey = selDate.format(dateFormatter)
        val selMemory = monthMap[dateKey] ?: allList.find { it.dateString == dateKey }

        CalendarUiState(
            selectedDate = selDate,
            currentMonth = currMonth,
            memoriesMap = monthMap,
            selectedDateMemory = selMemory,
            allMemories = allList,
            filteredMemories = filtList,
            searchQuery = query,
            selectedMoodFilter = mood,
            isEditorOpen = edOpen,
            activeScreen = screen,
            selectedImagePreviewUri = previewUri
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CalendarUiState())

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
        // Ensure month matches if jumping to a date in another month
        val dateMonth = YearMonth.from(date)
        if (dateMonth != currentMonth.value) {
            currentMonth.value = dateMonth
        }
    }

    fun previousMonth() {
        currentMonth.value = currentMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        currentMonth.value = currentMonth.value.plusMonths(1)
    }

    fun goToToday() {
        val today = LocalDate.now()
        selectDate(today)
    }

    fun openEditorForDate(date: LocalDate) {
        selectDate(date)
        isEditorOpen.value = true
    }

    fun openEditorForCurrentSelectedDate() {
        isEditorOpen.value = true
    }

    fun closeEditor() {
        isEditorOpen.value = false
    }

    fun saveMemory(
        id: Long = 0,
        date: LocalDate,
        title: String,
        content: String,
        mood: Mood,
        imageUris: List<String>,
        tags: List<String>,
        location: String,
        isFavorite: Boolean
    ) {
        viewModelScope.launch {
            val dateStr = date.format(dateFormatter)
            val dayOfWeek = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())

            val entry = MemoryEntry(
                id = id,
                dateString = dateStr,
                year = date.year,
                month = date.monthValue,
                dayOfMonth = date.dayOfMonth,
                dayOfWeek = dayOfWeek,
                title = title.ifBlank { "Memory for ${date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())} ${date.dayOfMonth}" },
                content = content,
                mood = mood.label,
                moodEmoji = mood.emoji,
                moodColorHex = mood.colorHex,
                imageUris = imageUris.joinToString(","),
                tags = tags.joinToString(","),
                location = location,
                isFavorite = isFavorite
            )
            repository.saveMemory(entry)
            isEditorOpen.value = false
        }
    }

    fun deleteMemory(memory: MemoryEntry) {
        viewModelScope.launch {
            repository.deleteMemory(memory)
        }
    }

    fun toggleFavorite(memory: MemoryEntry) {
        viewModelScope.launch {
            repository.updateMemory(memory.copy(isFavorite = !memory.isFavorite))
        }
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setMoodFilter(mood: Mood?) {
        if (selectedMoodFilter.value == mood) {
            selectedMoodFilter.value = null
        } else {
            selectedMoodFilter.value = mood
        }
    }

    fun setActiveScreen(index: Int) {
        activeScreen.value = index
    }

    fun openImagePreview(uri: String) {
        selectedImagePreviewUri.value = uri
    }

    fun closeImagePreview() {
        selectedImagePreviewUri.value = null
    }
}
