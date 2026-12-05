package com.sparky.androidai

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayScreen(
    day: Int,
    onBack: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenTool: (DayTool) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val dayChats = uiState.conversations.filter { it.day == day }
    val settings = rememberChatSettings()
    var notes by rememberSaveable(day) { mutableStateOf(settings.getString(dayNotesKey(day), null).orEmpty()) }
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
                title = { Text(stringResource(R.string.day_number, day)) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HeroCard {
                val contentColor = LocalContentColor.current
                Text(
                    text = stringArrayResource(R.array.day_titles)[day - 1],
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringArrayResource(R.array.day_terms)[day - 1],
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.8f)
                )
                if (day == uiState.activeDay) {
                    Surface(
                        shape = CircleShape,
                        color = contentColor.copy(alpha = 0.2f),
                        contentColor = contentColor,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.active_day),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                } else {
                    Button(
                        onClick = { viewModel.setActiveDay(day) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = contentColor,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(stringResource(R.string.work_on_this_day))
                    }
                }
            }

            val dayTools = DayTool.entries.filter { it.day == day }
            if (dayTools.isNotEmpty()) {
                SectionTitle(text = stringResource(R.string.tools_title))
                dayTools.forEach { tool ->
                    NavigationDrawerItem(
                        label = { Text(stringResource(tool.title)) },
                        icon = { Icon(painter = painterResource(R.drawable.ic_spark), contentDescription = null) },
                        selected = true,
                        onClick = { onOpenTool(tool) }
                    )
                }
            }

            SectionTitle(text = stringResource(R.string.my_notes_title))
            OutlinedTextField(
                value = notes,
                onValueChange = { newNotes ->
                    notes = newNotes
                    settings.edit { putString(dayNotesKey(day), newNotes) }
                },
                placeholder = { Text(stringResource(R.string.notes_placeholder)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            SectionTitle(text = stringResource(R.string.day_chats_title, day))
            if (dayChats.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_chats),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            dayChats.forEach { conversation ->
                NavigationDrawerItem(
                    label = { Text(text = conversation.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    selected = false,
                    onClick = {
                        viewModel.openConversation(conversation.id)
                        onOpenChat()
                    }
                )
            }
            FilledTonalButton(
                onClick = {
                    viewModel.setActiveDay(day)
                    viewModel.startNewChat()
                    onOpenChat()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(painter = painterResource(R.drawable.ic_add), contentDescription = null)
                Text(text = stringResource(R.string.new_chat), modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp)
    )
}
