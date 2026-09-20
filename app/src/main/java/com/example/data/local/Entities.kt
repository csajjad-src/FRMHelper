package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ScoreQuartile

@Entity(tableName = "chapter_unit_tests")
data class UnitTestRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val chapterId: String,
    val provider: String = "GARP Official",
    val dateMillis: Long = System.currentTimeMillis(),
    val score: Int,
    val maxScore: Int,
    val notes: String = ""
)

val UnitTestRecordEntity.percentageScore: Double
    get() = if (maxScore > 0) (score.toDouble() / maxScore.toDouble()) * 100.0 else 0.0

val UnitTestRecordEntity.quartile: ScoreQuartile
    get() = ScoreQuartile.fromPercentage(percentageScore)

@Entity(tableName = "chapter_progress")
data class ChapterProgressEntity(
    @PrimaryKey val chapterId: String,
    val readingCompleted: Boolean = false,
    val flashcardsMastered: Boolean = false,
    val practiceSolved: Boolean = false,
    val isStarred: Boolean = false,
    val unitTestScore: Int? = null,
    val unitTestMaxScore: Int? = null,
    val unitTestDateMillis: Long? = null
)

@Entity(tableName = "topics_to_revisit")
data class TopicRevisitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val chapterTag: String = "",
    val colorHex: String = "#FFF9C4",
    val isPinned: Boolean = false,
    val checklistJson: String = "[]",
    val notes: String = "",
    val priority: String = "MEDIUM",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcard_progress")
data class FlashcardProgressEntity(
    @PrimaryKey val cardId: String,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val easeFactor: Float = 2.5f,
    val nextDueDateMillis: Long = 0L,
    val lastReviewedMillis: Long = 0L,
    val isStarred: Boolean = false
)

@Entity(tableName = "mock_exams")
data class MockExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val examName: String,
    val dateTakenMillis: Long,
    val part: String, // "PART_I" or "PART_II"
    val rawScore: Int,
    val maxScore: Int,
    val durationMinutes: Int,
    val notes: String = ""
)

val MockExamEntity.percentageScore: Double
    get() = if (maxScore > 0) (rawScore.toDouble() / maxScore.toDouble()) * 100.0 else 0.0

val MockExamEntity.quartile: ScoreQuartile
    get() = ScoreQuartile.fromPercentage(percentageScore)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val examMode: String = "COMBINED",
    val targetDatePartIMillis: Long = 0L,
    val targetDatePartIIMillis: Long = 0L,
    val flashcardSourceFilter: String = "COMPLETED_ONLY",
    val isBiometricEnabled: Boolean = false,
    val passcode: String = "1234",
    val checkedChecklistIds: String = ""
)

