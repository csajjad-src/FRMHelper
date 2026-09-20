package com.example.ui.components

import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurriculumBook
import com.example.data.model.ExamPart
import com.example.data.model.FormulaCheatItem
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.Navy900
import com.example.ui.theme.QuartileQ1Green
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SoftBlueContainer

@Composable
fun FormulaCheatSheet(
    formulas: List<FormulaCheatItem>,
    books: List<CurriculumBook>,
    activeExamPart: ExamPart,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedBookCodes by remember { mutableStateOf(setOf<String>()) }
    var completedChaptersOnly by remember { mutableStateOf(false) }

    // Completed chapter IDs lookup
    val completedChapterIds = remember(books) {
        books.flatMap { it.chapters }.filter { it.isCompleted }.map { it.id }.toSet()
    }

    val availableBookCodes = remember(books, activeExamPart) {
        val scoped = when (activeExamPart) {
            ExamPart.PART_I -> books.filter { it.part == ExamPart.PART_I }
            ExamPart.PART_II -> books.filter { it.part == ExamPart.PART_II }
            ExamPart.COMBINED -> books
        }
        scoped.map { it.code }.distinct()
    }

    val filteredFormulas = formulas.filter { f ->
        val partMatch = when (activeExamPart) {
            ExamPart.PART_I -> f.part == ExamPart.PART_I
            ExamPart.PART_II -> f.part == ExamPart.PART_II
            ExamPart.COMBINED -> true
        }
        val bookMatch = selectedBookCodes.isEmpty() || selectedBookCodes.contains(f.bookCode)
        val completedMatch = !completedChaptersOnly || completedChapterIds.contains(f.chapterId)
        val searchMatch = searchQuery.isBlank() ||
                f.title.contains(searchQuery, ignoreCase = true) ||
                f.formulaDisplay.contains(searchQuery, ignoreCase = true) ||
                f.bookCode.contains(searchQuery, ignoreCase = true)

        partMatch && bookMatch && completedMatch && searchMatch
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("formula_cheat_sheet_screen")
    ) {
        // Control & Filter Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Formula Cheat Sheet",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "High-Density Math & Risk Models (${filteredFormulas.size} formulas)",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }

                    Button(
                        onClick = {
                            shareFormulaSheet(context, filteredFormulas)
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier.testTag("btn_export_formula_sheet")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export / Share")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Filter by formula or keyword...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Completed Chapters Only toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Show Formulas for Completed Chapters Only",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                    )
                    Switch(
                        checked = completedChaptersOnly,
                        onCheckedChange = { completedChaptersOnly = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = ElectricBlue)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Book code chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedBookCodes.isEmpty(),
                        onClick = { selectedBookCodes = emptySet() },
                        label = { Text("All Books") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    availableBookCodes.forEach { code ->
                        val isSelected = selectedBookCodes.contains(code)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedBookCodes = if (isSelected) {
                                    selectedBookCodes - code
                                } else {
                                    selectedBookCodes + code
                                }
                            },
                            label = { Text(code) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Formula List Cards
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filteredFormulas.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No formulas match current filter",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Adjust book selections, completed filter, or search query.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
            } else {
                filteredFormulas.forEach { item ->
                    FormulaCardItem(item = item)
                }
            }
        }
    }
}

@Composable
private fun FormulaCardItem(item: FormulaCheatItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("formula_card_${item.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SoftBlueContainer
                ) {
                    Text(
                        text = "${item.part.shortCode} • Book ${item.bookCode}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = SapphireBlue
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                if (item.isStarred) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Starred",
                        tint = GoldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Mathematical Equation Display (Formatted KaTeX style)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Navy900
            ) {
                Text(
                    text = item.formulaDisplay,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF67E8F9), // Neon cyan
                        lineHeight = 22.sp
                    ),
                    modifier = Modifier.padding(12.dp)
                )
            }

            if (item.variables.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    item.variables.forEach { (sym, desc) ->
                        Text(
                            text = "• $sym: $desc",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            if (!item.edgeCases.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier
                                .size(14.dp)
                                .padding(top = 1.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Edge Cases: ${item.edgeCases}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    }
}

private fun shareFormulaSheet(context: Context, formulas: List<FormulaCheatItem>) {
    val sb = StringBuilder()
    sb.append("========================================\n")
    sb.append("FRM MASTERPREP - FORMULA CHEAT SHEET\n")
    sb.append("GARP® Financial Risk Manager Examination\n")
    sb.append("Total Formulas: ${formulas.size}\n")
    sb.append("========================================\n\n")

    formulas.forEachIndexed { idx, f ->
        sb.append("${idx + 1}. [${f.bookCode}] ${f.title}\n")
        sb.append("Formula:\n${f.formulaDisplay}\n")
        if (f.variables.isNotEmpty()) {
            sb.append("Variables:\n")
            f.variables.forEach { (sym, desc) ->
                sb.append("  - $sym: $desc\n")
            }
        }
        if (!f.edgeCases.isNullOrBlank()) {
            sb.append("Exam Tip / Edge Cases: ${f.edgeCases}\n")
        }
        sb.append("----------------------------------------\n\n")
    }

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_TEXT, sb.toString())
        putExtra(Intent.EXTRA_SUBJECT, "FRM MasterPrep Formula Cheat Sheet")
        type = "text/plain"
    }
    context.startActivity(Intent.createChooser(sendIntent, "Export Formula Sheet"))
}
