package com.sparky.androidai

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content

private const val ROAST_MODEL_NAME = "gemini-3.5-flash-lite" //No I18N

enum class Style { PLAIN, PERSONA, EXAMPLES }

fun modelFor(style: Style): GenerativeModel {
    val instruction = when (style) {
        Style.PLAIN -> null
        Style.PERSONA -> persona
        Style.EXAMPLES -> persona + "\n\n" + examples
    }
    return Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(
            modelName = ROAST_MODEL_NAME,
            systemInstruction = instruction?.let { content { text(it) } },
        )
}
