package com.sparky.androidai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

private const val DAYS_PER_WEEK = 7
private const val MUTED_ALPHA = 0.8f
private const val TRACK_ALPHA = 0.3f

@Composable
fun JourneyScreen(
    onOpenDay: (day: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val dayTitles = stringArrayResource(R.array.day_titles)
    val dayTerms = stringArrayResource(R.array.day_terms)
    val weekTitles = stringArrayResource(R.array.week_titles)
    val settings = rememberChatSettings()
    val chatCounts = uiState.conversations.groupingBy { it.day }.eachCount()
    val daysWithNotes = (1..dayTitles.size)
        .filter { !settings.getString(dayNotesKey(it), null).isNullOrBlank() }
        .toSet()
    val startedDayCount = (1..dayTitles.size)
        .count { it == uiState.activeDay || it in chatCounts || it in daysWithNotes }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp
            )
        ) {
            item {
                JourneyHeader(
                    activeDay = uiState.activeDay,
                    activeDayTitle = dayTitles[uiState.activeDay - 1],
                    startedDayCount = startedDayCount,
                    dayCount = dayTitles.size,
                    onContinue = { onOpenDay(uiState.activeDay) }
                )
            }
            items(dayTitles.size) { index ->
                val day = index + 1
                Column {
                    if (index % DAYS_PER_WEEK == 0) {
                        Text(
                            text = weekTitles[(index / DAYS_PER_WEEK).coerceAtMost(weekTitles.lastIndex)].uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
                        )
                    }
                    JourneyDayRow(
                        day = day,
                        title = dayTitles[index],
                        terms = dayTerms[index],
                        isActive = day == uiState.activeDay,
                        chatCount = chatCounts[day] ?: 0,
                        hasNotes = day in daysWithNotes,
                        onClick = { onOpenDay(day) }
                    )
                }
            }
        }
    }
}

@Composable
private fun JourneyHeader(
    activeDay: Int,
    activeDayTitle: String,
    startedDayCount: Int,
    dayCount: Int,
    onContinue: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_spark),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        HeroCard {
            val contentColor = LocalContentColor.current
            Text(
                text = stringResource(R.string.journey_overline).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = MUTED_ALPHA)
            )
            Text(
                text = stringResource(R.string.day_number, activeDay),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
            Text(text = activeDayTitle, style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(
                progress = { startedDayCount / dayCount.toFloat() },
                color = contentColor,
                trackColor = contentColor.copy(alpha = TRACK_ALPHA),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
            )
            Text(
                text = stringResource(R.string.days_started, startedDayCount, dayCount),
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = MUTED_ALPHA)
            )
            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(
                    containerColor = contentColor,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(stringResource(R.string.continue_day, activeDay))
            }
        }
    }
}

@Composable
private fun JourneyDayRow(
    day: Int,
    title: String,
    terms: String,
    isActive: Boolean,
    chatCount: Int,
    hasNotes: Boolean,
    onClick: () -> Unit
) {
    val isStarted = isActive || chatCount > 0 || hasNotes
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(44.dp)
                .fillMaxHeight()
                .drawBehind {
                    drawLine(
                        color = lineColor,
                        start = Offset(center.x, 0f),
                        end = Offset(center.x, size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                },
            contentAlignment = Alignment.TopCenter
        ) {
            DayBadge(day = day, isActive = isActive, isStarted = isStarted)
        }
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(20.dp),
            color = when {
                isActive -> MaterialTheme.colorScheme.primaryContainer
                isStarted -> MaterialTheme.colorScheme.surfaceContainerHigh
                else -> MaterialTheme.colorScheme.surfaceContainerLow
            },
            border = if (isActive) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isStarted) FontWeight.SemiBold else FontWeight.Normal
                    )
                    Text(
                        text = terms,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isStarted) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            if (isActive) {
                                StatusPill(
                                    text = stringResource(R.string.day_status_active),
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            if (chatCount > 0) {
                                StatusPill(
                                    text = pluralStringResource(R.plurals.day_chat_count, chatCount, chatCount),
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            if (hasNotes) {
                                StatusPill(
                                    text = stringResource(R.string.day_status_notes),
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
                Icon(
                    painter = painterResource(R.drawable.ic_expand_more),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.rotate(-90f)
                )
            }
        }
    }
}

@Composable
private fun DayBadge(day: Int, isActive: Boolean, isStarted: Boolean) {
    val badgeModifier = Modifier
        .size(44.dp)
        .clip(CircleShape)
    Box(
        modifier = when {
            isActive -> badgeModifier.background(accentGradient())
            isStarted -> badgeModifier.background(MaterialTheme.colorScheme.primaryContainer)
            else -> badgeModifier.background(MaterialTheme.colorScheme.surfaceContainerHighest)
        },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = when {
                isActive -> MaterialTheme.colorScheme.onPrimary
                isStarted -> MaterialTheme.colorScheme.onPrimaryContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@Composable
private fun StatusPill(text: String, containerColor: Color, contentColor: Color) {
    Surface(shape = CircleShape, color = containerColor, contentColor = contentColor) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
