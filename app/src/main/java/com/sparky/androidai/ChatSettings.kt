package com.sparky.androidai

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

const val LAST_MODEL_KEY = "last_model_name" //No I18N
const val LAST_COMPARISON_LANGUAGE_KEY = "last_comparison_language" //No I18N
private const val SETTINGS_FILE_NAME = "chat_settings" //No I18N

@Composable
fun rememberChatSettings(): SharedPreferences {
    val context = LocalContext.current
    return remember { context.getSharedPreferences(SETTINGS_FILE_NAME, Context.MODE_PRIVATE) }
}
