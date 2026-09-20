package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RevisitChecklistItem
import com.example.data.model.TopicRevisit
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.Navy900
import com.example.ui.theme.QuartileQ1Green
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SoftBlueContainer

// Google Keep-inspired pastel color palette
val KeepPastelColors = listOf(
    Pair("#FFF9C4", "Pastel Yellow"),
    Pair("#FFCDD2", "Pastel Coral"),
    Pair("#DCFCE7", "Pastel Mint"),
    Pair("#E0F2FE", "Pastel Sky"),
    Pair("#F3E8FF", "Pastel Lavender"),
    Pair("#FEF3C7", "Pastel Amber"),
    Pair("#F5EBE0", "Pastel Sand"),
    Pair("#FFFFFF", "Clean White")
)

fun parseHexColor(hex: String, fallback: Color = Color.White): Color {
    return try {
        val clean = hex.removePrefix("#")
        val colorInt = if (clean.length == 6) {
            (0xFF000000 or clean.toLong(16)).toInt()
        } else {
            clean.toLong(16).toInt()
        }
        Color(colorInt)
    } catch (_: Exception) {
        fallback
    }
}

@Composable
fun TopicsToRevisitScreen(
    topics: List<TopicRevisit>,
    onToggleChecklistItem: (Long, String) -> Unit,
    onAddChecklistItem: (Long, String) -> Unit,
    onDeleteChecklistItem: (Long, String) -> Unit,
    onTogglePin: (Long) -> Unit,
    onUpdateColor: (Long, String) -> Unit,
    onDeleteTopic: (Long) -> Unit,
    onAddTopic: (String, String, String, List<String>, String, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedFilterTag by remember { mutableStateOf("ALL") } // "ALL", "PINNED", "HIGH_PRIORITY", "PART_I", "PART_II"

    // Filter topics
    val filteredTopics = remember(topics, selectedFilterTag) {
        when (selectedFilterTag) {
            "PINNED" -> topics.filter { it.isPinned }
            "HIGH_PRIORITY" -> topics.filter { it.priority == "HIGH" }
            "PART_I" -> topics.filter { it.chapterTag.contains("FMP") || it.chapterTag.contains("QFA") || it.chapterTag.contains("VRM") || it.chapterTag.contains("Part I", ignoreCase = true) }
            "PART_II" -> topics.filter { it.chapterTag.contains("MR") || it.chapterTag.contains("CR") || it.chapterTag.contains("OR") || it.chapterTag.contains("LRM") || it.chapterTag.contains("RAM") || it.chapterTag.contains("CI") || it.chapterTag.contains("Part II", ignoreCase = true) }
            else -> topics
        }
    }

    val pinnedTopics = filteredTopics.filter { it.isPinned }
    val otherTopics = filteredTopics.filter { !it.isPinned }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("topics_to_revisit_screen")
    ) {
        // Top Header Banner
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
                            text = "Topics to Revisit",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Interactive checklist notes inspired by Google Keep for mastering difficult concepts",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick Note Creator Input Bar (Google Keep style)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { showCreateDialog = true }
                        .testTag("quick_create_topic_bar"),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = ElectricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Add a topic to revisit or checklist...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = ElectricBlue,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val filters = listOf(
                        "ALL" to "All Topics (${topics.size})",
                        "PINNED" to "Pinned (${topics.count { it.isPinned }})",
                        "HIGH_PRIORITY" to "High Priority (${topics.count { it.priority == "HIGH" }})",
                        "PART_I" to "Part I Topics",
                        "PART_II" to "Part II Topics"
                    )

                    items(filters) { (key, label) ->
                        val isSelected = selectedFilterTag == key
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedFilterTag = key },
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

        // Pinned Topics Section
        if (pinnedTopics.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PushPin,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "PINNED TOPICS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = ElectricBlue,
                        letterSpacing = 1.sp
                    )
                )
            }
            Spacer(modifier = Modifier.height(6.dp))

            pinnedTopics.forEach { topic ->
                KeepTopicCard(
                    topic = topic,
                    onToggleChecklistItem = { itemId -> onToggleChecklistItem(topic.id, itemId) },
                    onAddChecklistItem = { text -> onAddChecklistItem(topic.id, text) },
                    onDeleteChecklistItem = { itemId -> onDeleteChecklistItem(topic.id, itemId) },
                    onTogglePin = { onTogglePin(topic.id) },
                    onUpdateColor = { color -> onUpdateColor(topic.id, color) },
                    onDelete = { onDeleteTopic(topic.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Other Topics Section
        if (otherTopics.isNotEmpty()) {
            if (pinnedTopics.isNotEmpty()) {
                Text(
                    text = "OTHERS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            otherTopics.forEach { topic ->
                KeepTopicCard(
                    topic = topic,
                    onToggleChecklistItem = { itemId -> onToggleChecklistItem(topic.id, itemId) },
                    onAddChecklistItem = { text -> onAddChecklistItem(topic.id, text) },
                    onDeleteChecklistItem = { itemId -> onDeleteChecklistItem(topic.id, itemId) },
                    onTogglePin = { onTogglePin(topic.id) },
                    onUpdateColor = { color -> onUpdateColor(topic.id, color) },
                    onDelete = { onDeleteTopic(topic.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        if (topics.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No topics in revisit list yet",
                        style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { showCreateDialog = true }) {
                        Text("Add First Topic")
                    }
                }
            }
        }
    }

    // Create New Topic / Note Dialog
    if (showCreateDialog) {
        CreateTopicDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, tag, color, items, notes, priority, isPinned ->
                onAddTopic(title, tag, color, items, notes, priority, isPinned)
                showCreateDialog = false
            }
        )
    }
}

@Composable
fun KeepTopicCard(
    topic: TopicRevisit,
    onToggleChecklistItem: (String) -> Unit,
    onAddChecklistItem: (String) -> Unit,
    onDeleteChecklistItem: (String) -> Unit,
    onTogglePin: () -> Unit,
    onUpdateColor: (String) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg = parseHexColor(topic.colorHex)
    val isLightCard = true
    val textColor = Color(0xFF1E293B) // slate 800 for high readability on pastels
    val subtleTextColor = Color(0xFF64748B) // slate 500

    var showPaletteMenu by remember { mutableStateOf(false) }
    var newItemText by remember { mutableStateOf("") }
    var isAddingItem by remember { mutableStateOf(false) }
    var showCompletedItems by remember { mutableStateOf(false) }

    val uncompletedItems = topic.items.filter { !it.isDone }
    val completedItems = topic.items.filter { it.isDone }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("keep_topic_card_${topic.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, Color(0x22000000)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row: Title, Tag & Pin Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = topic.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                        )
                    }

                    if (topic.chapterTag.isNotBlank() || topic.priority == "HIGH") {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (topic.chapterTag.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0x1F000000)
                                ) {
                                    Text(
                                        text = topic.chapterTag,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textColor
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            if (topic.priority == "HIGH") {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0x33EF4444)
                                ) {
                                    Text(
                                        text = "High Yield",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB91C1C)
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Pin Action
                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (topic.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = "Pin Note",
                        tint = if (topic.isPinned) ElectricBlue else subtleTextColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Uncompleted Checklist Items
            uncompletedItems.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleChecklistItem(item.id) }
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.isDone,
                        onCheckedChange = { onToggleChecklistItem(item.id) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = ElectricBlue,
                            uncheckedColor = Color(0x66000000)
                        ),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = textColor,
                            fontSize = 14.sp
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { onDeleteChecklistItem(item.id) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Delete Item",
                            tint = subtleTextColor.copy(alpha = 0.5f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Completed Items (Collapsible section like Google Keep)
            if (completedItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCompletedItems = !showCompletedItems }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (showCompletedItems) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = subtleTextColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${completedItems.size} completed items",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = subtleTextColor,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                if (showCompletedItems) {
                    completedItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleChecklistItem(item.id) }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = item.isDone,
                                onCheckedChange = { onToggleChecklistItem(item.id) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = QuartileQ1Green,
                                    checkmarkColor = Color.White
                                ),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = subtleTextColor,
                                    textDecoration = TextDecoration.LineThrough,
                                    fontSize = 14.sp
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onDeleteChecklistItem(item.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Delete",
                                    tint = subtleTextColor.copy(alpha = 0.4f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Inline Add Checklist Item
            if (isAddingItem) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newItemText,
                        onValueChange = { newItemText = it },
                        placeholder = { Text("Add item to checklist...", fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = textColor),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = Color(0x33000000)
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            if (newItemText.isNotBlank()) {
                                onAddChecklistItem(newItemText.trim())
                                newItemText = ""
                                isAddingItem = false
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Add", tint = ElectricBlue)
                    }
                    IconButton(
                        onClick = {
                            newItemText = ""
                            isAddingItem = false
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel", tint = subtleTextColor)
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .clickable { isAddingItem = true }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Item",
                        tint = subtleTextColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "List item",
                        style = MaterialTheme.typography.bodySmall.copy(color = subtleTextColor)
                    )
                }
            }

            // Additional Notes text (if any)
            if (topic.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0x1A000000))
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = topic.notes,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = textColor.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Footer Actions: Color Palette Picker & Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    IconButton(
                        onClick = { showPaletteMenu = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Change Color",
                            tint = subtleTextColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showPaletteMenu,
                        onDismissRequest = { showPaletteMenu = false }
                    ) {
                        Text(
                            text = "Color",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                            KeepPastelColors.forEach { (hex, _) ->
                                Box(
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(parseHexColor(hex))
                                        .border(1.dp, Color.Gray.copy(alpha = 0.5f), CircleShape)
                                        .clickable {
                                            onUpdateColor(hex)
                                            showPaletteMenu = false
                                        }
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Topic",
                        tint = subtleTextColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CreateTopicDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, List<String>, String, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var chapterTag by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("#FFF9C4") }
    var notes by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("MEDIUM") }
    var isPinned by remember { mutableStateOf(false) }

    val itemsList = remember { mutableStateListOf<String>() }
    var currentItemText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "New Revisit Topic",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Topic Title (e.g. Extreme Value Theory)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = chapterTag,
                    onValueChange = { chapterTag = it },
                    label = { Text("Curriculum Domain / Tag (e.g. VRM, Credit Risk)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Checklist Items Builder
                Text(
                    text = "Checklist Tasks:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                )

                itemsList.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("• ", color = ElectricBlue, fontWeight = FontWeight.Bold)
                            Text(item, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(
                            onClick = { itemsList.removeAt(index) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = currentItemText,
                        onValueChange = { currentItemText = it },
                        placeholder = { Text("Task (e.g. Re-read Hill estimator)", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = {
                            if (currentItemText.isNotBlank()) {
                                itemsList.add(currentItemText.trim())
                                currentItemText = ""
                            }
                        }
                    ) {
                        Text("Add")
                    }
                }

                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Key Formula or Pitfall Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                // Color Selection
                Text(
                    text = "Note Color:",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    KeepPastelColors.take(5).forEach { (hex, _) ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(
                                    width = if (selectedColor == hex) 2.5.dp else 1.dp,
                                    color = if (selectedColor == hex) ElectricBlue else Color.Gray.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex }
                        )
                    }
                }

                // High Priority Switch / Pin Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.clickable {
                            priority = if (priority == "HIGH") "MEDIUM" else "HIGH"
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = priority == "HIGH",
                            onCheckedChange = { priority = if (it) "HIGH" else "MEDIUM" }
                        )
                        Text("High Yield Priority", fontSize = 12.sp)
                    }

                    Row(
                        modifier = Modifier.clickable { isPinned = !isPinned },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isPinned,
                            onCheckedChange = { isPinned = it }
                        )
                        Text("Pin Note", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(
                            title.trim(),
                            chapterTag.trim(),
                            selectedColor,
                            itemsList.toList(),
                            notes.trim(),
                            priority,
                            isPinned
                        )
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Save Topic Note")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
