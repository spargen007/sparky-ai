package com.sparky.androidai

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onOpenJourney: () -> Unit,
    onOpenDay: (day: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val modelNames = stringArrayResource(R.array.gemini_models).toList()
    val settings = rememberChatSettings()
    var selectedModelIndex by rememberSaveable {
        mutableIntStateOf(modelNames.indexOf(settings.getString(LAST_MODEL_KEY, null)).coerceAtLeast(0))
    }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    BackHandler(enabled = drawerState.isClosed) { onOpenDay(uiState.activeDay) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        modifier = modifier,
        drawerContent = {
            ModalDrawerSheet {
                ChatHistoryDrawer(
                    conversations = uiState.activeDayConversations,
                    currentConversationId = uiState.currentConversationId,
                    onNewChat = {
                        viewModel.startNewChat()
                        coroutineScope.launch { drawerState.close() }
                    },
                    onOpen = { conversationId ->
                        viewModel.openConversation(conversationId)
                        coroutineScope.launch { drawerState.close() }
                    },
                    onRename = viewModel::renameConversation,
                    onDelete = viewModel::deleteConversation,
                    onDeleteAll = viewModel::deleteActiveDayConversations,
                    onMove = viewModel::moveConversation,
                    onOpenJourney = onOpenJourney,
                    activeDay = uiState.activeDay
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { onOpenDay(uiState.activeDay) }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    },
                    title = {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(
                                    R.string.day_with_title,
                                    uiState.activeDay,
                                    stringArrayResource(R.array.day_titles)[uiState.activeDay - 1]
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            OptionChip(
                                text = modelNames[selectedModelIndex],
                                options = modelNames,
                                onSelected = { index ->
                                    selectedModelIndex = index
                                    settings.edit { putString(LAST_MODEL_KEY, modelNames[index]) }
                                },
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_menu),
                                contentDescription = stringResource(R.string.open_chat_history)
                            )
                        }
                        IconButton(onClick = viewModel::startNewChat) {
                            Icon(
                                painter = painterResource(R.drawable.ic_add),
                                contentDescription = stringResource(R.string.new_chat)
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
            ) {
                key(uiState.currentConversationId) {
                    ChatMessages(exchanges = uiState.currentExchanges, modifier = Modifier.weight(1f))
                }
                ChatComposer(
                    isSending = uiState.isSending,
                    onSend = { prompt, comparisonLanguage ->
                        viewModel.send(prompt, modelNames[selectedModelIndex], comparisonLanguage)
                    },
                    onStop = viewModel::stopReply,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                )
            }
        }
    }
}
