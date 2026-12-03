package com.sparky.androidai

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt

private const val REMOVED_WORD_ALPHA = 0.38f
private const val REMOVED_BAR_ALPHA = 0.2f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SamplingPlaygroundScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SamplingPlaygroundViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    BackHandler(onBack = onBack)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                title = { Text(stringResource(R.string.sampling_playground)) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                samplingScenarios.forEachIndexed { index, scenario ->
                    FilterChip(
                        selected = index == uiState.scenarioIndex,
                        onClick = { viewModel.selectScenario(index) },
                        label = { Text(stringResource(scenario.name)) }
                    )
                }
            }
            HeroCard {
                Text(
                    text = buildAnnotatedString {
                        append(stringResource(uiState.scenario.sentence))
                        append(' ')
                        withStyle(
                            SpanStyle(fontWeight = FontWeight.ExtraBold, textDecoration = TextDecoration.Underline)
                        ) {
                            append(uiState.mostPickedWord ?: stringResource(R.string.sentence_blank))
                        }
                    },
                    style = MaterialTheme.typography.titleLarge
                )
                uiState.scenario.hint?.let { hint ->
                    Text(
                        text = stringResource(hint),
                        style = MaterialTheme.typography.labelLarge,
                        color = LocalContentColor.current.copy(alpha = 0.8f)
                    )
                }
            }
            Column {
                SamplingSlider(
                    label = stringResource(R.string.temperature_value, uiState.temperature),
                    value = uiState.temperature.toFloat(),
                    valueRange = 0.1f..2f,
                    steps = 18,
                    onValueChange = { viewModel.setTemperature(it.toDouble()) }
                )
                SamplingSlider(
                    label = stringResource(R.string.top_k_value, uiState.topK),
                    value = uiState.topK.toFloat(),
                    valueRange = 1f..uiState.scenario.scores.size.toFloat(),
                    steps = uiState.scenario.scores.size - 2,
                    onValueChange = { viewModel.setTopK(it.roundToInt()) }
                )
                SamplingSlider(
                    label = stringResource(R.string.top_p_value, uiState.topP),
                    value = uiState.topP.toFloat(),
                    valueRange = 0.1f..1f,
                    steps = 8,
                    onValueChange = { viewModel.setTopP(it.toDouble()) }
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.words.forEach { wordChance ->
                    WordChanceRow(
                        wordChance = wordChance,
                        pickCount = uiState.pickCounts[wordChance.word] ?: 0,
                        hasPicks = uiState.pickCounts.isNotEmpty()
                    )
                }
            }
            Button(onClick = viewModel::pickWords, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.pick_words, PICKS_PER_RUN))
            }
            if (uiState.picks.isNotEmpty()) {
                PickResults(
                    picks = uiState.picks,
                    differentWordCount = uiState.pickCounts.size,
                    correctWord = uiState.scenario.correctWord
                )
            }
            Text(
                text = stringResource(R.string.sampling_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PickResults(picks: List<String>, differentWordCount: Int, correctWord: String?) {
    val correctCount = picks.count { it == correctWord }
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (correctWord != null) {
                    stringResource(R.string.correct_picks, correctCount, picks.size)
                } else {
                    pluralStringResource(R.plurals.pick_summary, differentWordCount, picks.size, differentWordCount)
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (correctWord != null && correctCount < picks.size) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                picks.forEach { word ->
                    val isWrong = correctWord != null && word != correctWord
                    Surface(
                        shape = CircleShape,
                        color = if (isWrong) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (isWrong) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            text = word,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SamplingSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Slider(value = value, onValueChange = onValueChange, valueRange = valueRange, steps = steps)
    }
}

@Composable
private fun WordChanceRow(wordChance: WordChance, pickCount: Int, hasPicks: Boolean) {
    val textColor = MaterialTheme.colorScheme.onSurface
        .copy(alpha = if (wordChance.isKept) 1f else REMOVED_WORD_ALPHA)
    val barColor =
        if (wordChance.isKept) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurface.copy(alpha = REMOVED_BAR_ALPHA)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = wordChance.word,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
            modifier = Modifier.width(88.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(wordChance.probability.toFloat())
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
        Text(
            text = stringResource(R.string.percent_value, (wordChance.probability * 100).roundToInt()),
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            textAlign = TextAlign.End,
            modifier = Modifier.width(44.dp)
        )
        if (hasPicks) {
            Text(
                text = stringResource(R.string.pick_count, pickCount),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (pickCount > 0) MaterialTheme.colorScheme.tertiary else textColor,
                textAlign = TextAlign.End,
                modifier = Modifier.width(36.dp)
            )
        }
    }
}
