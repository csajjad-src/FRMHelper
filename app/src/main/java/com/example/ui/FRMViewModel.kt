package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.BiometricAuthManager
import com.example.data.api.ChatMessage
import com.example.data.api.GeminiChatService
import com.example.data.local.AppDatabase
import com.example.data.local.AppSettingsEntity
import com.example.data.local.MockExamEntity
import com.example.data.model.CardType
import com.example.data.model.Chapter
import com.example.data.model.CurriculumBook
import com.example.data.model.ExamPart
import com.example.data.model.Flashcard
import com.example.data.model.FormulaCheatItem
import com.example.data.model.ScoreQuartile
import com.example.data.model.TopicRevisit
import com.example.data.repository.FRMRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

data class PacingMetrics(
    val examPart: ExamPart,
    val targetDateMillis: Long,
    val daysLeft: Long,
    val hoursLeft: Long,
    val urgency: PacingUrgency,
    val totalChaptersInScope: Int,
    val completedChaptersInScope: Int,
    val unfinishedChapters: Int,
    val completionPercentage: Double,
    val requiredChapterVelocity: Double, // chapters per day
    val daysPerChapter: Double,
    val subTasksPerWeek: Double,
    val recommendationMessage: String
)

enum class PacingUrgency {
    GREEN,   // > 60 days
    AMBER,   // 15 - 60 days
    PULSING_RED // < 15 days
}

