package com.sparky.androidai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.ai.type.GenerateContentResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val QUESTION_COUNT = 5
private const val DEFAULT_LEVEL_INDEX = 1
private const val START_MESSAGE = "I'm ready. Ask question 1." //No I18N

sealed interface InterviewStep {
    data object Setup : InterviewStep
    data object Questions : InterviewStep
    data object Results : InterviewStep
}

data class InterviewMessage(val text: String, val isFromInterviewer: Boolean)

data class ScorecardResult(val reply: String, val inputTokens: Int) {
    val scorecard: Scorecard
        get() = parseScorecard(reply)
}

data class InterviewUiState(
    val step: InterviewStep = InterviewStep.Setup,
    val topicIndex: Int = 0,
    val levelIndex: Int = DEFAULT_LEVEL_INDEX,
    val messages: List<InterviewMessage> = emptyList(),
    val answerDraft: String = "",
    val questionNumber: Int = 1,
    val isWaiting: Boolean = false,
    val error: String? = null,
    val requestInputTokens: List<Int> = emptyList(),
    val totalUsage: Usage = Usage(),
    val fullMemoryResult: ScorecardResult? = null,
    val lastTurnsResult: ScorecardResult? = null
)

class InterviewViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(InterviewUiState())
    val uiState: StateFlow<InterviewUiState> = _uiState.asStateFlow()

    private var interview: Interview? = null
    private var failedRequest: (() -> Unit)? = null

    fun selectTopic(topicIndex: Int) {
        _uiState.update { it.copy(topicIndex = topicIndex) }
    }

    fun selectLevel(levelIndex: Int) {
        _uiState.update { it.copy(levelIndex = levelIndex) }
    }

    fun setAnswerDraft(answerDraft: String) {
        _uiState.update { it.copy(answerDraft = answerDraft) }
    }

    fun start(topic: String, level: String) {
        interview = Interview(modelFor(topic, level))
        _uiState.update {
            InterviewUiState(step = InterviewStep.Questions, topicIndex = it.topicIndex, levelIndex = it.levelIndex)
        }
        askFirstQuestion()
    }

    fun submit() {
        val state = _uiState.value
        val answer = state.answerDraft.trim()
        if (answer.isEmpty() || state.isWaiting) return
        val message = "Answer ${state.questionNumber} of $QUESTION_COUNT: $answer" //No I18N
        _uiState.update {
            it.copy(messages = it.messages + InterviewMessage(answer, isFromInterviewer = false), answerDraft = "")
        }
        request(
            retry = ::submit,
            onFailure = { _uiState.update { it.copy(messages = it.messages.dropLast(1), answerDraft = answer) } }
        ) { interview ->
            if (state.questionNumber < QUESTION_COUNT) {
                val reply = interview.ask(message, Memory.FULL)
                record(reply)
                interview.remember(message, reply)
                _uiState.update {
                    it.copy(
                        messages = it.messages + InterviewMessage(reply.text.orEmpty(), isFromInterviewer = true),
                        questionNumber = it.questionNumber + 1
                    )
                }
            } else {
                val fullMemoryReply = interview.ask(message, Memory.FULL)
                record(fullMemoryReply)
                val lastTurnsReply = interview.ask(message, Memory.LAST_3)
                record(lastTurnsReply)
                _uiState.update {
                    it.copy(
                        step = InterviewStep.Results,
                        fullMemoryResult = fullMemoryReply.toScorecardResult(),
                        lastTurnsResult = lastTurnsReply.toScorecardResult()
                    )
                }
            }
        }
    }

    fun retry() {
        failedRequest?.invoke()
    }

    fun startNewInterview() {
        interview = null
        _uiState.update { InterviewUiState(topicIndex = it.topicIndex, levelIndex = it.levelIndex) }
    }

    private fun askFirstQuestion() {
        request(retry = ::askFirstQuestion) { interview ->
            val reply = interview.ask(START_MESSAGE, Memory.FULL)
            record(reply)
            interview.remember(START_MESSAGE, reply)
            _uiState.update {
                it.copy(messages = it.messages + InterviewMessage(reply.text.orEmpty(), isFromInterviewer = true))
            }
        }
    }

    private fun request(retry: () -> Unit, onFailure: () -> Unit = {}, block: suspend (Interview) -> Unit) {
        val currentInterview = interview ?: return
        failedRequest = null
        _uiState.update { it.copy(isWaiting = true, error = null) }
        viewModelScope.launch {
            try {
                block(currentInterview)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onFailure()
                failedRequest = retry
                _uiState.update { it.copy(error = e.message ?: e.toString()) }
            } finally {
                _uiState.update { it.copy(isWaiting = false) }
            }
        }
    }

    private fun record(reply: GenerateContentResponse) {
        val usage = reply.usage()
        _uiState.update {
            it.copy(
                requestInputTokens = it.requestInputTokens + usage.input,
                totalUsage = it.totalUsage + usage
            )
        }
    }

    private fun GenerateContentResponse.toScorecardResult() =
        ScorecardResult(reply = text.orEmpty(), inputTokens = usage().input)
}
