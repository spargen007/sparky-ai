package com.sparky.androidai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File

private const val ID = "id" //No I18N
private const val TITLE = "title" //No I18N
private const val UPDATED_AT = "updatedAt" //No I18N
private const val EXCHANGES = "exchanges" //No I18N
private const val PROMPT = "prompt" //No I18N
private const val MODEL_NAME = "modelName" //No I18N
private const val PROMPT_TOKENS = "promptTokens" //No I18N
private const val REPLY = "reply" //No I18N
private const val ERROR = "error" //No I18N
private const val COMPARISON = "comparison" //No I18N
private const val LANGUAGE = "language" //No I18N
private const val TRANSLATION = "translation" //No I18N
private const val TRANSLATION_TOKENS = "translationTokens" //No I18N
private const val TIME_TO_FIRST_TOKEN_MILLIS = "timeToFirstTokenMillis" //No I18N
private const val TOTAL_MILLIS = "totalMillis" //No I18N
private const val DAY = "day" //No I18N

class ChatHistoryStore(private val file: File) {

    private val fileLock = Mutex()

    suspend fun load(): List<Conversation> = withContext(Dispatchers.IO) {
        fileLock.withLock {
            if (!file.exists()) return@withLock emptyList()
            try {
                val conversations = JSONArray(file.readText())
                List(conversations.length()) { conversations.getJSONObject(it).toConversation() }
            } catch (e: JSONException) {
                emptyList()
            }
        }
    }

    suspend fun save(conversations: List<Conversation>) = withContext(Dispatchers.IO) {
        fileLock.withLock {
            file.writeText(JSONArray(conversations.map { it.toJson() }).toString())
        }
    }

    private fun Conversation.toJson() = JSONObject()
        .put(ID, id)
        .put(TITLE, title)
        .put(UPDATED_AT, updatedAt)
        .put(DAY, day)
        .put(EXCHANGES, JSONArray(exchanges.map { it.toJson() }))

    private fun ChatExchange.toJson() = JSONObject()
        .put(ID, id)
        .put(PROMPT, prompt)
        .put(MODEL_NAME, modelName)
        .putOpt(PROMPT_TOKENS, promptTokens)
        .putOpt(REPLY, reply)
        .putOpt(ERROR, error)
        .putOpt(COMPARISON, comparison?.toJson())
        .putOpt(TIME_TO_FIRST_TOKEN_MILLIS, timeToFirstTokenMillis)
        .putOpt(TOTAL_MILLIS, totalMillis)

    private fun TokenComparison.toJson() = JSONObject()
        .put(LANGUAGE, language)
        .put(TRANSLATION, translation)
        .put(PROMPT_TOKENS, promptTokens)
        .put(TRANSLATION_TOKENS, translationTokens)

    private fun JSONObject.toConversation(): Conversation {
        val exchanges = getJSONArray(EXCHANGES)
        return Conversation(
            id = getString(ID),
            title = getString(TITLE),
            updatedAt = getLong(UPDATED_AT),
            exchanges = List(exchanges.length()) { exchanges.getJSONObject(it).toExchange() },
            day = if (has(DAY)) getInt(DAY) else challengeDayOf(getLong(UPDATED_AT))
        )
    }

    private fun JSONObject.toExchange() = ChatExchange(
        id = getLong(ID),
        prompt = getString(PROMPT),
        modelName = getString(MODEL_NAME),
        isLoading = false,
        promptTokens = if (has(PROMPT_TOKENS)) getInt(PROMPT_TOKENS) else null,
        reply = if (has(REPLY)) getString(REPLY) else null,
        comparison = optJSONObject(COMPARISON)?.toComparison(),
        error = if (has(ERROR)) getString(ERROR) else null,
        timeToFirstTokenMillis = if (has(TIME_TO_FIRST_TOKEN_MILLIS)) getLong(TIME_TO_FIRST_TOKEN_MILLIS) else null,
        totalMillis = if (has(TOTAL_MILLIS)) getLong(TOTAL_MILLIS) else null
    )

    private fun JSONObject.toComparison() = TokenComparison(
        language = getString(LANGUAGE),
        translation = getString(TRANSLATION),
        promptTokens = getInt(PROMPT_TOKENS),
        translationTokens = getInt(TRANSLATION_TOKENS)
    )
}