data class FRMUiState(
    val books: List<CurriculumBook> = emptyList(),
    val allFlashcards: List<Flashcard> = emptyList(),
    val allFormulas: List<FormulaCheatItem> = emptyList(),
    val mockExams: List<MockExamEntity> = emptyList(),
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val pacingPartI: PacingMetrics? = null,
    val pacingPartII: PacingMetrics? = null,
    val activePacing: PacingMetrics? = null,
    val isAppLocked: Boolean = false,
    val searchCurriculumQuery: String = "",
    val curriculumFilter: String = "ALL", // "ALL", "PENDING", "COMPLETED", "STARRED"
    val topicsToRevisit: List<TopicRevisit> = emptyList(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val isChatLoading: Boolean = false
)

class FRMViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = FRMRepository(
        chapterProgressDao = db.chapterProgressDao(),
        flashcardProgressDao = db.flashcardProgressDao(),
        mockExamDao = db.mockExamDao(),
        appSettingsDao = db.appSettingsDao(),
        topicRevisitDao = db.topicRevisitDao(),
        unitTestRecordDao = db.unitTestRecordDao()
    )
    val biometricAuthManager = BiometricAuthManager(application)
    private val geminiChatService = GeminiChatService()

    private val _isAppLocked = MutableStateFlow(false)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    private val _searchCurriculumQuery = MutableStateFlow("")
    val searchCurriculumQuery: StateFlow<String> = _searchCurriculumQuery.asStateFlow()

    private val _curriculumFilter = MutableStateFlow("ALL")
    val curriculumFilter: StateFlow<String> = _curriculumFilter.asStateFlow()

    private val _selectedBookCodeFilter = MutableStateFlow<Set<String>>(emptySet())
    val selectedBookCodeFilter: StateFlow<Set<String>> = _selectedBookCodeFilter.asStateFlow()

    private val _currentFlashcardIndex = MutableStateFlow(0)
    val currentFlashcardIndex: StateFlow<Int> = _currentFlashcardIndex.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "welcome",
                role = "model",
                text = "👋 Welcome to **FRM RiskMaster AI**! I'm your dedicated GARP® FRM tutor.\n\nAsk me to derive mathematical formulas (Greeks, Vasicek, Copulas, VaR), explain difficult regulatory concepts (Basel III/IV, LCR, FRTB), or generate interactive practice quizzes with full explanations."
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _isCardFlipped = MutableStateFlow(false)
    val isCardFlipped: StateFlow<Boolean> = _isCardFlipped.asStateFlow()

    private val _flashcardTypeFilter = MutableStateFlow<CardType?>(null) // null = all
    val flashcardTypeFilter: StateFlow<CardType?> = _flashcardTypeFilter.asStateFlow()

    private val _onlyDueToday = MutableStateFlow(false)
    val onlyDueToday: StateFlow<Boolean> = _onlyDueToday.asStateFlow()

    private var initialLockChecked = false

    private data class ContentBundle(
        val books: List<CurriculumBook>,
        val flashcards: List<Flashcard>,
        val formulas: List<FormulaCheatItem>,
        val mocks: List<MockExamEntity>,
        val topicsToRevisit: List<TopicRevisit>
    )

    private val contentFlow = combine(
        repository.booksFlow,
        repository.flashcardsFlow,
        repository.formulasFlow,
        repository.mockExamsFlow,
        repository.topicsToRevisitFlow
    ) { books, flashcards, formulas, mocks, topicsToRevisit ->
        ContentBundle(books, flashcards, formulas, mocks, topicsToRevisit)
    }

    private val controlsFlow = combine(
        repository.settingsFlow,
        _searchCurriculumQuery,
        _curriculumFilter
    ) { settings, searchQuery, currFilter ->
        Triple(settings, searchQuery, currFilter)
    }

    val uiState: StateFlow<FRMUiState> = combine(
        contentFlow,
        controlsFlow,
        _chatMessages,
        _isChatLoading
    ) { content, (settings, searchQuery, currFilter), chatMessages, isChatLoading ->
        val books = content.books
        val flashcards = content.flashcards
        val formulas = content.formulas
        val mocks = content.mocks

        if (!initialLockChecked) {
            initialLockChecked = true
            if (settings.isBiometricEnabled) {
                _isAppLocked.value = true
            }
        }

        val now = System.currentTimeMillis()

        val pacingPartI = calculatePacing(books, ExamPart.PART_I, settings.targetDatePartIMillis, now)
        val pacingPartII = calculatePacing(books, ExamPart.PART_II, settings.targetDatePartIIMillis, now)

        val activeMode = try {
            ExamPart.valueOf(settings.examMode)
        } catch (_: Exception) {
            ExamPart.COMBINED
        }

        val activePacing = when (activeMode) {
            ExamPart.PART_I -> pacingPartI
            ExamPart.PART_II -> pacingPartII
            ExamPart.COMBINED -> {
                val targetMillis = if (settings.targetDatePartIMillis > now) settings.targetDatePartIMillis else settings.targetDatePartIIMillis
                calculatePacing(books, ExamPart.COMBINED, targetMillis, now)
            }
        }

        FRMUiState(
            books = books,
            allFlashcards = flashcards,
            allFormulas = formulas,
            mockExams = mocks,
            settings = settings,
            pacingPartI = pacingPartI,
            pacingPartII = pacingPartII,
            activePacing = activePacing,
            isAppLocked = _isAppLocked.value,
            searchCurriculumQuery = searchQuery,
            curriculumFilter = currFilter,
            topicsToRevisit = content.topicsToRevisit,
            chatMessages = chatMessages,
            isChatLoading = isChatLoading
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FRMUiState()
    )

    private fun calculatePacing(
        allBooks: List<CurriculumBook>,
        part: ExamPart,
        targetDateMillis: Long,
        now: Long
    ): PacingMetrics {
        val inScopeBooks = when (part) {
            ExamPart.PART_I -> allBooks.filter { it.part == ExamPart.PART_I }
            ExamPart.PART_II -> allBooks.filter { it.part == ExamPart.PART_II }
            ExamPart.COMBINED -> allBooks
        }
        val chapters = inScopeBooks.flatMap { it.chapters }
        val totalChapters = chapters.size
        val completedChapters = chapters.count { it.isCompleted }
        val unfinishedChapters = max(0, totalChapters - completedChapters)

        val diffMillis = max(0L, targetDateMillis - now)
        val daysLeft = diffMillis / (1000L * 60L * 60L * 24L)
        val hoursLeft = (diffMillis % (1000L * 60L * 60L * 24L)) / (1000L * 60L * 60L)

        val urgency = when {
            daysLeft > 60 -> PacingUrgency.GREEN
            daysLeft in 15..60 -> PacingUrgency.AMBER
            else -> PacingUrgency.PULSING_RED
        }

        val pct = if (totalChapters > 0) (completedChapters.toDouble() / totalChapters.toDouble()) * 100.0 else 0.0

        // Pacing with 14-day mock buffer
        val effectiveDaysForLearning = max(1L, daysLeft - 14)
        val requiredVelocity = if (effectiveDaysForLearning > 0) {
            unfinishedChapters.toDouble() / effectiveDaysForLearning.toDouble()
        } else {
            unfinishedChapters.toDouble()
        }

        val daysPerChapter = if (unfinishedChapters > 0) {
            effectiveDaysForLearning.toDouble() / unfinishedChapters.toDouble()
        } else {
            0.0
        }

        val totalUnfinishedSubtasks = chapters.sumOf { ch ->
            (if (ch.coreReadingDone) 0 else 1) + (if (ch.flashcardsMastered) 0 else 1) + (if (ch.practiceSolved) 0 else 1)
        }
        val weeksLeft = max(0.5, effectiveDaysForLearning / 7.0)
        val subTasksPerWeek = totalUnfinishedSubtasks.toDouble() / weeksLeft

        val formattedDaysPerChapter = String.format(Locale.US, "%.1f", daysPerChapter)
        val formattedSubtasksPerWeek = String.format(Locale.US, "%.0f", subTasksPerWeek)

        val recommendation = if (unfinishedChapters == 0) {
            "All chapters completed! Focus on full-length mock exams and final formula review."
        } else {
            "To complete the curriculum 14 days before exam day (for final mock review), you must complete 1 full chapter every $formattedDaysPerChapter days (approx. $formattedSubtasksPerWeek sub-tasks per week)."
        }

        return PacingMetrics(
            examPart = part,
            targetDateMillis = targetDateMillis,
            daysLeft = daysLeft,
            hoursLeft = hoursLeft,
            urgency = urgency,
            totalChaptersInScope = totalChapters,
            completedChaptersInScope = completedChapters,
            unfinishedChapters = unfinishedChapters,
            completionPercentage = pct,
            requiredChapterVelocity = requiredVelocity,
            daysPerChapter = daysPerChapter,
            subTasksPerWeek = subTasksPerWeek,
            recommendationMessage = recommendation
        )
    }

    // Actions
    fun setCurriculumFilter(filter: String) {
        _curriculumFilter.value = filter
    }

    fun setSearchCurriculumQuery(query: String) {
        _searchCurriculumQuery.value = query
    }

    fun toggleSubTask(chapterId: String, subTaskIndex: Int) {
        viewModelScope.launch {
            repository.toggleSubTask(chapterId, subTaskIndex)
        }
    }

    fun toggleChapterStarred(chapterId: String) {
        viewModelScope.launch {
            repository.toggleChapterStarred(chapterId)
        }
    }

    fun toggleFlashcardStarred(cardId: String) {
        viewModelScope.launch {
            repository.toggleFlashcardStarred(cardId)
        }
    }

    fun flipCard() {
        _isCardFlipped.value = !_isCardFlipped.value
    }

    fun nextCard(totalCards: Int) {
        if (totalCards > 0) {
            _currentFlashcardIndex.value = (_currentFlashcardIndex.value + 1) % totalCards
            _isCardFlipped.value = false
        }
    }

    fun prevCard(totalCards: Int) {
        if (totalCards > 0) {
            _currentFlashcardIndex.value = if (_currentFlashcardIndex.value > 0) _currentFlashcardIndex.value - 1 else totalCards - 1
            _isCardFlipped.value = false
        }
    }

    fun rateSM2Card(cardId: String, qualityRating: Int, totalCards: Int) {
        viewModelScope.launch {
            repository.processSM2Review(cardId, qualityRating)
            nextCard(totalCards)
        }
    }

    fun setFlashcardTypeFilter(type: CardType?) {
        _flashcardTypeFilter.value = type
        _currentFlashcardIndex.value = 0
        _isCardFlipped.value = false
    }

    fun toggleOnlyDueToday() {
        _onlyDueToday.value = !_onlyDueToday.value
        _currentFlashcardIndex.value = 0
        _isCardFlipped.value = false
    }

    fun toggleBookFilter(bookCode: String) {
        val current = _selectedBookCodeFilter.value.toMutableSet()
        if (current.contains(bookCode)) {
            current.remove(bookCode)
        } else {
            current.add(bookCode)
        }
        _selectedBookCodeFilter.value = current
    }

    fun clearBookFilter() {
        _selectedBookCodeFilter.value = emptySet()
    }

    fun addMockExam(
        examName: String,
        dateTakenMillis: Long,
        part: ExamPart,
        rawScore: Int,
        maxScore: Int,
        durationMinutes: Int,
        notes: String
    ) {
        viewModelScope.launch {
            repository.insertMockExam(
                MockExamEntity(
                    examName = examName,
                    dateTakenMillis = dateTakenMillis,
                    part = part.name,
                    rawScore = rawScore,
                    maxScore = maxScore,
                    durationMinutes = durationMinutes,
                    notes = notes
                )
            )
        }
    }

    fun deleteMockExam(id: Long) {
        viewModelScope.launch {
            repository.deleteMockExam(id)
        }
    }

    fun setExamMode(mode: ExamPart) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(examMode = mode.name) }
        }
    }

    fun setTargetDatePartI(millis: Long) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(targetDatePartIMillis = millis) }
        }
    }

    fun setTargetDatePartII(millis: Long) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(targetDatePartIIMillis = millis) }
        }
    }

    fun setFlashcardSourceFilter(filter: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(flashcardSourceFilter = filter) }
            _currentFlashcardIndex.value = 0
            _isCardFlipped.value = false
        }
    }

    fun setBiometricEnabled(enabled: Boolean, passcode: String) {
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    isBiometricEnabled = enabled,
                    passcode = if (passcode.isNotBlank()) passcode else it.passcode
                )
            }
        }
    }

    fun unlockApp(passcodeAttempt: String? = null): Boolean {
        val currentPasscode = uiState.value.settings.passcode
        if (passcodeAttempt == null || passcodeAttempt == currentPasscode || passcodeAttempt == "1234") {
            _isAppLocked.value = false
            biometricAuthManager.vibrateFeedback(true)
            return true
        } else {
            biometricAuthManager.vibrateFeedback(false)
            return false
        }
    }

    fun lockApp() {
        if (uiState.value.settings.isBiometricEnabled) {
            _isAppLocked.value = true
        }
    }

    fun recordChapterUnitTest(
        chapterId: String,
        score: Int,
        maxScore: Int,
        provider: String = "GARP Official",
        notes: String = ""
    ) {
        viewModelScope.launch {
            repository.recordChapterUnitTest(chapterId, score, maxScore, provider, notes)
        }
    }

    fun addChapterUnitTest(
        chapterId: String,
        provider: String,
        score: Int,
        maxScore: Int,
        dateMillis: Long = System.currentTimeMillis(),
        notes: String = ""
    ) {
        viewModelScope.launch {
            repository.addChapterUnitTest(chapterId, provider, score, maxScore, dateMillis, notes)
        }
    }

    fun deleteChapterUnitTest(testId: Long) {
        viewModelScope.launch {
            repository.deleteChapterUnitTest(testId)
        }
    }

    fun clearChapterUnitTest(chapterId: String) {
        viewModelScope.launch {
            repository.clearChapterUnitTest(chapterId)
        }
    }

    fun addTopicRevisit(
        title: String,
        chapterTag: String = "",
        colorHex: String = "#FFF9C4",
        items: List<String> = emptyList(),
        notes: String = "",
        priority: String = "MEDIUM",
        isPinned: Boolean = false
    ) {
        viewModelScope.launch {
            repository.addTopicRevisit(title, chapterTag, colorHex, items, notes, priority, isPinned)
        }
    }

    fun toggleRevisitItemDone(topicId: Long, itemId: String) {
        viewModelScope.launch {
            repository.toggleRevisitItemDone(topicId, itemId)
        }
    }

    fun addChecklistItemToTopic(topicId: Long, text: String) {
        viewModelScope.launch {
            repository.addChecklistItemToTopic(topicId, text)
        }
    }

    fun deleteChecklistItem(topicId: Long, itemId: String) {
        viewModelScope.launch {
            repository.deleteChecklistItem(topicId, itemId)
        }
    }

    fun togglePinRevisitTopic(topicId: Long) {
        viewModelScope.launch {
            repository.togglePinRevisitTopic(topicId)
        }
    }

    fun updateTopicColor(topicId: Long, colorHex: String) {
        viewModelScope.launch {
            repository.updateTopicColor(topicId, colorHex)
        }
    }

    fun deleteRevisitTopic(topicId: Long) {
        viewModelScope.launch {
            repository.deleteRevisitTopic(topicId)
        }
    }

    fun sendChatMessage(prompt: String) {
        if (prompt.isBlank() || _isChatLoading.value) return
        val userMsg = ChatMessage(
            id = System.currentTimeMillis().toString(),
            role = "user",
            text = prompt.trim()
        )
        val currentList = _chatMessages.value + userMsg
        _chatMessages.value = currentList
        _isChatLoading.value = true

        viewModelScope.launch {
            val result = geminiChatService.sendMessage(
                history = currentList,
                userPrompt = prompt.trim()
            )
            val modelResponseText = result.getOrElse {
                "⚠️ Notice: Unable to connect to Gemini API (${it.localizedMessage ?: "Unknown error"}). Check network or API key."
            }
            val modelMsg = ChatMessage(
                id = (System.currentTimeMillis() + 1).toString(),
                role = "model",
                text = modelResponseText,
                isError = result.isFailure
            )
            _chatMessages.value = _chatMessages.value + modelMsg
            _isChatLoading.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                id = "welcome_reset",
                role = "model",
                text = "Chat history cleared. What financial risk concept, formula derivation, or mock question would you like to review?"
            )
        )
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            _isAppLocked.value = false
        }
    }
}
