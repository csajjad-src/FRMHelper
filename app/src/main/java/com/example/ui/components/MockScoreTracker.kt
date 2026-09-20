package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MockExamEntity
import com.example.data.local.percentageScore
import com.example.data.local.quartile
import com.example.data.model.ExamPart
import com.example.data.model.ScoreQuartile
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.Navy900
import com.example.ui.theme.QuartileQ1Green
import com.example.ui.theme.QuartileQ2Yellow
import com.example.ui.theme.QuartileQ3Orange
import com.example.ui.theme.QuartileQ4Red
import com.example.ui.theme.SoftBlueContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MockScoreTracker(
    mockExams: List<MockExamEntity>,
    activeExamPart: ExamPart,
    onAddMockExam: (String, Long, ExamPart, Int, Int, Int, String) -> Unit,
    onDeleteMockExam: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    val averageScorePct = remember(mockExams) {
        if (mockExams.isNotEmpty()) {
            mockExams.map { it.percentageScore }.average()
        } else {
            0.0
        }
    }

    val passReadinessVerdict = when {
        mockExams.isEmpty() -> "No mock exams logged yet. Aim for at least 3 full-length timed mocks."
        averageScorePct >= 70.0 -> "Strong Pass Candidate: Average score is above the 70% GARP benchmark."
        averageScorePct >= 62.0 -> "Competitive / Borderline: Focus on strengthening weak quartile areas."
        else -> "Needs Focused Revision: Drill formula cards and practice QB before re-attempting."
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mock_score_tracker_screen")
    ) {
        // Analytics Summary Card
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(SoftBlueContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Assessment,
                                contentDescription = null,
                                tint = ElectricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Mock Exam Diagnostics",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "GARP® 4-Hour Simulation Tracker",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier.testTag("btn_log_mock_exam")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log Mock")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatBox(
                        title = "Mocks Logged",
                        value = "${mockExams.size}",
                        color = ElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        title = "Mean Score",
                        value = if (mockExams.isNotEmpty()) "${String.format(Locale.US, "%.1f", averageScorePct)}%" else "--",
                        color = if (averageScorePct >= 70) QuartileQ1Green else if (averageScorePct >= 60) QuartileQ2Yellow else QuartileQ4Red,
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        title = "Benchmark",
                        value = "70.0%",
                        color = GoldAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Readiness verdict banner
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = passReadinessVerdict,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quartile Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            QuartileLegendItem(label = "Q1: ≥70%", color = QuartileQ1Green)
            QuartileLegendItem(label = "Q2: 60-69%", color = QuartileQ2Yellow)
            QuartileLegendItem(label = "Q3: 50-59%", color = QuartileQ3Orange)
            QuartileLegendItem(label = "Q4: <50%", color = QuartileQ4Red)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Mock Exam Log List
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (mockExams.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No Exam Sessions Recorded",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Click 'Log Mock' to record your GARP practice exam or third-party diagnostic scores.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
            } else {
                mockExams.forEach { exam ->
                    MockExamItemRow(
                        exam = exam,
                        onDelete = { onDeleteMockExam(exam.id) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddMockExamDialog(
            activePart = activeExamPart,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, part, raw, max, dur, notes ->
                onAddMockExam(name, System.currentTimeMillis(), part, raw, max, dur, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun StatBox(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant))
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = color))
        }
    }
}

@Composable
private fun QuartileLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant))
    }
}

@Composable
private fun MockExamItemRow(exam: MockExamEntity, onDelete: () -> Unit) {
    val qColor = when (exam.quartile) {
        ScoreQuartile.Q1_EXCELLENT -> QuartileQ1Green
        ScoreQuartile.Q2_GOOD -> QuartileQ2Yellow
        ScoreQuartile.Q3_AT_RISK -> QuartileQ3Orange
        ScoreQuartile.Q4_NEEDS_WORK -> QuartileQ4Red
    }

    val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(exam.dateTakenMillis))

    Card(
        modifier = Modifier.fillMaxWidth().testTag("mock_exam_row_${exam.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = qColor.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, qColor)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = exam.quartile.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = qColor)
                        )
                        Text(
                            text = "${String.format(Locale.US, "%.0f", exam.percentageScore)}%",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold, color = qColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = exam.examName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${exam.part} • $dateStr • ${exam.rawScore}/${exam.maxScore} correct • ${exam.durationMinutes} mins",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )
                    if (exam.notes.isNotBlank()) {
                        Text(
                            text = exam.notes,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Mock",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AddMockExamDialog(
    activePart: ExamPart,
    onDismiss: () -> Unit,
    onConfirm: (String, ExamPart, Int, Int, Int, String) -> Unit
) {
    var name by remember { mutableStateOf("GARP 2024 Practice Exam 1") }
    var selectedPart by remember { mutableStateOf(if (activePart == ExamPart.PART_II) ExamPart.PART_II else ExamPart.PART_I) }
    var rawScoreStr by remember { mutableStateOf(if (selectedPart == ExamPart.PART_II) "58" else "72") }
    var maxScoreStr by remember { mutableStateOf(if (selectedPart == ExamPart.PART_II) "80" else "100") }
    var durationStr by remember { mutableStateOf("240") }
    var notes by remember { mutableStateOf("Review Valuation & Risk Models formulas") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Mock Exam Result") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Exam Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedPart == ExamPart.PART_I,
                        onClick = {
                            selectedPart = ExamPart.PART_I
                            maxScoreStr = "100"
                        },
                        label = { Text("Part I (100 Qs)") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricBlue, selectedLabelColor = Color.White)
                    )
                    FilterChip(
                        selected = selectedPart == ExamPart.PART_II,
                        onClick = {
                            selectedPart = ExamPart.PART_II
                            maxScoreStr = "80"
                        },
                        label = { Text("Part II (80 Qs)") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricBlue, selectedLabelColor = Color.White)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rawScoreStr,
                        onValueChange = { rawScoreStr = it },
                        label = { Text("Raw Score") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxScoreStr,
                        onValueChange = { maxScoreStr = it },
                        label = { Text("Max Questions") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = durationStr,
                    onValueChange = { durationStr = it },
                    label = { Text("Time Taken (minutes, 4h = 240)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Weak Areas") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val raw = rawScoreStr.toIntOrNull() ?: 70
                    val max = maxScoreStr.toIntOrNull() ?: 100
                    val dur = durationStr.toIntOrNull() ?: 240
                    onConfirm(name, selectedPart, raw, max, dur, notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) {
                Text("Save Mock")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
