package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExamPart
import com.example.ui.PacingMetrics
import com.example.ui.PacingUrgency
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.Navy900
import com.example.ui.theme.QuartileQ1Green
import com.example.ui.theme.QuartileQ2Yellow
import com.example.ui.theme.QuartileQ4Red
import com.example.ui.theme.SoftBlueContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import com.example.ui.theme.PartIElectric
import com.example.ui.theme.PartIIViolet

@Composable
fun PacingBanner(
    activePart: ExamPart,
    pacingPartI: PacingMetrics?,
    pacingPartII: PacingMetrics?,
    activePacing: PacingMetrics?,
    onSelectExamMode: (ExamPart) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pacing_banner_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header & Exam Mode Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                color = when (activePart) {
                                    ExamPart.PART_I -> PartIElectric.copy(alpha = 0.12f)
                                    ExamPart.PART_II -> PartIIViolet.copy(alpha = 0.12f)
                                    else -> SoftBlueContainer
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "Pacing Engine",
                            tint = when (activePart) {
                                ExamPart.PART_I -> PartIElectric
                                ExamPart.PART_II -> PartIIViolet
                                else -> ElectricBlue
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "GARP® Pacing Engine",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = "Daily Chapter Velocity Calculator",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Mode Selector Pill Tabs with distinct L1 vs L2 colors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(3.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ExamModeTabItem(
                    label = "Part I (L1)",
                    isSelected = activePart == ExamPart.PART_I,
                    activeColor = PartIElectric,
                    onClick = { onSelectExamMode(ExamPart.PART_I) },
                    modifier = Modifier.weight(1f)
                )
                ExamModeTabItem(
                    label = "Part II (L2)",
                    isSelected = activePart == ExamPart.PART_II,
                    activeColor = PartIIViolet,
                    onClick = { onSelectExamMode(ExamPart.PART_II) },
                    modifier = Modifier.weight(1f)
                )
                ExamModeTabItem(
                    label = "Combined",
                    isSelected = activePart == ExamPart.COMBINED,
                    activeColor = ElectricBlue,
                    onClick = { onSelectExamMode(ExamPart.COMBINED) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dual Countdown Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CountdownCardItem(
                    title = "Part I Sitting",
                    metrics = pacingPartI,
                    themeColor = PartIElectric,
                    isCurrentActive = activePart == ExamPart.PART_I || activePart == ExamPart.COMBINED,
                    modifier = Modifier.weight(1f)
                )
                CountdownCardItem(
                    title = "Part II Sitting",
                    metrics = pacingPartII,
                    themeColor = PartIIViolet,
                    isCurrentActive = activePart == ExamPart.PART_II || activePart == ExamPart.COMBINED,
                    modifier = Modifier.weight(1f)
                )
            }

            if (activePacing != null) {
                val activeThemeColor = when (activePart) {
                    ExamPart.PART_I -> PartIElectric
                    ExamPart.PART_II -> PartIIViolet
                    else -> ElectricBlue
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Progress Bar & Unfinished count
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Scope Progress (${activePacing.completedChaptersInScope}/${activePacing.totalChaptersInScope} Chapters)",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = "${activePacing.completionPercentage.toInt()}%",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = activeThemeColor
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { (activePacing.completionPercentage / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = activeThemeColor,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Dynamic Velocity & Pacing text
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Pacing Insight",
                            tint = GoldAccent,
                            modifier = Modifier
                                .size(18.dp)
                                .padding(top = 1.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = activePacing.recommendationMessage,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 18.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamModeTabItem(
    label: String,
    isSelected: Boolean,
    activeColor: Color = ElectricBlue,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) activeColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Composable
private fun CountdownCardItem(
    title: String,
    metrics: PacingMetrics?,
    themeColor: Color = ElectricBlue,
    isCurrentActive: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulseTransition")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val urgencyColor = when (metrics?.urgency) {
        PacingUrgency.GREEN -> QuartileQ1Green
        PacingUrgency.AMBER -> QuartileQ2Yellow
        PacingUrgency.PULSING_RED -> QuartileQ4Red
        null -> QuartileQ1Green
    }

    val urgencyText = when (metrics?.urgency) {
        PacingUrgency.GREEN -> ">60d On Track"
        PacingUrgency.AMBER -> "15–60d Warning"
        PacingUrgency.PULSING_RED -> "<15d Final Push"
        null -> "Scheduled"
    }

    val dateFormatted = if (metrics != null && metrics.targetDateMillis > 0L) {
        SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(metrics.targetDateMillis))
    } else {
        "Target Date"
    }

    Surface(
        modifier = modifier
            .border(
                width = if (isCurrentActive) 1.5.dp else 1.dp,
                color = if (isCurrentActive) ElectricBlue.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                shape = RoundedCornerShape(14.dp)
            ),
        shape = RoundedCornerShape(14.dp),
        color = if (isCurrentActive) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                // Urgency Dot Tag
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(if (metrics?.urgency == PacingUrgency.PULSING_RED) pulseAlpha else 1f)
                            .background(urgencyColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = urgencyText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            color = urgencyColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (metrics != null) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${metrics.daysLeft}",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "days",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${metrics.hoursLeft}h",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            } else {
                Text(
                    text = "--",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = dateFormatted,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}
