package com.sparky.androidai

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val CODE_MAX_LINES = 6
private const val LOW_SCORE_MAX = 4
private const val MEDIUM_SCORE_MAX = 7
private const val SCORE_COUNT_UP_MILLIS = 900

private val CardTop = Color(0xFF1D1830)
private val CardBottom = Color(0xFF0E0C16)
private val CodeBackground = Color(0xFF08070D)
private val CardText = Color(0xFFF4F2FA)
private val CardMutedText = Color(0xFFA9A4BF)
private val CardAccent = Color(0xFFFFC857)
private val LowScore = Color(0xFFFF5A5F)
private val MediumScore = Color(0xFFFFB300)
private val HighScore = Color(0xFF3DDC84)

@Composable
fun RoastCard(code: String, reply: String, isRoasting: Boolean, modifier: Modifier = Modifier) {
    val result = parseRoast(reply)
    val showsParts = result.roast != null && (isRoasting || result.isComplete)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(CardTop, CardBottom)))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_spark),
                contentDescription = null,
                tint = CardAccent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.roast_my_code).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = CardAccent
            )
        }
        CodeBlock(code = code, maxLines = CODE_MAX_LINES)
        if (showsParts) {
            Text(
                text = result.roast.orEmpty(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = CardText
            )
            result.fix?.let { fix ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.fix_label).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = HighScore
                    )
                    CodeBlock(code = fix, maxLines = Int.MAX_VALUE)
                }
            }
            result.score?.let { score -> ScoreCounter(score = score) }
        } else {
            Text(text = reply, style = MaterialTheme.typography.bodyLarge, color = CardText)
        }
        Text(
            text = stringResource(R.string.roast_card_footer),
            style = MaterialTheme.typography.labelSmall,
            color = CardMutedText
        )
    }
}

@Composable
private fun CodeBlock(code: String, maxLines: Int) {
    Text(
        text = code,
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        color = CardMutedText,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CodeBackground)
            .padding(12.dp)
    )
}

@Composable
private fun ScoreCounter(score: Int) {
    var targetScore by remember(score) { mutableIntStateOf(0) }
    LaunchedEffect(score) { targetScore = score }
    val shownScore by animateIntAsState(targetValue = targetScore, animationSpec = tween(SCORE_COUNT_UP_MILLIS))
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = shownScore.toString(),
            fontSize = 88.sp,
            lineHeight = 88.sp,
            fontWeight = FontWeight.Black,
            color = when {
                score <= LOW_SCORE_MAX -> LowScore
                score <= MEDIUM_SCORE_MAX -> MediumScore
                else -> HighScore
            }
        )
        Text(
            text = stringResource(R.string.score_out_of),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = CardMutedText,
            modifier = Modifier.padding(start = 4.dp, bottom = 14.dp)
        )
    }
}
