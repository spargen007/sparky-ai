package com.sparky.androidai

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun ChatHistoryDrawer(
    conversations: List<Conversation>,
    currentConversationId: String?,
    onNewChat: () -> Unit,
    onOpen: (conversationId: String) -> Unit,
    onRename: (conversationId: String, title: String) -> Unit,
    onDelete: (conversationId: String) -> Unit,
    onDeleteAll: () -> Unit,
    onMove: (conversationId: String, day: Int) -> Unit,
    onOpenJourney: () -> Unit,
    activeDay: Int,
    modifier: Modifier = Modifier
) {
    var conversationToRename by remember { mutableStateOf<Conversation?>(null) }
    var conversationToDelete by remember { mutableStateOf<Conversation?>(null) }
    var conversationToMove by remember { mutableStateOf<Conversation?>(null) }
    var isDeleteAllDialogVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier.padding(12.dp)) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 12.dp)
        )
        FilledTonalButton(onClick = onNewChat, modifier = Modifier.fillMaxWidth()) {
            Icon(painter = painterResource(R.drawable.ic_add), contentDescription = null)
            Text(text = stringResource(R.string.new_chat), modifier = Modifier.padding(start = 8.dp))
        }
        NavigationDrawerItem(
            label = { Text(stringResource(R.string.journey)) },
            icon = { Icon(painter = painterResource(R.drawable.ic_spark), contentDescription = null) },
            selected = false,
            onClick = onOpenJourney,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = stringResource(R.string.day_chats_title, activeDay),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp, top = 20.dp, bottom = 8.dp)
        )
        if (conversations.isEmpty()) {
            Text(
                text = stringResource(R.string.no_chats),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(conversations, key = { it.id }) { conversation ->
                    NavigationDrawerItem(
                        label = {
                            Text(text = conversation.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        },
                        selected = conversation.id == currentConversationId,
                        onClick = { onOpen(conversation.id) },
                        badge = {
                            ConversationOptionsMenu(
                                onRename = { conversationToRename = conversation },
                                onMove = { conversationToMove = conversation },
                                onDelete = { conversationToDelete = conversation }
                            )
                        }
                    )
                }
            }
            TextButton(onClick = { isDeleteAllDialogVisible = true }) {
                Text(text = stringResource(R.string.clear_all_chats), color = MaterialTheme.colorScheme.error)
            }
        }
    }

    conversationToRename?.let { conversation ->
        RenameChatDialog(
            currentTitle = conversation.title,
            onConfirm = { title ->
                onRename(conversation.id, title)
                conversationToRename = null
            },
            onDismiss = { conversationToRename = null }
        )
    }
    conversationToMove?.let { conversation ->
        MoveToDayDialog(
            onConfirm = { day ->
                onMove(conversation.id, day)
                conversationToMove = null
            },
            onDismiss = { conversationToMove = null }
        )
    }
    conversationToDelete?.let { conversation ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_chat_title),
            message = stringResource(R.string.delete_chat_message, conversation.title),
            onConfirm = {
                onDelete(conversation.id)
                conversationToDelete = null
            },
            onDismiss = { conversationToDelete = null }
        )
    }
    if (isDeleteAllDialogVisible) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.clear_all_chats_title),
            message = stringResource(R.string.clear_all_chats_message, conversations.size),
            onConfirm = {
                onDeleteAll()
                isDeleteAllDialogVisible = false
            },
            onDismiss = { isDeleteAllDialogVisible = false }
        )
    }
}

@Composable
private fun ConversationOptionsMenu(onRename: () -> Unit, onMove: () -> Unit, onDelete: () -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { isExpanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_more_vert),
                contentDescription = stringResource(R.string.chat_options)
            )
        }
        DropdownMenu(expanded = isExpanded, onDismissRequest = { isExpanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.rename)) },
                onClick = {
                    isExpanded = false
                    onRename()
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.move_to_day)) },
                onClick = {
                    isExpanded = false
                    onMove()
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) },
                onClick = {
                    isExpanded = false
                    onDelete()
                }
            )
        }
    }
}

@Composable
private fun RenameChatDialog(currentTitle: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf(currentTitle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.rename_chat_title)) },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.chat_title_label)) },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(title) }, enabled = title.isNotBlank()) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Composable
private fun MoveToDayDialog(onConfirm: (day: Int) -> Unit, onDismiss: () -> Unit) {
    val dayTitles = stringArrayResource(R.array.day_titles)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.move_to_day)) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                items(dayTitles.size) { index ->
                    TextButton(onClick = { onConfirm(index + 1) }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.day_with_title, index + 1, dayTitles[index]),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Composable
private fun ConfirmDeleteDialog(title: String, message: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}
