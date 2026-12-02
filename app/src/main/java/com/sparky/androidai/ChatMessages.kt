package com.sparky.androidai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun ChatMessages(exchanges: List<ChatExchange>, modifier: Modifier = Modifier) {
    if (exchanges.isEmpty()) {
        EmptyChat(modifier = modifier)
        return
    }
    val listState = rememberLazyListState()
    LaunchedEffect(exchanges.size) {
        listState.animateScrollToItem(exchanges.lastIndex)
    }
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        items(exchanges, key = { it.id }) { exchange ->
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                UserBubble(prompt = exchange.prompt)
                AssistantMessage(exchange = exchange)
            }
        }
    }
}

@Composable
private fun EmptyChat(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_spark),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = stringResource(R.string.empty_chat_title),
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}

@Composable
private fun UserBubble(prompt: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(text = prompt, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
        }
    }
}

@Composable
private fun AssistantMessage(exchange: ChatExchange) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(
            painter = painterResource(R.drawable.ic_spark),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = exchange.modelName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val comparison = exchange.comparison
            if (comparison != null) {
                TokenComparisonCard(comparison = comparison)
            } else {
                exchange.promptTokens?.let { tokens ->
                    Text(
                        text = stringResource(R.string.prompt_tokens, tokens),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            exchange.reply?.let { reply ->
                Text(text = reply, style = MaterialTheme.typography.bodyLarge)
            }
            exchange.timeToFirstTokenMillis?.let { timeToFirstTokenMillis ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimingChip(
                        label = stringResource(R.string.time_to_first_token_label),
                        value = stringResource(R.string.millis_value, timeToFirstTokenMillis),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    exchange.totalMillis?.let { totalMillis ->
                        TimingChip(
                            label = stringResource(R.string.total_time_label),
                            value = stringResource(R.string.seconds_value, totalMillis / 1000f),
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
            if (exchange.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            }
            exchange.error?.let { error ->
                Text(
                    text = stringResource(R.string.error_message, error),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun TimingChip(label: String, value: String, containerColor: Color, contentColor: Color) {
    Surface(shape = CircleShape, color = containerColor, contentColor = contentColor) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TokenComparisonCard(comparison: TokenComparison) {
    val promptName = stringResource(R.string.prompt_name)
    val largerCount = max(comparison.promptTokens, comparison.translationTokens).coerceAtLeast(1)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_spark),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.token_comparison_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TokenCountTile(
                    name = promptName,
                    tokens = comparison.promptTokens,
                    shareOfLarger = comparison.promptTokens / largerCount.toFloat(),
                    isHeavier = comparison.promptTokens > comparison.translationTokens,
                    modifier = Modifier.weight(1f)
                )
                TokenCountTile(
                    name = comparison.language,
                    tokens = comparison.translationTokens,
                    shareOfLarger = comparison.translationTokens / largerCount.toFloat(),
                    isHeavier = comparison.translationTokens > comparison.promptTokens,
                    modifier = Modifier.weight(1f)
                )
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                Text(
                    text = comparisonVerdict(comparison, promptName),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
            Text(
                text = comparison.translation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun TokenCountTile(
    name: String,
    tokens: Int,
    shareOfLarger: Float,
    isHeavier: Boolean,
    modifier: Modifier = Modifier
) {
    val barColor =
        if (isHeavier) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = tokens.toString(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.tokens_unit),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(shareOfLarger)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(barColor)
                )
            }
        }
    }
}

@Composable
private fun comparisonVerdict(comparison: TokenComparison, promptName: String): String {
    val difference = abs(comparison.translationTokens - comparison.promptTokens)
    val smaller = min(comparison.translationTokens, comparison.promptTokens)
    if (difference == 0 || smaller == 0) return stringResource(R.string.same_token_count)
    val heavierName =
        if (comparison.translationTokens > comparison.promptTokens) comparison.language else promptName
    val percentMore = (difference * 100f / smaller).roundToInt()
    return stringResource(R.string.more_tokens_verdict, heavierName, difference, percentMore)
}
