package com.example.data.repository

import com.example.data.CurriculumData
import com.example.data.FlashcardData
import com.example.data.FormulaData
import com.example.data.local.AppSettingsDao
import com.example.data.local.AppSettingsEntity
import com.example.data.local.ChapterProgressDao
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.FlashcardProgressDao
import com.example.data.local.FlashcardProgressEntity
import com.example.data.local.MockExamDao
import com.example.data.local.MockExamEntity
import com.example.data.local.TopicRevisitDao
import com.example.data.local.TopicRevisitEntity
import com.example.data.model.Chapter
import com.example.data.model.CurriculumBook
import com.example.data.model.ExamPart
import com.example.data.model.Flashcard
import com.example.data.model.FormulaCheatItem
import com.example.data.model.RevisitChecklistItem
import com.example.data.model.TopicRevisit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import kotlin.math.max
import kotlin.math.roundToInt

class FRMRepository(
    private val chapterProgressDao: ChapterProgressDao,
    private val flashcardProgressDao: FlashcardProgressDao,
    private val mockExamDao: MockExamDao,
    private val appSettingsDao: AppSettingsDao,
    private val topicRevisitDao: TopicRevisitDao,
    private val unitTestRecordDao: UnitTestRecordDao
) {
    val settingsFlow: Flow<AppSettingsEntity> = appSettingsDao.getSettings().combine(
        chapterProgressDao.getAllProgress()
    ) { settings, _ ->
        settings ?: AppSettingsEntity(
            id = 1,
            examMode = ExamPart.COMBINED.name,
            targetDatePartIMillis = defaultExamDate(monthsAhead = 3),
            targetDatePartIIMillis = defaultExamDate(monthsAhead = 4),
            flashcardSourceFilter = "COMPLETED_ONLY",
            isBiometricEnabled = false,
            passcode = "1234",
            checkedChecklistIds = ""
        )
    }

    val booksFlow: Flow<List<CurriculumBook>> = combine(
        chapterProgressDao.getAllProgress(),
        unitTestRecordDao.getAllUnitTestRecords(),
        settingsFlow
    ) { progressList, testRecordList, _ ->
        val progressMap = progressList.associateBy { it.chapterId }
        val testsGroupedByChapter = testRecordList.groupBy { it.chapterId }

        CurriculumData.books.map { book ->
            val enrichedChapters = book.chapters.map { ch ->
                val pr = progressMap[ch.id]
                val testsForChapter = testsGroupedByChapter[ch.id]?.map { t ->
                    com.example.data.model.UnitTestRecord(
                        id = t.id,
                        chapterId = t.chapterId,
                        provider = t.provider,
                        dateMillis = t.dateMillis,
                        score = t.score,
                        maxScore = t.maxScore,
                        notes = t.notes
                    )
                } ?: emptyList()

                ch.copy(
                    coreReadingDone = pr?.readingCompleted ?: false,
                    flashcardsMastered = pr?.flashcardsMastered ?: false,
                    practiceSolved = pr?.practiceSolved ?: false,
                    isStarred = pr?.isStarred ?: false,
                    unitTestScore = pr?.unitTestScore,
                    unitTestMaxScore = pr?.unitTestMaxScore,
                    unitTestDateMillis = pr?.unitTestDateMillis,
                    testRecords = testsForChapter
                )
            }
            book.copy(chapters = enrichedChapters)
        }
    }

    val flashcardsFlow: Flow<List<Flashcard>> = flashcardProgressDao.getAllProgress().combine(booksFlow) { progressList, _ ->
        val progressMap = progressList.associateBy { it.cardId }
        FlashcardData.defaultFlashcards.map { card ->
            val pr = progressMap[card.id]
            card.copy(
                intervalDays = pr?.intervalDays ?: 0,
                repetitions = pr?.repetitions ?: 0,
                easeFactor = pr?.easeFactor ?: 2.5f,
                nextDueDateMillis = pr?.nextDueDateMillis ?: 0L,
                isStarred = pr?.isStarred ?: false
            )
        }
    }

    val formulasFlow: Flow<List<FormulaCheatItem>> = chapterProgressDao.getAllProgress().combine(booksFlow) { progressList, _ ->
        val progressMap = progressList.associateBy { it.chapterId }
        FormulaData.cheatSheetFormulas.map { formula ->
            val pr = progressMap[formula.chapterId]
            formula.copy(
                isStarred = pr?.isStarred ?: false
            )
        }
    }

    val mockExamsFlow: Flow<List<MockExamEntity>> = mockExamDao.getAllMocks()

    suspend fun toggleSubTask(chapterId: String, subTaskIndex: Int) {
        val current = chapterProgressDao.getAllProgress().firstOrNull()?.find { it.chapterId == chapterId }
            ?: ChapterProgressEntity(chapterId = chapterId)

        val updated = when (subTaskIndex) {
            1 -> current.copy(readingCompleted = !current.readingCompleted)
            2 -> current.copy(flashcardsMastered = !current.flashcardsMastered)
            3 -> current.copy(practiceSolved = !current.practiceSolved)
            else -> current
        }
        chapterProgressDao.insertOrUpdate(updated)
    }

    suspend fun toggleChapterStarred(chapterId: String) {
        val current = chapterProgressDao.getAllProgress().firstOrNull()?.find { it.chapterId == chapterId }
            ?: ChapterProgressEntity(chapterId = chapterId)
        val updated = current.copy(isStarred = !current.isStarred)
        chapterProgressDao.insertOrUpdate(updated)
    }

    suspend fun toggleFlashcardStarred(cardId: String) {
        val current = flashcardProgressDao.getAllProgress().firstOrNull()?.find { it.cardId == cardId }
            ?: FlashcardProgressEntity(cardId = cardId)
        val updated = current.copy(isStarred = !current.isStarred)
        flashcardProgressDao.insertOrUpdate(updated)
    }

    /**
     * SuperMemo SM-2 Spaced Repetition Algorithm
     * qualityRating: 1 = Again (<10m), 3 = Hard (1d), 4 = Good (3d), 5 = Easy (7d)
     */
    suspend fun processSM2Review(cardId: String, qualityRating: Int) {
        val current = flashcardProgressDao.getAllProgress().firstOrNull()?.find { it.cardId == cardId }
            ?: FlashcardProgressEntity(cardId = cardId)

        var repetitions = current.repetitions
        var interval = current.intervalDays
        var easeFactor = current.easeFactor

        // Update Ease Factor: EF' = EF + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
        easeFactor = easeFactor + (0.1f - (5 - qualityRating) * (0.08f + (5 - qualityRating) * 0.02f))
        if (easeFactor < 1.3f) easeFactor = 1.3f

        if (qualityRating < 3) {
            // Again: reset repetitions to 0, review again immediately / tomorrow
            repetitions = 0
            interval = 1
        } else {
            repetitions += 1
            interval = when (repetitions) {
                1 -> if (qualityRating == 3) 1 else 2
                2 -> if (qualityRating == 5) 7 else 4
                else -> max(1, (interval * easeFactor).roundToInt())
            }
        }

        val now = System.currentTimeMillis()
        val nextDue = now + (interval.toLong() * 24L * 60L * 60L * 1000L)

        val updated = current.copy(
            intervalDays = interval,
            repetitions = repetitions,
            easeFactor = easeFactor,
            nextDueDateMillis = nextDue,
            lastReviewedMillis = now
        )
        flashcardProgressDao.insertOrUpdate(updated)
    }

    suspend fun insertMockExam(exam: MockExamEntity) {
        mockExamDao.insert(exam)
    }

    suspend fun deleteMockExam(id: Long) {
        mockExamDao.deleteById(id)
    }

    suspend fun updateSettings(updateAction: (AppSettingsEntity) -> AppSettingsEntity) {
        val current = settingsFlow.firstOrNull() ?: AppSettingsEntity(
            id = 1,
            examMode = ExamPart.COMBINED.name,
            targetDatePartIMillis = defaultExamDate(3),
            targetDatePartIIMillis = defaultExamDate(4)
        )
        val updated = updateAction(current)
        appSettingsDao.insertOrUpdate(updated)
    }

    suspend fun recordChapterUnitTest(
        chapterId: String,
        score: Int,
        maxScore: Int,
        provider: String = "GARP Official",
        notes: String = ""
    ) {
        addChapterUnitTest(chapterId, provider, score, maxScore, System.currentTimeMillis(), notes)
    }

    suspend fun addChapterUnitTest(
        chapterId: String,
        provider: String,
        score: Int,
        maxScore: Int,
        dateMillis: Long = System.currentTimeMillis(),
        notes: String = ""
    ) {
        val testEntity = com.example.data.local.UnitTestRecordEntity(
            chapterId = chapterId,
            provider = provider,
            dateMillis = dateMillis,
            score = score,
            maxScore = maxScore,
            notes = notes
        )
        unitTestRecordDao.insert(testEntity)

        val current = chapterProgressDao.getAllProgress().firstOrNull()?.find { it.chapterId == chapterId }
            ?: ChapterProgressEntity(chapterId = chapterId)
        val updated = current.copy(
            unitTestScore = score,
            unitTestMaxScore = maxScore,
            unitTestDateMillis = dateMillis
        )
        chapterProgressDao.insertOrUpdate(updated)
    }

    suspend fun deleteChapterUnitTest(testId: Long) {
        unitTestRecordDao.deleteById(testId)
    }

    suspend fun clearChapterUnitTest(chapterId: String) {
        unitTestRecordDao.deleteByChapterId(chapterId)
        val current = chapterProgressDao.getAllProgress().firstOrNull()?.find { it.chapterId == chapterId }
            ?: return
        val updated = current.copy(
            unitTestScore = null,
            unitTestMaxScore = null,
            unitTestDateMillis = null
        )
        chapterProgressDao.insertOrUpdate(updated)
    }

    val topicsToRevisitFlow: Flow<List<TopicRevisit>> = topicRevisitDao.getAllRevisitTopics().map { list ->
        if (list.isEmpty()) {
            seedDefaultRevisitTopics()
            emptyList()
        } else {
            list.map { entity ->
                TopicRevisit(
                    id = entity.id,
                    title = entity.title,
                    chapterTag = entity.chapterTag,
                    colorHex = entity.colorHex,
                    isPinned = entity.isPinned,
                    items = parseChecklistJson(entity.checklistJson),
                    notes = entity.notes,
                    priority = entity.priority,
                    createdAtMillis = entity.createdAtMillis
                )
            }
        }
    }

    fun parseChecklistJson(jsonStr: String): List<RevisitChecklistItem> {
        if (jsonStr.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(jsonStr)
            val result = mutableListOf<RevisitChecklistItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                result.add(
                    RevisitChecklistItem(
                        id = obj.optString("id", "${System.currentTimeMillis()}_$i"),
                        text = obj.optString("text", ""),
                        isDone = obj.optBoolean("isDone", false)
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun encodeChecklistJson(items: List<RevisitChecklistItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("text", item.text)
            obj.put("isDone", item.isDone)
            arr.put(obj)
        }
        return arr.toString()
    }

    suspend fun addTopicRevisit(
        title: String,
        chapterTag: String = "",
        colorHex: String = "#FFF9C4",
        items: List<String> = emptyList(),
        notes: String = "",
        priority: String = "MEDIUM",
        isPinned: Boolean = false
    ) {
        val checklistItems = items.mapIndexed { idx, text ->
            RevisitChecklistItem(
                id = "${System.currentTimeMillis()}_$idx",
                text = text,
                isDone = false
            )
        }
        val entity = TopicRevisitEntity(
            title = title,
            chapterTag = chapterTag,
            colorHex = colorHex,
            isPinned = isPinned,
            checklistJson = encodeChecklistJson(checklistItems),
            notes = notes,
            priority = priority,
            createdAtMillis = System.currentTimeMillis()
        )
        topicRevisitDao.insert(entity)
    }

    suspend fun toggleRevisitItemDone(topicId: Long, itemId: String) {
        val entity = topicRevisitDao.getAllRevisitTopics().firstOrNull()?.find { it.id == topicId } ?: return
        val currentItems = parseChecklistJson(entity.checklistJson).toMutableList()
        val index = currentItems.indexOfFirst { it.id == itemId }
        if (index != -1) {
            val old = currentItems[index]
            currentItems[index] = old.copy(isDone = !old.isDone)
            val updated = entity.copy(checklistJson = encodeChecklistJson(currentItems))
            topicRevisitDao.update(updated)
        }
    }

    suspend fun addChecklistItemToTopic(topicId: Long, text: String) {
        if (text.isBlank()) return
        val entity = topicRevisitDao.getAllRevisitTopics().firstOrNull()?.find { it.id == topicId } ?: return
        val currentItems = parseChecklistJson(entity.checklistJson).toMutableList()
        currentItems.add(RevisitChecklistItem(id = "${System.currentTimeMillis()}", text = text, isDone = false))
        val updated = entity.copy(checklistJson = encodeChecklistJson(currentItems))
        topicRevisitDao.update(updated)
    }

    suspend fun deleteChecklistItem(topicId: Long, itemId: String) {
        val entity = topicRevisitDao.getAllRevisitTopics().firstOrNull()?.find { it.id == topicId } ?: return
        val currentItems = parseChecklistJson(entity.checklistJson).filterNot { it.id == itemId }
        val updated = entity.copy(checklistJson = encodeChecklistJson(currentItems))
        topicRevisitDao.update(updated)
    }

    suspend fun togglePinRevisitTopic(topicId: Long) {
        val entity = topicRevisitDao.getAllRevisitTopics().firstOrNull()?.find { it.id == topicId } ?: return
        topicRevisitDao.update(entity.copy(isPinned = !entity.isPinned))
    }

    suspend fun updateTopicColor(topicId: Long, colorHex: String) {
        val entity = topicRevisitDao.getAllRevisitTopics().firstOrNull()?.find { it.id == topicId } ?: return
        topicRevisitDao.update(entity.copy(colorHex = colorHex))
    }

    suspend fun deleteRevisitTopic(topicId: Long) {
        topicRevisitDao.deleteById(topicId)
    }

    private suspend fun seedDefaultRevisitTopics() {
        val default1 = TopicRevisitEntity(
            title = "Extreme Value Theory & Hill Estimator",
            chapterTag = "VRM - Non-parametric VaR",
            colorHex = "#FEF3C7",
            isPinned = true,
            checklistJson = encodeChecklistJson(
                listOf(
                    RevisitChecklistItem("1", "Differentiate POT (Generalized Pareto) vs Block Maxima (GEV)", true),
                    RevisitChecklistItem("2", "Derive Hill estimator equation for heavy tail index alpha", false),
                    RevisitChecklistItem("3", "Review choice of threshold u and trade-off in tail bias", false)
                )
            ),
            notes = "Common GARP trap: using Gaussian distribution when kurtosis exceeds 3.",
            priority = "HIGH"
        )
        val default2 = TopicRevisitEntity(
            title = "Copulas & Tail Dependence Calibration",
            chapterTag = "QFA - Copulas",
            colorHex = "#E0F2FE",
            isPinned = true,
            checklistJson = encodeChecklistJson(
                listOf(
                    RevisitChecklistItem("4", "Sklar's theorem: decompose joint CDF into marginals and copula", true),
                    RevisitChecklistItem("5", "Clayton copula: asymmetric lower tail dependence", false),
                    RevisitChecklistItem("6", "Gumbel copula: asymmetric upper tail dependence", false),
                    RevisitChecklistItem("7", "Gaussian copula zero tail dependence flaw in 2008 crisis", false)
                )
            ),
            notes = "High yield for Part I quantitative methods exam!",
            priority = "HIGH"
        )
        val default3 = TopicRevisitEntity(
            title = "Black-Scholes Greek Sensitivities & Gamma Risk",
            chapterTag = "VRM - Option Greeks",
            colorHex = "#DCFCE7",
            isPinned = false,
            checklistJson = encodeChecklistJson(
                listOf(
                    RevisitChecklistItem("8", "Delta neutral portfolio: hedge ratio N(d1)", true),
                    RevisitChecklistItem("9", "Gamma peaks at-the-money as maturity approaches zero", false),
                    RevisitChecklistItem("10", "Vega is identical for European calls and puts", false),
                    RevisitChecklistItem("11", "Negative theta offset against positive gamma", false)
                )
            ),
            notes = "Practice dynamic hedging rebalancing problems from question bank.",
            priority = "MEDIUM"
        )
        val default4 = TopicRevisitEntity(
            title = "Basel III Capital Conservation & Countercyclical Buffers",
            chapterTag = "BCR - Regulatory Capital",
            colorHex = "#F3E8FF",
            isPinned = false,
            checklistJson = encodeChecklistJson(
                listOf(
                    RevisitChecklistItem("12", "Minimum Common Equity Tier 1 (CET1) = 4.5%", true),
                    RevisitChecklistItem("13", "Capital Conservation Buffer = 2.5% CET1", true),
                    RevisitChecklistItem("14", "Countercyclical Capital Buffer (0 - 2.5%) based on credit/GDP gap", false),
                    RevisitChecklistItem("15", "Calculate Minimum Total Capital + Buffers = 10.5%", false)
                )
            ),
            notes = "Know difference between Tier 1 and Tier 2 going-concern vs gone-concern capital.",
            priority = "HIGH"
        )
        topicRevisitDao.insert(default1)
        topicRevisitDao.insert(default2)
        topicRevisitDao.insert(default3)
        topicRevisitDao.insert(default4)
    }

    suspend fun toggleChecklistItem(itemId: String) {
        updateSettings { current ->
            val list = current.checkedChecklistIds.split(",").filter { it.isNotBlank() }.toMutableSet()
            if (list.contains(itemId)) {
                list.remove(itemId)
            } else {
                list.add(itemId)
            }
            current.copy(checkedChecklistIds = list.joinToString(","))
        }
    }

    suspend fun exportStateJson(): String {
        val root = JSONObject()
        val settings = settingsFlow.firstOrNull() ?: AppSettingsEntity()
        val chapters = chapterProgressDao.getAllProgress().firstOrNull() ?: emptyList()
        val flashcards = flashcardProgressDao.getAllProgress().firstOrNull() ?: emptyList()
        val mocks = mockExamDao.getAllMocks().firstOrNull() ?: emptyList()

        val settingsObj = JSONObject().apply {
            put("examMode", settings.examMode)
            put("targetDatePartIMillis", settings.targetDatePartIMillis)
            put("targetDatePartIIMillis", settings.targetDatePartIIMillis)
            put("flashcardSourceFilter", settings.flashcardSourceFilter)
            put("isBiometricEnabled", settings.isBiometricEnabled)
            put("passcode", settings.passcode)
            put("checkedChecklistIds", settings.checkedChecklistIds)
        }
        root.put("settings", settingsObj)

        val chaptersArr = JSONArray()
        chapters.forEach { ch ->
            val obj = JSONObject().apply {
                put("chapterId", ch.chapterId)
                put("readingCompleted", ch.readingCompleted)
                put("flashcardsMastered", ch.flashcardsMastered)
                put("practiceSolved", ch.practiceSolved)
                put("isStarred", ch.isStarred)
            }
            chaptersArr.put(obj)
        }
        root.put("chapters", chaptersArr)

        val flashcardsArr = JSONArray()
        flashcards.forEach { fc ->
            val obj = JSONObject().apply {
                put("cardId", fc.cardId)
                put("intervalDays", fc.intervalDays)
                put("repetitions", fc.repetitions)
                put("easeFactor", fc.easeFactor.toDouble())
                put("nextDueDateMillis", fc.nextDueDateMillis)
                put("isStarred", fc.isStarred)
            }
            flashcardsArr.put(obj)
        }
        root.put("flashcards", flashcardsArr)

        val mocksArr = JSONArray()
        mocks.forEach { m ->
            val obj = JSONObject().apply {
                put("examName", m.examName)
                put("dateTakenMillis", m.dateTakenMillis)
                put("part", m.part)
                put("rawScore", m.rawScore)
                put("maxScore", m.maxScore)
                put("durationMinutes", m.durationMinutes)
                put("notes", m.notes)
            }
            mocksArr.put(obj)
        }
        root.put("mocks", mocksArr)

        return root.toString(2)
    }

    suspend fun importStateJson(jsonString: String): Boolean {
        return try {
            val root = JSONObject(jsonString)
            if (root.has("settings")) {
                val s = root.getJSONObject("settings")
                val entity = AppSettingsEntity(
                    id = 1,
                    examMode = s.optString("examMode", ExamPart.COMBINED.name),
                    targetDatePartIMillis = s.optLong("targetDatePartIMillis", defaultExamDate(3)),
                    targetDatePartIIMillis = s.optLong("targetDatePartIIMillis", defaultExamDate(4)),
                    flashcardSourceFilter = s.optString("flashcardSourceFilter", "COMPLETED_ONLY"),
                    isBiometricEnabled = s.optBoolean("isBiometricEnabled", false),
                    passcode = s.optString("passcode", "1234"),
                    checkedChecklistIds = s.optString("checkedChecklistIds", "")
                )
                appSettingsDao.insertOrUpdate(entity)
            }
            if (root.has("chapters")) {
                val arr = root.getJSONArray("chapters")
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    chapterProgressDao.insertOrUpdate(
                        ChapterProgressEntity(
                            chapterId = obj.getString("chapterId"),
                            readingCompleted = obj.optBoolean("readingCompleted", false),
                            flashcardsMastered = obj.optBoolean("flashcardsMastered", false),
                            practiceSolved = obj.optBoolean("practiceSolved", false),
                            isStarred = obj.optBoolean("isStarred", false)
                        )
                    )
                }
            }
            if (root.has("flashcards")) {
                val arr = root.getJSONArray("flashcards")
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    flashcardProgressDao.insertOrUpdate(
                        FlashcardProgressEntity(
                            cardId = obj.getString("cardId"),
                            intervalDays = obj.optInt("intervalDays", 0),
                            repetitions = obj.optInt("repetitions", 0),
                            easeFactor = obj.optDouble("easeFactor", 2.5).toFloat(),
                            nextDueDateMillis = obj.optLong("nextDueDateMillis", 0L),
                            isStarred = obj.optBoolean("isStarred", false)
                        )
                    )
                }
            }
            if (root.has("mocks")) {
                val arr = root.getJSONArray("mocks")
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    mockExamDao.insert(
                        MockExamEntity(
                            examName = obj.getString("examName"),
                            dateTakenMillis = obj.optLong("dateTakenMillis", System.currentTimeMillis()),
                            part = obj.optString("part", "PART_I"),
                            rawScore = obj.optInt("rawScore", 70),
                            maxScore = obj.optInt("maxScore", 100),
                            durationMinutes = obj.optInt("durationMinutes", 240),
                            notes = obj.optString("notes", "")
                        )
                    )
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun resetAllData() {
        chapterProgressDao.clearAll()
        flashcardProgressDao.clearAll()
        mockExamDao.clearAll()
        unitTestRecordDao.clearAll()
        appSettingsDao.clearAll()
        appSettingsDao.insertOrUpdate(
            AppSettingsEntity(
                id = 1,
                examMode = ExamPart.COMBINED.name,
                targetDatePartIMillis = defaultExamDate(3),
                targetDatePartIIMillis = defaultExamDate(4),
                flashcardSourceFilter = "COMPLETED_ONLY",
                isBiometricEnabled = false,
                passcode = "1234",
                checkedChecklistIds = ""
            )
        )
    }

    companion object {
        fun defaultExamDate(monthsAhead: Int): Long {
            val cal = Calendar.getInstance()
            cal.add(Calendar.MONTH, monthsAhead)
            cal.set(Calendar.HOUR_OF_DAY, 9)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            return cal.timeInMillis
        }
    }
}
