package com.sparky.androidai

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MockInterviewerScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InterviewViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val topics = stringArrayResource(R.array.interview_topics).toList()
    val levels = stringArrayResource(R.array.interview_levels).toList()
    BackHandler(onBack = onBack)

    InterviewTheme {
        when (uiState.step) {
            InterviewStep.Setup -> InterviewSetupScreen(
                topics = topics,
                levels = levels,
                topicIndex = uiState.topicIndex,
                levelIndex = uiState.levelIndex,
                onTopicSelected = viewModel::selectTopic,
                onLevelSelected = viewModel::selectLevel,
                onStart = { viewModel.start(topics[uiState.topicIndex], levels[uiState.levelIndex]) },
                onBack = onBack,
                modifier = modifier
            )
            InterviewStep.Questions -> InterviewChatScreen(
                state = uiState,
                onAnswerChange = viewModel::setAnswerDraft,
                onSend = viewModel::submit,
                onRetry = viewModel::retry,
                onBack = onBack,
                modifier = modifier
            )
            InterviewStep.Results -> InterviewScorecardScreen(
                state = uiState,
                interviewName = stringResource(
                    R.string.interview_name,
                    topics[uiState.topicIndex],
                    levels[uiState.levelIndex]
                ),
                onNewInterview = viewModel::startNewInterview,
                onBack = onBack,
                modifier = modifier
            )
        }
    }
}
