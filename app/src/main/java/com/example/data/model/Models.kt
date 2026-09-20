package com.example.data.model

enum class ExamPart(val displayName: String, val shortCode: String) {
    PART_I("FRM Part I", "Part I"),
    PART_II("FRM Part II", "Part II"),
    COMBINED("Both (Combined)", "Combined")
}

enum class CardType(val label: String) {
    FORMULA("Formula Card"),
    THEORY("Theory & Framework")
}

data class CurriculumBook(
    val id: String,
    val part: ExamPart,
    val code: String,
    val title: String,
    val weightPercentage: Int,
    val chapters: List<Chapter>
)

data class UnitTestRecord(
    val id: Long = 0L,
    val chapterId: String,
    val provider: String = "GARP Official",
    val dateMillis: Long = System.currentTimeMillis(),
    val score: Int,
    val maxScore: Int,
    val notes: String = ""
) {
    val percentage: Double
        get() = if (maxScore > 0) (score.toDouble() / maxScore.toDouble()) * 100.0 else 0.0

    val quartile: ScoreQuartile
        get() = ScoreQuartile.fromPercentage(percentage)
}

data class Chapter(
    val id: String,
    val bookId: String,
    val bookCode: String,
    val part: ExamPart,
    val readingNumber: Int,
    val title: String,
    val coreReadingDone: Boolean = false,
    val flashcardsMastered: Boolean = false,
    val practiceSolved: Boolean = false,
    val isStarred: Boolean = false,
    val unitTestScore: Int? = null,
    val unitTestMaxScore: Int? = null,
    val unitTestDateMillis: Long? = null,
    val testRecords: List<UnitTestRecord> = emptyList()
) {
    val isCompleted: Boolean
        get() = coreReadingDone && flashcardsMastered && practiceSolved

    val unitTestPercentage: Double?
        get() = when {
            testRecords.isNotEmpty() -> testRecords.map { it.percentage }.average()
            unitTestScore != null && (unitTestMaxScore ?: 0) > 0 -> {
                (unitTestScore.toDouble() / (unitTestMaxScore ?: 1).toDouble()) * 100.0
            }
            else -> null
        }

    val unitTestQuartile: ScoreQuartile?
        get() = unitTestPercentage?.let { ScoreQuartile.fromPercentage(it) }

    val latestTestRecord: UnitTestRecord?
        get() = testRecords.maxByOrNull { it.dateMillis }

    val bestTestRecord: UnitTestRecord?
        get() = testRecords.maxByOrNull { it.percentage }
}

data class RevisitChecklistItem(
    val id: String,
    val text: String,
    val isDone: Boolean = false
)

data class TopicRevisit(
    val id: Long = 0L,
    val title: String,
    val chapterTag: String = "",
    val colorHex: String = "#FFF9C4",
    val isPinned: Boolean = false,
    val items: List<RevisitChecklistItem> = emptyList(),
    val notes: String = "",
    val priority: String = "MEDIUM", // HIGH, MEDIUM, LOW
    val createdAtMillis: Long = System.currentTimeMillis()
)


data class Flashcard(
    val id: String,
    val chapterId: String,
    val bookCode: String,
    val part: ExamPart,
    val type: CardType,
    val title: String,
    val prompt: String,
    val formulaLatex: String? = null,
    val answer: String,
    val variablesLegend: List<Pair<String, String>> = emptyList(),
    val assumptionsAndEdgeCases: String? = null,
    // SM-2 State
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val easeFactor: Float = 2.5f,
    val nextDueDateMillis: Long = 0L,
    val isStarred: Boolean = false
)

data class FormulaCheatItem(
    val id: String,
    val bookCode: String,
    val chapterId: String,
    val part: ExamPart,
    val title: String,
    val formulaDisplay: String,
    val variables: List<Pair<String, String>>,
    val edgeCases: String,
    val isStarred: Boolean = false
)

enum class ScoreQuartile(val label: String, val colorHex: Long) {
    Q1_EXCELLENT("Q1: Strong Pass (≥70%)", 0xFF10B981),
    Q2_GOOD("Q2: Borderline / Good (60-69%)", 0xFFF59E0B),
    Q3_AT_RISK("Q3: At Risk (50-59%)", 0xFFF97316),
    Q4_NEEDS_WORK("Q4: Needs Immediate Review (<50%)", 0xFFEF4444);

    companion object {
        fun fromPercentage(pct: Double): ScoreQuartile {
            return when {
                pct >= 70.0 -> Q1_EXCELLENT
                pct >= 60.0 -> Q2_GOOD
                pct >= 50.0 -> Q3_AT_RISK
                else -> Q4_NEEDS_WORK
            }
        }
    }
}
