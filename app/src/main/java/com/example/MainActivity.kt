package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ExamPart
import com.example.ui.FRMViewModel
import com.example.ui.components.AnalyticsScreen
import com.example.ui.components.CurriculumTree
import com.example.ui.components.FingerprintAuthOverlay
import com.example.ui.components.FlashcardEngine
import com.example.ui.components.FormulaCheatSheet
import com.example.ui.components.GeminiChatScreen
import com.example.ui.components.InteractiveCalculator
import com.example.ui.components.MockScoreTracker
import com.example.ui.components.PacingBanner
import com.example.ui.components.SettingsAndDataScreen
import com.example.ui.components.StumbleListContent
import com.example.ui.components.TopicsToRevisitScreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.Navy900
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SoftBlueContainer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                FRMApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FRMApp(
    viewModel: FRMViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isAppLocked by viewModel.isAppLocked.collectAsState()
    val currentCardIndex by viewModel.currentFlashcardIndex.collectAsState()
    val isCardFlipped by viewModel.isCardFlipped.collectAsState()
    val cardTypeFilter by viewModel.flashcardTypeFilter.collectAsState()
    val onlyDueToday by viewModel.onlyDueToday.collectAsState()

    var selectedNavIndex by remember { mutableIntStateOf(0) }
    var practiceSubTab by remember { mutableIntStateOf(0) }
    var showStumbleSheet by remember { mutableStateOf(false) }

    val activeExamPart = try {
        ExamPart.valueOf(uiState.settings.examMode)
    } catch (_: Exception) {
        ExamPart.COMBINED
    }

    // Filter flashcards for the engine
    val completedChapterIds = remember(uiState.books) {
        uiState.books.flatMap { it.chapters }.filter { it.isCompleted }.map { it.id }.toSet()
    }

    val completedOnlyFlashcards = uiState.settings.flashcardSourceFilter == "COMPLETED_ONLY"

    val filteredFlashcards = remember(
        uiState.allFlashcards,
        activeExamPart,
        completedOnlyFlashcards,
        completedChapterIds,
        cardTypeFilter,
        onlyDueToday
    ) {
        val now = System.currentTimeMillis()
        uiState.allFlashcards.filter { fc ->
            val partMatch = when (activeExamPart) {
                ExamPart.PART_I -> fc.part == ExamPart.PART_I
                ExamPart.PART_II -> fc.part == ExamPart.PART_II
                ExamPart.COMBINED -> true
            }
            val completedMatch = !completedOnlyFlashcards || completedChapterIds.contains(fc.chapterId)
            val typeMatch = cardTypeFilter == null || fc.type == cardTypeFilter
            val dueMatch = !onlyDueToday || (fc.nextDueDateMillis <= now)

            partMatch && completedMatch && typeMatch && dueMatch
        }
    }

    // Stumble list aggregated items
    val starredChapters = remember(uiState.books) {
        uiState.books.flatMap { it.chapters }.filter { it.isStarred }
    }
    val starredFlashcards = remember(uiState.allFlashcards) {
        uiState.allFlashcards.filter { it.isStarred }
    }
    val starredFormulas = remember(uiState.allFormulas) {
        uiState.allFormulas.filter { it.isStarred }
    }
    val totalStarredCount = starredChapters.size + starredFlashcards.size + starredFormulas.size

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(Navy900, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = IceBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "FRM MasterPrep",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "GARP® Part I & Part II Companion",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    },
                    actions = {
                        // Exam Mode Badge
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SoftBlueContainer,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text(
                                text = when (activeExamPart) {
                                    ExamPart.PART_I -> "Part I"
                                    ExamPart.PART_II -> "Part II"
                                    ExamPart.COMBINED -> "Both"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SapphireBlue
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        // Stumble List Quick Access Button
                        IconButton(onClick = { showStumbleSheet = true }) {
                            BadgedBox(
                                badge = {
                                    if (totalStarredCount > 0) {
                                        Badge(containerColor = GoldAccent) {
                                            Text("$totalStarredCount", color = Navy900, fontSize = 9.sp)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Stumble List",
                                    tint = if (totalStarredCount > 0) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // App Lock action if biometrics enabled
                        if (uiState.settings.isBiometricEnabled) {
                            IconButton(onClick = { viewModel.lockApp() }) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Lock App",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    val navItems = listOf(
                        Triple(0, "Curriculum", Icons.Default.MenuBook),
                        Triple(1, "Revisit", Icons.Default.AssignmentTurnedIn),
                        Triple(2, "Analytics", Icons.Default.Assessment),
                        Triple(3, "AI Tutor", Icons.Default.AutoAwesome),
                        Triple(4, "Practice", Icons.Default.Style),
                        Triple(5, "Settings", Icons.Default.Settings)
                    )

                    navItems.forEach { (index, title, icon) ->
                        val isSelected = selectedNavIndex == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { selectedNavIndex = index },
                            icon = { Icon(icon, contentDescription = title) },
                            label = { Text(title, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricBlue,
                                selectedTextColor = ElectricBlue,
                                indicatorColor = SoftBlueContainer
                            ),
                            modifier = Modifier.testTag("nav_item_$index")
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when (selectedNavIndex) {
                    0 -> {
                        // Curriculum & Pacing Dashboard
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            PacingBanner(
                                activePart = activeExamPart,
                                pacingPartI = uiState.pacingPartI,
                                pacingPartII = uiState.pacingPartII,
                                activePacing = uiState.activePacing,
                                onSelectExamMode = { viewModel.setExamMode(it) }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            CurriculumTree(
                                books = uiState.books,
                                activeExamPart = activeExamPart,
                                currentFilter = uiState.curriculumFilter,
                                searchQuery = uiState.searchCurriculumQuery,
                                onFilterChanged = { viewModel.setCurriculumFilter(it) },
                                onSearchChanged = { viewModel.setSearchCurriculumQuery(it) },
                                onToggleSubTask = { chapterId, subTask ->
                                    viewModel.toggleSubTask(chapterId, subTask)
                                },
                                onToggleChapterStarred = { chapterId ->
                                    viewModel.toggleChapterStarred(chapterId)
                                },
                                onRecordUnitTest = { chapterId, score, maxScore ->
                                    viewModel.recordChapterUnitTest(chapterId, score, maxScore)
                                },
                                onAddUnitTest = { chapterId, provider, score, maxScore, notes ->
                                    viewModel.addChapterUnitTest(chapterId, provider, score, maxScore, System.currentTimeMillis(), notes)
                                },
                                onDeleteUnitTest = { testId ->
                                    viewModel.deleteChapterUnitTest(testId)
                                },
                                onClearUnitTest = { chapterId ->
                                    viewModel.clearChapterUnitTest(chapterId)
                                },
                                onAddToRevisit = { title, tag ->
                                    viewModel.addTopicRevisit(title = title, chapterTag = tag)
                                }
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    1 -> {
                        // Topics to Revisit Checklist (Google Keep style)
                        TopicsToRevisitScreen(
                            topics = uiState.topicsToRevisit,
                            onToggleChecklistItem = { topicId, itemId ->
                                viewModel.toggleRevisitItemDone(topicId, itemId)
                            },
                            onAddChecklistItem = { topicId, text ->
                                viewModel.addChecklistItemToTopic(topicId, text)
                            },
                            onDeleteChecklistItem = { topicId, itemId ->
                                viewModel.deleteChecklistItem(topicId, itemId)
                            },
                            onTogglePin = { topicId ->
                                viewModel.togglePinRevisitTopic(topicId)
                            },
                            onUpdateColor = { topicId, colorHex ->
                                viewModel.updateTopicColor(topicId, colorHex)
                            },
                            onDeleteTopic = { topicId ->
                                viewModel.deleteRevisitTopic(topicId)
                            },
                            onAddTopic = { title, chapterTag, colorHex, items, notes, priority, isPinned ->
                                viewModel.addTopicRevisit(title, chapterTag, colorHex, items, notes, priority, isPinned)
                            }
                        )
                    }

                    2 -> {
                        // Analytics Dashboard (Topics Completed & Unit Test Diagnostics)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            AnalyticsScreen(
                                books = uiState.books,
                                activeExamPart = activeExamPart
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    3 -> {
                        // Gemini AI Study Companion
                        GeminiChatScreen(
                            messages = uiState.chatMessages,
                            isLoading = uiState.isChatLoading,
                            onSendMessage = { prompt -> viewModel.sendChatMessage(prompt) },
                            onClearChat = { viewModel.clearChat() }
                        )
                    }

                    4 -> {
                        // Practice & Diagnostics Suite (Flashcards, Formulas, Workbench, Mocks)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val subTabs = listOf("Flashcards", "Formulas", "Solvers", "Mocks")
                                subTabs.forEachIndexed { index, label ->
                                    FilterChip(
                                        selected = practiceSubTab == index,
                                        onClick = { practiceSubTab = index },
                                        label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SoftBlueContainer,
                                            selectedLabelColor = ElectricBlue
                                        ),
                                        modifier = Modifier.testTag("practice_subtab_$index")
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            when (practiceSubTab) {
                                0 -> {
                                    FlashcardEngine(
                                        cards = filteredFlashcards,
                                        currentIndex = currentCardIndex,
                                        isFlipped = isCardFlipped,
                                        activeExamPart = activeExamPart,
                                        completedOnlyFilter = completedOnlyFlashcards,
                                        cardTypeFilter = cardTypeFilter,
                                        onlyDueToday = onlyDueToday,
                                        onToggleCompletedOnly = { checked ->
                                            viewModel.setFlashcardSourceFilter(if (checked) "COMPLETED_ONLY" else "ALL")
                                        },
                                        onSetCardTypeFilter = { type ->
                                            viewModel.setFlashcardTypeFilter(type)
                                        },
                                        onToggleOnlyDueToday = {
                                            viewModel.toggleOnlyDueToday()
                                        },
                                        onFlipCard = { viewModel.flipCard() },
                                        onNextCard = { viewModel.nextCard(filteredFlashcards.size) },
                                        onPrevCard = { viewModel.prevCard(filteredFlashcards.size) },
                                        onRateSM2 = { cardId, quality ->
                                            viewModel.rateSM2Card(cardId, quality, filteredFlashcards.size)
                                        },
                                        onToggleStarred = { cardId ->
                                            viewModel.toggleFlashcardStarred(cardId)
                                        }
                                    )
                                }
                                1 -> {
                                    FormulaCheatSheet(
                                        formulas = uiState.allFormulas,
                                        books = uiState.books,
                                        activeExamPart = activeExamPart
                                    )
                                }
                                2 -> {
                                    InteractiveCalculator()
                                }
                                3 -> {
                                    MockScoreTracker(
                                        mockExams = uiState.mockExams,
                                        activeExamPart = activeExamPart,
                                        onAddMockExam = { name, date, part, raw, max, dur, notes ->
                                            viewModel.addMockExam(name, date, part, raw, max, dur, notes)
                                        },
                                        onDeleteMockExam = { id ->
                                            viewModel.deleteMockExam(id)
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    5 -> {
                        // Settings & Data Portability
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            SettingsAndDataScreen(
                                settings = uiState.settings,
                                repository = viewModel.repository,
                                onSetBiometric = { enabled, pin ->
                                    viewModel.setBiometricEnabled(enabled, pin)
                                },
                                onSetTargetDatePartI = { viewModel.setTargetDatePartI(it) },
                                onSetTargetDatePartII = { viewModel.setTargetDatePartII(it) },
                                onResetAll = { viewModel.resetAllData() }
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }

        // Stumble List Bottom Sheet
        if (showStumbleSheet) {
            ModalBottomSheet(
                onDismissRequest = { showStumbleSheet = false },
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    StumbleListContent(
                        starredChapters = starredChapters,
                        starredFlashcards = starredFlashcards,
                        starredFormulas = starredFormulas
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        // Fingerprint Authentication Fullscreen Overlay (when locked)
        if (isAppLocked) {
            FingerprintAuthOverlay(
                onAuthenticateSuccess = {
                    viewModel.unlockApp(null)
                },
                onPasscodeAttempt = { code ->
                    viewModel.unlockApp(code)
                }
            )
        }
    }
}
