package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.model.Chapter
import com.example.data.model.CurriculumBook
import com.example.data.model.ExamPart
import com.example.data.model.ScoreQuartile
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.QuartileQ1Green
import com.example.ui.theme.QuartileQ2Blue
import com.example.ui.theme.QuartileQ3Orange
import com.example.ui.theme.QuartileQ4Red
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SoftBlueContainer
import java.util.Locale

import com.example.data.model.UnitTestRecord
import com.example.ui.theme.PartIContainer
import com.example.ui.theme.PartIElectric
import com.example.ui.theme.PartIPrimary
import com.example.ui.theme.PartIIContainer
import com.example.ui.theme.PartIIPrimary
import com.example.ui.theme.PartIIViolet

@Composable
fun CurriculumTree(
    books: List<CurriculumBook>,
    activeExamPart: ExamPart,
    currentFilter: String, // "ALL", "PENDING", "COMPLETED", "STARRED"
    searchQuery: String,
    onFilterChanged: (String) -> Unit,
    onSearchChanged: (String) -> Unit,
    onToggleSubTask: (String, Int) -> Unit,
    onToggleChapterStarred: (String) -> Unit,
    onRecordUnitTest: (String, Int, Int) -> Unit = { _, _, _ -> },
    onAddUnitTest: (String, String, Int, Int, String) -> Unit = { _, _, _, _, _ -> },
    onDeleteUnitTest: (Long) -> Unit = {},
    onClearUnitTest: (String) -> Unit = {},
    onAddToRevisit: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    // Accordion expansion state per book
    val expandedBooks = remember { mutableStateMapOf<String, Boolean>() }

    // Dialog state for recording unit test
    var selectedChapterForTest by remember { mutableStateOf<Chapter?>(null) }
    var selectedChapterForRevisit by remember { mutableStateOf<Chapter?>(null) }

    // Filter books by exam part scope
    val scopedBooks = when (activeExamPart) {
        ExamPart.PART_I -> books.filter { it.part == ExamPart.PART_I }
        ExamPart.PART_II -> books.filter { it.part == ExamPart.PART_II }
        ExamPart.COMBINED -> books
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChanged,
            placeholder = { Text("Search readings, concepts, formulas...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChanged("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("curriculum_search_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Fast filter chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("ALL" to "All", "PENDING" to "Pending", "COMPLETED" to "Completed", "STARRED" to "★ Starred").forEach { (filterKey, label) ->
                val isSelected = currentFilter == filterKey
                FilterChip(
                    selected = isSelected,
                    onClick = { onFilterChanged(filterKey) },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue,
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("filter_chip_$filterKey")
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Strict 3-Item Rule Infobox
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = SoftBlueContainer.copy(alpha = 0.4f),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Strict Rule: Chapter completes ONLY when Core Reading, Flashcards, and Practice QB are ALL checked.",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        color = SapphireBlue,
                        lineHeight = 15.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Books list
        scopedBooks.forEach { book ->
            // Filter chapters within the book based on current filter & search query
            val matchingChapters = book.chapters.filter { ch ->
                val matchesFilter = when (currentFilter) {
                    "PENDING" -> !ch.isCompleted
                    "COMPLETED" -> ch.isCompleted
                    "STARRED" -> ch.isStarred
                    else -> true
                }
                val matchesSearch = searchQuery.isBlank() ||
                        ch.title.contains(searchQuery, ignoreCase = true) ||
                        book.title.contains(searchQuery, ignoreCase = true) ||
                        book.code.contains(searchQuery, ignoreCase = true)

                matchesFilter && matchesSearch
            }

            if (matchingChapters.isNotEmpty() || searchQuery.isBlank()) {
                val isExpanded = expandedBooks[book.id] ?: true
                val totalChapters = book.chapters.size
                val completedInBook = book.chapters.count { it.isCompleted }
                val bookProgressPct = if (totalChapters > 0) (completedInBook.toDouble() / totalChapters.toDouble()) * 100.0 else 0.0

                val isPartI = book.part == ExamPart.PART_I
                val primaryThemeColor = if (isPartI) PartIElectric else PartIIViolet
                val containerThemeColor = if (isPartI) PartIContainer else PartIIContainer

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .testTag("book_card_${book.code}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(1.dp, primaryThemeColor.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                    ) {
                        // Book Accordion Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedBooks[book.id] = !isExpanded
                                }
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(containerThemeColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = book.code,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = primaryThemeColor
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = book.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${book.part.shortCode} • Weight: ${book.weightPercentage}% • $completedInBook/$totalChapters Done",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp
                                        )
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${bookProgressPct.toInt()}%",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (completedInBook == totalChapters) QuartileQ1Green else primaryThemeColor
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Progress line across book
                        LinearProgressIndicator(
                            progress = { (bookProgressPct / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.5.dp),
                            color = if (completedInBook == totalChapters) QuartileQ1Green else primaryThemeColor,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        )

                        // Book Chapters Accordion Body
                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                matchingChapters.forEach { chapter ->
                                    ChapterItemRow(
                                        chapter = chapter,
                                        onToggleSubTask = { subTaskIndex ->
                                            onToggleSubTask(chapter.id, subTaskIndex)
                                        },
                                        onToggleStarred = {
                                            onToggleChapterStarred(chapter.id)
                                        },
                                        onOpenUnitTestDialog = {
                                            selectedChapterForTest = chapter
                                        },
                                        onOpenRevisitDialog = {
                                            selectedChapterForRevisit = chapter
                                        },
                                        onClearUnitTest = {
                                            onClearUnitTest(chapter.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Unit Test Record Dialog with multi-test support
    selectedChapterForTest?.let { chapter ->
        UnitTestScoreDialog(
            chapter = chapter,
            onDismiss = { selectedChapterForTest = null },
            onSave = { provider, score, maxScore, notes ->
                onAddUnitTest(chapter.id, provider, score, maxScore, notes)
            },
            onDeleteTest = { testId ->
                onDeleteUnitTest(testId)
            }
        )
    }

    // Add to Revisit Dialog
    selectedChapterForRevisit?.let { chapter ->
        QuickAddToRevisitDialog(
            chapter = chapter,
            onDismiss = { selectedChapterForRevisit = null },
            onConfirm = { title, tag ->
                onAddToRevisit(title, tag)
                selectedChapterForRevisit = null
            }
        )
    }
}

@Composable
private fun ChapterItemRow(
    chapter: Chapter,
    onToggleSubTask: (Int) -> Unit,
    onToggleStarred: () -> Unit,
    onOpenUnitTestDialog: () -> Unit,
    onOpenRevisitDialog: () -> Unit,
    onClearUnitTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("chapter_item_${chapter.id}"),
        shape = RoundedCornerShape(12.dp),
        color = if (chapter.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            width = if (chapter.isCompleted) 1.5.dp else 1.dp,
            color = if (chapter.isCompleted) QuartileQ1Green.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Chapter Title & Status Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                color = if (chapter.isCompleted) QuartileQ1Green else MaterialTheme.colorScheme.surfaceVariant,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (chapter.isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Completed",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = "${chapter.readingNumber}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "R${chapter.readingNumber}: ${chapter.title}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (chapter.isCompleted) FontWeight.SemiBold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Quick add to Revisit Bookmark
                    IconButton(
                        onClick = onOpenRevisitDialog,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = "Add to Revisit",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Stumble List Star Toggle
                    IconButton(
                        onClick = onToggleStarred,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (chapter.isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Star Chapter",
                            tint = if (chapter.isStarred) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Strict 3-Item Sub-tasks Checklist
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(vertical = 4.dp, horizontal = 6.dp)
            ) {
                SubTaskRow(
                    label = "Core Reading Completed (GARP text / notes)",
                    icon = Icons.Default.MenuBook,
                    isChecked = chapter.coreReadingDone,
                    onToggle = { onToggleSubTask(1) }
                )
                SubTaskRow(
                    label = "Formula & Theory Flashcards Mastered",
                    icon = Icons.Default.Style,
                    isChecked = chapter.flashcardsMastered,
                    onToggle = { onToggleSubTask(2) }
                )
                SubTaskRow(
                    label = "Practice Question Bank / EOC Solved",
                    icon = Icons.Default.Quiz,
                    isChecked = chapter.practiceSolved,
                    onToggle = { onToggleSubTask(3) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Unit Test Marks Banner / Action
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = if (chapter.unitTestScore != null) {
                    when (chapter.unitTestQuartile) {
                        ScoreQuartile.Q1_EXCELLENT -> QuartileQ1Green.copy(alpha = 0.1f)
                        ScoreQuartile.Q2_GOOD -> QuartileQ2Blue.copy(alpha = 0.1f)
                        ScoreQuartile.Q3_AT_RISK -> QuartileQ3Orange.copy(alpha = 0.1f)
                        ScoreQuartile.Q4_NEEDS_WORK -> QuartileQ4Red.copy(alpha = 0.1f)
                        null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    }
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (chapter.unitTestScore != null) {
                        val pct = chapter.unitTestPercentage ?: 0.0
                        val q = chapter.unitTestQuartile
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Grade,
                                contentDescription = null,
                                tint = when (q) {
                                    ScoreQuartile.Q1_EXCELLENT -> QuartileQ1Green
                                    ScoreQuartile.Q2_GOOD -> QuartileQ2Blue
                                    ScoreQuartile.Q3_AT_RISK -> QuartileQ3Orange
                                    else -> QuartileQ4Red
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Unit Test: ${chapter.unitTestScore}/${chapter.unitTestMaxScore} (${pct.toInt()}%)",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = when (q) {
                                    ScoreQuartile.Q1_EXCELLENT -> QuartileQ1Green
                                    ScoreQuartile.Q2_GOOD -> QuartileQ2Blue
                                    ScoreQuartile.Q3_AT_RISK -> QuartileQ3Orange
                                    else -> QuartileQ4Red
                                }
                            ) {
                                Text(
                                    text = when (q) {
                                        ScoreQuartile.Q1_EXCELLENT -> "Q1"
                                        ScoreQuartile.Q2_GOOD -> "Q2"
                                        ScoreQuartile.Q3_AT_RISK -> "Q3"
                                        else -> "Q4"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onOpenUnitTestDialog,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Marks",
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            IconButton(
                                onClick = onClearUnitTest,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear Marks",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Unit Test Marks: Not Recorded",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        )

                        TextButton(
                            onClick = onOpenUnitTestDialog,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Grade,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Marks", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UnitTestScoreDialog(
    chapter: Chapter,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, String) -> Unit,
    onDeleteTest: (Long) -> Unit
) {
    val providers = listOf("GARP Official", "Schweser", "Bionic Turtle", "AnalystPrep", "Wiley", "Other")
    var selectedProvider by remember { mutableStateOf(providers[0]) }
    var scoreText by remember { mutableStateOf("") }
    var maxScoreText by remember { mutableStateOf("20") }
    var notesText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isAddingNew by remember { mutableStateOf(chapter.testRecords.isEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "Unit Test Analytics & Attempts",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "R${chapter.readingNumber}: ${chapter.title}",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Existing test records history list
                if (chapter.testRecords.isNotEmpty()) {
                    Text(
                        text = "Recorded Test Attempts (${chapter.testRecords.size}):",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        chapter.testRecords.forEach { record ->
                            val q = record.quartile
                            val qColor = Color(q.colorHex)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, qColor.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = ElectricBlue.copy(alpha = 0.12f)
                                            ) {
                                                Text(
                                                    text = record.provider,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = ElectricBlue
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${record.score}/${record.maxScore} (${record.percentage.toInt()}%)",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        if (record.notes.isNotBlank()) {
                                            Text(
                                                text = record.notes,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = qColor
                                        ) {
                                            Text(
                                                text = when (q) {
                                                    ScoreQuartile.Q1_EXCELLENT -> "Q1"
                                                    ScoreQuartile.Q2_GOOD -> "Q2"
                                                    ScoreQuartile.Q3_AT_RISK -> "Q3"
                                                    else -> "Q4"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteTest(record.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Delete Test",
                                                tint = QuartileQ4Red,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!isAddingNew && chapter.testRecords.isNotEmpty()) {
                    Button(
                        onClick = { isAddingNew = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Grade, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Another Test Attempt")
                    }
                }

                if (isAddingNew) {
                    Text(
                        text = "Add New Test Attempt:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    // Provider chip selector
                    Column {
                        Text("Select Provider:", style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            providers.take(3).forEach { p ->
                                FilterChip(
                                    selected = selectedProvider == p,
                                    onClick = { selectedProvider = p },
                                    label = { Text(p, fontSize = 11.sp) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            providers.drop(3).forEach { p ->
                                FilterChip(
                                    selected = selectedProvider == p,
                                    onClick = { selectedProvider = p },
                                    label = { Text(p, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = scoreText,
                            onValueChange = {
                                scoreText = it.filter { char -> char.isDigit() }
                                errorMsg = null
                            },
                            label = { Text("Score") },
                            placeholder = { Text("16") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = maxScoreText,
                            onValueChange = {
                                maxScoreText = it.filter { char -> char.isDigit() }
                                errorMsg = null
                            },
                            label = { Text("Max") },
                            placeholder = { Text("20") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("Notes / Topic Focus (Optional)") },
                        placeholder = { Text("e.g. Weak on Vasicek rate model derivation") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Quick score preview and quartile indicator
                    val score = scoreText.toIntOrNull()
                    val maxScore = maxScoreText.toIntOrNull()
                    if (score != null && maxScore != null && maxScore > 0) {
                        val pct = (score.toDouble() / maxScore.toDouble()) * 100.0
                        val quartile = ScoreQuartile.fromPercentage(pct)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(quartile.colorHex).copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Percentage: ${String.format(Locale.US, "%.1f%%", pct)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = quartile.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(quartile.colorHex)
                                    )
                                )
                            }
                        }
                    }

                    errorMsg?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            if (isAddingNew) {
                Button(
                    onClick = {
                        val s = scoreText.toIntOrNull()
                        val m = maxScoreText.toIntOrNull()
                        if (s == null || m == null || m <= 0 || s > m) {
                            errorMsg = "Please enter valid score (score cannot exceed max)."
                        } else {
                            onSave(selectedProvider, s, m, notesText)
                            isAddingNew = false
                            scoreText = ""
                        }
                    }
                ) {
                    Text("Save Attempt")
                }
            } else {
                Button(onClick = onDismiss) {
                    Text("Done")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun QuickAddToRevisitDialog(
    chapter: Chapter,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var title by remember { mutableStateOf(chapter.title) }
    var tag by remember { mutableStateOf("${chapter.bookCode} - R${chapter.readingNumber}") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add to Topics to Revisit",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Create a Google Keep-style checklist note for this reading to review tricky formulas and pitfalls.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Topic Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("Book & Chapter Tag") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title.trim(), tag.trim())
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Add to Revisit List")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


@Composable
private fun SubTaskRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isChecked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = ElectricBlue,
                checkmarkColor = Color.White
            ),
            modifier = Modifier.size(32.dp)
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isChecked) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isChecked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}
