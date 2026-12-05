package com.sparky.androidai

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private const val SCORE_COUNT_UP_MILLIS = 900

@Composable
fun InterviewScorecardScreen(
    state: InterviewUiState,
    interviewName: String,
    onNewInterview: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fullMemoryResult = state.fullMemoryResult ?: return
    val lastTurnsResult = state.lastTurnsResult ?: return
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scorecardLayer = rememberGraphicsLayer()
    val shareTitle = stringResource(R.string.share)

    Scaffold(modifier = modifier.fillMaxSize(), containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.back)
                )
            }
            Column(
                modifier = Modifier
                    .drawWithContent {
                        scorecardLayer.record { this@drawWithContent.drawContent() }
                        drawLayer(scorecardLayer)
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = interviewName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ScorecardDetails(result = fullMemoryResult, showsBigScore = true)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MemoryColumn(
                        title = stringResource(R.string.full_memory),
                        result = fullMemoryResult,
                        scoreColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MemoryColumn(
                        title = stringResource(R.string.last_three_turns),
                        result = lastTurnsResult,
                        scoreColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = stringResource(R.string.interview_card_footer),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = stringResource(R.string.last_three_turns_scorecard),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 12.dp)
            )
            ScorecardDetails(result = lastTurnsResult, showsBigScore = false)
            Row(
                modifier = Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            shareCardImage(context, scorecardLayer.toImageBitmap().asAndroidBitmap(), shareTitle)
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Icon(painter = painterResource(R.drawable.ic_share), contentDescription = null)
                    Text(
                        text = shareTitle,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                OutlinedButton(
                    onClick = onNewInterview,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text(text = stringResource(R.string.new_interview), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun ScorecardDetails(result: ScorecardResult, showsBigScore: Boolean) {
    val scorecard = result.scorecard
    if (!scorecard.isComplete) {
        NotebookCard(modifier = Modifier.fillMaxWidth()) {
            Text(text = result.reply, style = MaterialTheme.typography.bodyLarge)
        }
        return
    }
    if (showsBigScore) {
        BigScore(score = scorecard.score ?: 0)
    }
    FindingCard(
        title = stringResource(R.string.strongest_answer),
        text = scorecard.strongest.orEmpty(),
        titleColor = MaterialTheme.colorScheme.primary
    )
    FindingCard(
        title = stringResource(R.string.weakest_answer),
        text = scorecard.weakest.orEmpty(),
        titleColor = MaterialTheme.colorScheme.tertiary
    )
    FindingCard(
        title = stringResource(R.string.study_next),
        text = scorecard.studyNext.orEmpty(),
        titleColor = MaterialTheme.colorScheme.secondary
    )
}

@Composable
private fun BigScore(score: Int) {
    var targetScore by remember(score) { mutableIntStateOf(0) }
    LaunchedEffect(score) { targetScore = score }
    val shownScore by animateIntAsState(targetValue = targetScore, animationSpec = tween(SCORE_COUNT_UP_MILLIS))
    Text(
        text = stringResource(R.string.score_value, shownScore),
        fontSize = 96.sp,
        lineHeight = 100.sp,
        fontWeight = FontWeight.Black,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun FindingCard(title: String, text: String, titleColor: Color) {
    NotebookCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = titleColor
        )
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun MemoryColumn(title: String, result: ScorecardResult, scoreColor: Color, modifier: Modifier = Modifier) {
    val score = result.scorecard.score
    NotebookCard(modifier = modifier) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            text = if (score != null) stringResource(R.string.score_value, score)
            else stringResource(R.string.score_missing),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Black,
            color = scoreColor
        )
        Text(
            text = stringResource(R.string.input_tokens, result.inputTokens),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
