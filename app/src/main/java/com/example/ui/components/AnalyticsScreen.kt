package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.CurriculumBook
import com.example.data.model.ExamPart
import com.example.data.model.ScoreQuartile
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.Navy900
import com.example.ui.theme.QuartileQ1Green
import com.example.ui.theme.QuartileQ2Blue
import com.example.ui.theme.QuartileQ3Orange
import com.example.ui.theme.QuartileQ4Red
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SoftBlueContainer
import java.util.Locale

@Composable
fun AnalyticsScreen(
    books: List<CurriculumBook>,
    activeExamPart: ExamPart,
    modifier: Modifier = Modifier
) {
    var selectedScope by remember { mutableStateOf(activeExamPart) }

    val scopedBooks = remember(books, selectedScope) {
        when (selectedScope) {
            ExamPart.PART_I -> books.filter { it.part == ExamPart.PART_I }
            ExamPart.PART_II -> books.filter { it.part == ExamPart.PART_II }
            ExamPart.COMBINED -> books
        }
    }

    val allChapters = remember(scopedBooks) { scopedBooks.flatMap { it.chapters } }
    val totalChapters = allChapters.size

    // Completion metrics based on full 3 sub-tasks completion
    val completedChapters = allChapters.count { it.isCompleted }
    val inProgressChapters = allChapters.count { !it.isCompleted && (it.coreReadingDone || it.flashcardsMastered || it.practiceSolved) }
    val notStartedChapters = allChapters.count { !it.coreReadingDone && !it.flashcardsMastered && !it.practiceSolved }
    val overallCompletionPct = if (totalChapters > 0) (completedChapters.toDouble() / totalChapters.toDouble()) * 100.0 else 0.0

    // Sub-tasks granular completion
    val readingsDoneCount = allChapters.count { it.coreReadingDone }
    val flashcardsMasteredCount = allChapters.count { it.flashcardsMastered }
    val practiceSolvedCount = allChapters.count { it.practiceSolved }

    // Unit test scores metrics
    val chaptersWithTests = allChapters.filter { it.unitTestScore != null && (it.unitTestMaxScore ?: 0) > 0 }
    val testAttemptCount = chaptersWithTests.size
    val averageTestPct = if (testAttemptCount > 0) {
        chaptersWithTests.mapNotNull { it.unitTestPercentage }.average()
    } else 0.0

    val q1Count = chaptersWithTests.count { it.unitTestQuartile == ScoreQuartile.Q1_EXCELLENT }
    val q2Count = chaptersWithTests.count { it.unitTestQuartile == ScoreQuartile.Q2_GOOD }
    val q3Count = chaptersWithTests.count { it.unitTestQuartile == ScoreQuartile.Q3_AT_RISK }
    val q4Count = chaptersWithTests.count { it.unitTestQuartile == ScoreQuartile.Q4_NEEDS_WORK }

    // Weak chapters needing attention: test score < 60% or uncompleted practice QB
    val weakChapters = allChapters.filter {
        val testScoreLow = (it.unitTestPercentage != null && it.unitTestPercentage!! < 60.0)
        testScoreLow || (it.coreReadingDone && !it.practiceSolved)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("analytics_screen")
    ) {
        // Scope Filter Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Topics Completed Analytics",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Curriculum completion velocity, domain mastery, and unit test diagnostics",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ExamPart.COMBINED to "Combined (${books.size} Books)",
                        ExamPart.PART_I to "Part I (4 Books)",
                        ExamPart.PART_II to "Part II (6 Books)"
                    ).forEach { (part, label) ->
                        FilterChip(
                            selected = selectedScope == part,
                            onClick = { selectedScope = part },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftBlueContainer,
                                selectedLabelColor = SapphireBlue
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Big Primary Completion Overview
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(SoftBlueContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = ElectricBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Full Topic Mastery Rate",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "$completedChapters of $totalChapters readings fully cleared",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }

                    Text(
                        text = String.format(Locale.US, "%.1f%%", overallCompletionPct),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = if (overallCompletionPct >= 70.0) QuartileQ1Green else ElectricBlue
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { (overallCompletionPct / 100.0).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = if (overallCompletionPct >= 70.0) QuartileQ1Green else ElectricBlue,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Breakdown 3 mini cards: Completed, In Progress, Not Started
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniStatusBox(
                        title = "Completed",
                        count = completedChapters,
                        total = totalChapters,
                        color = QuartileQ1Green,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatusBox(
                        title = "In Progress",
                        count = inProgressChapters,
                        total = totalChapters,
                        color = GoldAccent,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatusBox(
                        title = "Not Started",
                        count = notStartedChapters,
                        total = totalChapters,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sub-Task Triad Distribution
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Sub-Task Progress Triad",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Every chapter requires completing all three pillars to achieve mastery",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )

                Spacer(modifier = Modifier.height(14.dp))

                SubTaskMetricRow(
                    icon = Icons.Default.MenuBook,
                    label = "Core Readings Completed",
                    count = readingsDoneCount,
                    total = totalChapters,
                    tint = ElectricBlue
                )
                Spacer(modifier = Modifier.height(10.dp))
                SubTaskMetricRow(
                    icon = Icons.Default.Style,
                    label = "Flashcards Mastered",
                    count = flashcardsMasteredCount,
                    total = totalChapters,
                    tint = SapphireBlue
                )
                Spacer(modifier = Modifier.height(10.dp))
                SubTaskMetricRow(
                    icon = Icons.Default.Quiz,
                    label = "Practice QB / EOC Solved",
                    count = practiceSolvedCount,
                    total = totalChapters,
                    tint = QuartileQ1Green
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chapter Unit Test Performance Analytics Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Chapter Unit Test Performance",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "$testAttemptCount chapters evaluated with unit tests",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }

                    if (testAttemptCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                averageTestPct >= 70.0 -> QuartileQ1Green.copy(alpha = 0.15f)
                                averageTestPct >= 60.0 -> QuartileQ2Blue.copy(alpha = 0.15f)
                                else -> QuartileQ4Red.copy(alpha = 0.15f)
                            }
                        ) {
                            Text(
                                text = "Avg: ${String.format(Locale.US, "%.1f%%", averageTestPct)}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        averageTestPct >= 70.0 -> QuartileQ1Green
                                        averageTestPct >= 60.0 -> QuartileQ2Blue
                                        else -> QuartileQ4Red
                                    }
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quartile Bar Breakdown
                if (testAttemptCount > 0) {
                    Text(
                        text = "GARP Quartile Distribution:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuartileChip(label = "Q1 (≥70%)", count = q1Count, color = QuartileQ1Green, modifier = Modifier.weight(1f))
                        QuartileChip(label = "Q2 (60-69%)", count = q2Count, color = QuartileQ2Blue, modifier = Modifier.weight(1f))
                        QuartileChip(label = "Q3 (50-59%)", count = q3Count, color = QuartileQ3Orange, modifier = Modifier.weight(1f))
                        QuartileChip(label = "Q4 (<50%)", count = q4Count, color = QuartileQ4Red, modifier = Modifier.weight(1f))
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No chapter unit test marks recorded yet.\nTap 'Add Test Marks' on any chapter in Curriculum to record sectional quiz scores.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Domain by Domain Mastery Breakdown
        Text(
            text = "Curriculum Domain Mastery",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))

        scopedBooks.forEach { book ->
            val bookChapters = book.chapters
            val bTotal = bookChapters.size
            val bDone = bookChapters.count { it.isCompleted }
            val bPct = if (bTotal > 0) (bDone.toDouble() / bTotal.toDouble()) * 100.0 else 0.0

            val bTests = bookChapters.filter { it.unitTestScore != null && (it.unitTestMaxScore ?: 0) > 0 }
            val bAvgTest = if (bTests.isNotEmpty()) bTests.mapNotNull { it.unitTestPercentage }.average() else null

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SoftBlueContainer
                            ) {
                                Text(
                                    text = book.code,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SapphireBlue
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }

                        Text(
                            text = "$bDone/$bTotal Done (${bPct.toInt()}%)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (bDone == bTotal) QuartileQ1Green else ElectricBlue
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { (bPct / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (bDone == bTotal) QuartileQ1Green else ElectricBlue,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    if (bAvgTest != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Unit Test Avg (${bTests.size} tests)",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f%%", bAvgTest),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        bAvgTest >= 70.0 -> QuartileQ1Green
                                        bAvgTest >= 60.0 -> QuartileQ2Blue
                                        else -> QuartileQ4Red
                                    }
                                )
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Weak Topics Diagnostic Alert
        if (weakChapters.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, QuartileQ3Orange.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = QuartileQ3Orange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Diagnostic Alerts (${weakChapters.size} Chapters)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = QuartileQ3Orange
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "The following chapters have test scores <60% or missing practice question bank completion:",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    weakChapters.take(5).forEach { ch ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "R${ch.readingNumber}: ${ch.title}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                modifier = Modifier.weight(1f)
                            )
                            if (ch.unitTestPercentage != null) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = QuartileQ4Red.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "${ch.unitTestPercentage?.toInt()}% Test",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = QuartileQ4Red,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = GoldAccent.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "QB Pending",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MiniStatusBox(
    title: String,
    count: Int,
    total: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun SubTaskMetricRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    count: Int,
    total: Int,
    tint: Color
) {
    val pct = if (total > 0) (count.toDouble() / total.toDouble()) * 100.0 else 0.0

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                )
            }
            Text(
                text = "$count / $total (${pct.toInt()}%)",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = tint
                )
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (pct / 100.0).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = tint,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun QuartileChip(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
