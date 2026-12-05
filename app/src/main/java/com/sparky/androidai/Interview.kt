package com.sparky.androidai

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content

private const val INTERVIEW_MODEL_NAME = "gemini-3.5-flash-lite" //No I18N
private const val USER_ROLE = "user" //No I18N
private const val LAST_THREE_TURNS_ITEM_COUNT = 6
private const val INPUT_USD_PER_MILLION_TOKENS = 0.30
private const val OUTPUT_USD_PER_MILLION_TOKENS = 2.50
private const val ONE_MILLION = 1_000_000

fun interviewer(topic: String, level: String) = """
    You are a senior Android interviewer: calm, fair, hard to fool.
    Topic: $topic. Level: $level.
    Rules:
    - Ask one question at a time, under 40 words.
    - Build on my earlier answers. If one was vague or wrong, dig in.
    - Never give the answer or a score during the interview.
    - The app labels my answers, for example "Answer 2 of 5".
    - After "Answer 5 of 5", stop asking and write only this:
      Score: n/10
      Strongest: the answer number and why, in one line
      Weakest: the answer number and why, in one line
      Study next: one topic
    - Judge only the answers you can see. Name any that are missing.
""".trimIndent() //No I18N

fun modelFor(topic: String, level: String): GenerativeModel =
    Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(
            modelName = INTERVIEW_MODEL_NAME,
            systemInstruction = content { text(interviewer(topic, level)) },
        )

enum class Memory { FULL, LAST_3 }

class Interview(private val model: GenerativeModel) {
    private val history = mutableListOf<Content>()

    suspend fun ask(message: String, memory: Memory): GenerateContentResponse {
        val visible = when (memory) {
            Memory.FULL -> history.toList()
            Memory.LAST_3 -> history.takeLast(LAST_THREE_TURNS_ITEM_COUNT)
        }
        return model.startChat(visible).sendMessage(message)
    }

    fun remember(message: String, reply: GenerateContentResponse) {
        history += content(USER_ROLE) { text(message) }
        history += reply.candidates.first().content
    }
}

data class Usage(val input: Int = 0, val output: Int = 0) {
    val usd: Double
        get() = (input * INPUT_USD_PER_MILLION_TOKENS + output * OUTPUT_USD_PER_MILLION_TOKENS) / ONE_MILLION

    operator fun plus(other: Usage) = Usage(input + other.input, output + other.output)
}

fun GenerateContentResponse.usage() = Usage(
    input = usageMetadata?.promptTokenCount ?: 0,
    output = (usageMetadata?.candidatesTokenCount ?: 0) +
        (usageMetadata?.thoughtsTokenCount ?: 0),
)
