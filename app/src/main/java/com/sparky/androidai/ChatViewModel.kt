package com.sparky.androidai

import android.app.Application
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import kotlin.time.TimeSource

private const val HISTORY_FILE_NAME = "chat_history.json" //No I18N
private const val TITLE_MAX_LENGTH = 40
private const val USER_ROLE = "user" //No I18N
private const val MODEL_ROLE = "model" //No I18N

data class TokenComparison(
    val language: String,
    val translation: String,
    val promptTokens: Int,
    val translationTokens: Int
)

data class ChatExchange(
    val id: Long,
    val prompt: String,
    val modelName: String,
    val isLoading: Boolean = true,
    val promptTokens: Int? = null,
    val reply: String? = null,
    val comparison: TokenComparison? = null,
    val error: String? = null,
    val timeToFirstTokenMillis: Long? = null,
    val totalMillis: Long? = null
)

data class Conversation(
    val id: String,
    val title: String,
    val updatedAt: Long,
    val exchanges: List<ChatExchange>,
    val day: Int
)

data class ChatUiState(
    val conversations: List<Conversation> = emptyList(),
    val currentConversationId: String? = null,
    val isSending: Boolean = false,
    val activeDay: Int
) {
    val activeDayConversations: List<Conversation>
        get() = conversations.filter { it.day == activeDay }

    val currentExchanges: List<ChatExchange>
        get() = conversations.firstOrNull { it.id == currentConversationId }?.exchanges.orEmpty()
}

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val historyStore = ChatHistoryStore(File(application.filesDir, HISTORY_FILE_NAME))

    private val settings = application.chatSettings()

    private val _uiState = MutableStateFlow(
        ChatUiState(activeDay = settings.getInt(ACTIVE_DAY_KEY, challengeDayOf(System.currentTimeMillis())))
    )
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var replyJob: Job? = null

    init {
        viewModelScope.launch {
            val savedConversations = historyStore.load()
            _uiState.update { state ->
                val currentIds = state.conversations.map { it.id }
                state.copy(
                    conversations = (state.conversations + savedConversations.filter { it.id !in currentIds })
                        .sortedByDescending { it.updatedAt }
                )
            }
        }
    }

    fun startNewChat() {
        _uiState.update { it.copy(currentConversationId = null) }
    }

    fun setActiveDay(day: Int) {
        if (day == _uiState.value.activeDay) return
        _uiState.update { it.copy(activeDay = day, currentConversationId = null) }
        settings.edit { putInt(ACTIVE_DAY_KEY, day) }
    }

    fun openConversation(conversationId: String) {
        val conversation = _uiState.value.conversations.firstOrNull { it.id == conversationId } ?: return
        setActiveDay(conversation.day)
        _uiState.update { it.copy(currentConversationId = conversationId) }
    }

    fun moveConversation(conversationId: String, day: Int) {
        updateConversation(conversationId) { it.copy(day = day) }
        _uiState.update { state ->
            state.copy(currentConversationId = state.currentConversationId.takeIf { it != conversationId })
        }
        saveHistory()
    }

    fun renameConversation(conversationId: String, title: String) {
        if (title.isBlank()) return
        updateConversation(conversationId) { it.copy(title = title.trim()) }
        saveHistory()
    }

    fun deleteConversation(conversationId: String) {
        _uiState.update { state ->
            state.copy(
                conversations = state.conversations.filter { it.id != conversationId },
                currentConversationId = state.currentConversationId.takeIf { it != conversationId }
            )
        }
        saveHistory()
    }

    fun deleteActiveDayConversations() {
        _uiState.update { state ->
            state.copy(
                conversations = state.conversations.filter { it.day != state.activeDay },
                currentConversationId = null
            )
        }
        saveHistory()
    }

    fun send(prompt: String, modelName: String, comparisonLanguage: String?) {
        if (prompt.isBlank() || _uiState.value.isSending) return
        val conversationId = _uiState.value.currentConversationId ?: UUID.randomUUID().toString()
        var exchangeId = 0L
        var earlierExchanges = emptyList<ChatExchange>()
        _uiState.update { state ->
            val conversation = state.conversations.firstOrNull { it.id == conversationId }
                ?: Conversation(conversationId, prompt.trim().take(TITLE_MAX_LENGTH), 0L, emptyList(), state.activeDay)
            exchangeId = (conversation.exchanges.maxOfOrNull { it.id } ?: -1L) + 1
            earlierExchanges = conversation.exchanges
            val updatedConversation = conversation.copy(
                updatedAt = System.currentTimeMillis(),
                exchanges = conversation.exchanges + ChatExchange(exchangeId, prompt, modelName)
            )
            state.copy(
                conversations = listOf(updatedConversation) + state.conversations.filter { it.id != conversationId },
                currentConversationId = conversationId,
                isSending = true
            )
        }
        replyJob = viewModelScope.launch {
            try {
                val model = geminiModel(modelName)
                val promptTokens = model.countTokens(prompt).totalTokens
                updateExchange(conversationId, exchangeId) { it.copy(promptTokens = promptTokens) }
                if (comparisonLanguage != null) {
                    val translation = model.generateContent(
                        "Translate the following text into $comparisonLanguage. " + //No I18N
                            "Reply with only the translation.\n\n$prompt" //No I18N
                    ).text.orEmpty().trim()
                    val comparison = TokenComparison(
                        language = comparisonLanguage,
                        translation = translation,
                        promptTokens = promptTokens,
                        translationTokens = model.countTokens(translation).totalTokens
                    )
                    updateExchange(conversationId, exchangeId) { it.copy(comparison = comparison) }
                }
                val requestStart = TimeSource.Monotonic.markNow()
                var reply = ""
                model.startChat(chatHistory(earlierExchanges)).sendMessageStream(prompt).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isEmpty()) return@collect
                    val elapsedMillis = requestStart.elapsedNow().inWholeMilliseconds
                    reply += chunkText
                    updateExchange(conversationId, exchangeId) {
                        it.copy(
                            reply = reply,
                            timeToFirstTokenMillis = it.timeToFirstTokenMillis ?: elapsedMillis
                        )
                    }
                }
                val totalMillis = requestStart.elapsedNow().inWholeMilliseconds
                updateExchange(conversationId, exchangeId) { it.copy(totalMillis = totalMillis) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateExchange(conversationId, exchangeId) { it.copy(error = e.message ?: e.toString()) }
            } finally {
                updateExchange(conversationId, exchangeId) { it.copy(isLoading = false) }
                _uiState.update { it.copy(isSending = false) }
                saveHistory()
            }
        }
    }

    fun stopReply() {
        replyJob?.cancel()
    }

    private fun chatHistory(exchanges: List<ChatExchange>): List<Content> =
        exchanges.filter { !it.reply.isNullOrEmpty() }.flatMap { exchange ->
            listOf(
                content(role = USER_ROLE) { text(exchange.prompt) },
                content(role = MODEL_ROLE) { text(exchange.reply.orEmpty()) }
            )
        }

    private fun updateExchange(
        conversationId: String,
        exchangeId: Long,
        transform: (ChatExchange) -> ChatExchange
    ) {
        updateConversation(conversationId) { conversation ->
            conversation.copy(
                exchanges = conversation.exchanges.map { if (it.id == exchangeId) transform(it) else it }
            )
        }
    }

    private fun updateConversation(conversationId: String, transform: (Conversation) -> Conversation) {
        _uiState.update { state ->
            state.copy(
                conversations = state.conversations.map { if (it.id == conversationId) transform(it) else it }
            )
        }
    }

    private fun saveHistory() {
        viewModelScope.launch {
            historyStore.save(_uiState.value.conversations)
        }
    }
}
