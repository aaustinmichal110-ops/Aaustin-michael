package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.MemoryEntry
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ImageViewerModal
import com.example.ui.screens.MemoryDetailEditorDialog
import com.example.ui.screens.MoodInsightsScreen
import com.example.ui.screens.TimelineScreen
import com.example.ui.theme.MemoryCalendarTheme
import com.example.ui.viewmodel.MemoryViewModel
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    private val viewModel: MemoryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MemoryCalendarTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        MemoryCalendarTopBar()
                    },
                    bottomBar = {
                        MemoryCalendarBottomNav(
                            activeScreen = state.activeScreen,
                            onTabSelected = { viewModel.setActiveScreen(it) }
                        )
                    },
                    floatingActionButton = {
                        if (state.activeScreen == 0) {
                            FloatingActionButton(
                                onClick = { viewModel.openEditorForCurrentSelectedDate() },
                                shape = RoundedCornerShape(20.dp),
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .padding(bottom = 12.dp)
                                    .testTag("add_memory_fab")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Memory Entry"
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        when (state.activeScreen) {
                            0 -> CalendarScreen(
                                state = state,
                                onSelectDate = { viewModel.selectDate(it) },
                                onPreviousMonth = { viewModel.previousMonth() },
                                onNextMonth = { viewModel.nextMonth() },
                                onGoToToday = { viewModel.goToToday() },
                                onOpenEditor = { viewModel.openEditorForDate(it) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onImageClick = { viewModel.openImagePreview(it) }
                            )

                            1 -> TimelineScreen(
                                state = state,
                                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                                onMoodFilterChange = { viewModel.setMoodFilter(it) },
                                onSelectMemoryForEdit = { memory ->
                                    val dateParts = memory.dateString.split("-")
                                    if (dateParts.size == 3) {
                                        val date = LocalDate.of(dateParts[0].toInt(), dateParts[1].toInt(), dateParts[2].toInt())
                                        viewModel.openEditorForDate(date)
                                    }
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onImageClick = { viewModel.openImagePreview(it) }
                            )

                            2 -> MoodInsightsScreen(
                                state = state,
                                onSelectMemoryForEdit = { memory ->
                                    val dateParts = memory.dateString.split("-")
                                    if (dateParts.size == 3) {
                                        val date = LocalDate.of(dateParts[0].toInt(), dateParts[1].toInt(), dateParts[2].toInt())
                                        viewModel.openEditorForDate(date)
                                    }
                                }
                            )
                        }

                        // Memory Detail / Add Editor Dialog
                        if (state.isEditorOpen) {
                            MemoryDetailEditorDialog(
                                selectedDate = state.selectedDate,
                                existingMemory = state.selectedDateMemory,
                                onDismiss = { viewModel.closeEditor() },
                                onSave = { id, date, title, content, mood, imageUris, tags, location, isFavorite ->
                                    viewModel.saveMemory(
                                        id = id,
                                        date = date,
                                        title = title,
                                        content = content,
                                        mood = mood,
                                        imageUris = imageUris,
                                        tags = tags,
                                        location = location,
                                        isFavorite = isFavorite
                                    )
                                },
                                onDelete = { memory -> viewModel.deleteMemory(memory) }
                            )
                        }

                        // Fullscreen Image Viewer Modal
                        state.selectedImagePreviewUri?.let { uri ->
                            ImageViewerModal(
                                imageUri = uri,
                                onDismiss = { viewModel.closeImagePreview() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryCalendarTopBar() {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_memory_calendar_1786189594712),
                    contentDescription = "App Logo",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Daily Life Calendar",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
fun MemoryCalendarBottomNav(
    activeScreen: Int,
    onTabSelected: (Int) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("bottom_navigation")
    ) {
        NavigationBarItem(
            selected = activeScreen == 0,
            onClick = { onTabSelected(0) },
            icon = {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Calendar View"
                )
            },
            label = { Text("Calendar") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.testTag("nav_calendar_tab")
        )

        NavigationBarItem(
            selected = activeScreen == 1,
            onClick = { onTabSelected(1) },
            icon = {
                Icon(
                    imageVector = Icons.Default.ListAlt,
                    contentDescription = "Timeline Feed"
                )
            },
            label = { Text("Timeline") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.testTag("nav_timeline_tab")
        )

        NavigationBarItem(
            selected = activeScreen == 2,
            onClick = { onTabSelected(2) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Analytics,
                    contentDescription = "Mood Insights"
                )
            },
            label = { Text("Insights") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.testTag("nav_insights_tab")
        )
    }
}
