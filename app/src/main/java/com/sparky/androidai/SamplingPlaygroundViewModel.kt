package com.sparky.androidai

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

const val PICKS_PER_RUN = 20

data class WordChance(val word: String, val probability: Double, val isKept: Boolean)

data class SamplingUiState(
    val scenarioIndex: Int = 0,
    val temperature: Double = 1.0,
    val topK: Int = samplingScenarios.first().scores.size,
    val topP: Double = 1.0,
    val picks: List<String> = emptyList()
) {
    val scenario: SamplingScenario
        get() = samplingScenarios[scenarioIndex]

    val words: List<WordChance>
        get() {
            val ranked = probabilities(scenario.scores, temperature)
            val keptWords = shortlist(ranked, topK, topP).map { it.first }
            return ranked.map { (word, probability) -> WordChance(word, probability, word in keptWords) }
        }

    val pickCounts: Map<String, Int>
        get() = picks.groupingBy { it }.eachCount()

    val mostPickedWord: String?
        get() = pickCounts.maxByOrNull { it.value }?.key
}

class SamplingPlaygroundViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SamplingUiState())
    val uiState: StateFlow<SamplingUiState> = _uiState.asStateFlow()

    fun selectScenario(scenarioIndex: Int) {
        _uiState.update { it.copy(scenarioIndex = scenarioIndex, picks = emptyList()) }
    }

    fun setTemperature(temperature: Double) {
        _uiState.update { it.copy(temperature = temperature, picks = emptyList()) }
    }

    fun setTopK(topK: Int) {
        _uiState.update { it.copy(topK = topK, picks = emptyList()) }
    }

    fun setTopP(topP: Double) {
        _uiState.update { it.copy(topP = topP, picks = emptyList()) }
    }

    fun pickWords() {
        _uiState.update { state ->
            val kept = shortlist(probabilities(state.scenario.scores, state.temperature), state.topK, state.topP)
            state.copy(picks = List(PICKS_PER_RUN) { pick(kept) })
        }
    }
}
