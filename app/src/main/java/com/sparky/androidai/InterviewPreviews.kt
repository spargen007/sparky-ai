package com.sparky.androidai

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Light", showBackground = true) //No I18N
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES) //No I18N
private annotation class LightAndDarkPreview

private val previewTopics = listOf("Compose", "Coroutines", "Architecture", "Performance", "Testing") //No I18N
private val previewLevels = listOf("Junior", "Mid", "Senior") //No I18N

private val previewState = InterviewUiState(
    step = InterviewStep.Questions,
    messages = listOf(
        InterviewMessage("What does remember do in Compose?", isFromInterviewer = true), //No I18N
        InterviewMessage("It keeps a value across recompositions.", isFromInterviewer = false), //No I18N
        InterviewMessage("Good. When is the value lost?", isFromInterviewer = true), //No I18N
        InterviewMessage("When the composable leaves the composition.", isFromInterviewer = false), //No I18N
        InterviewMessage("How do you keep it across rotation?", isFromInterviewer = true) //No I18N
    ),
    answerDraft = "I use rememberSaveable.", //No I18N
    questionNumber = 3,
    isWaiting = true,
    requestInputTokens = listOf(180, 260, 340),
    totalUsage = Usage(input = 780, output = 460),
    fullMemoryResult = ScorecardResult(
        reply = "Score: 7/10\nStrongest: Answer 1, clear on remember\n" + //No I18N
            "Weakest: Answer 4, vague on side effects\nStudy next: LaunchedEffect keys", //No I18N
        inputTokens = 1240
    ),
    lastTurnsResult = ScorecardResult(
        reply = "Score: 5/10\nStrongest: Answer 3, good detail\n" + //No I18N
            "Weakest: Answers 1 and 2 are missing\nStudy next: State hoisting", //No I18N
        inputTokens = 610
    )
)

@LightAndDarkPreview
@Composable
private fun InterviewSetupPreview() {
    InterviewTheme {
        InterviewSetupScreen(
            topics = previewTopics,
            levels = previewLevels,
            topicIndex = 0,
            levelIndex = 1,
            onTopicSelected = {},
            onLevelSelected = {},
            onStart = {},
            onBack = {}
        )
    }
}

@LightAndDarkPreview
@Composable
private fun InterviewChatPreview() {
    InterviewTheme {
        InterviewChatScreen(state = previewState, onAnswerChange = {}, onSend = {}, onRetry = {}, onBack = {})
    }
}

@LightAndDarkPreview
@Composable
private fun InterviewScorecardPreview() {
    InterviewTheme {
        InterviewScorecardScreen(
            state = previewState,
            interviewName = "Compose · Mid", //No I18N
            onNewInterview = {},
            onBack = {}
        )
    }
}
