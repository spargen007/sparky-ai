package com.sparky.androidai

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend

fun geminiModel(modelName: String): GenerativeModel =
    Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(modelName)
