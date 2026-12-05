package com.sparky.androidai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RoastUiState(
    val code: String = "",
    val style: Style = Style.EXAMPLES,
    val roastedCode: String = "",
    val reply: String = "",
    val isRoasting: Boolean = false,
    val error: String? = null
)

class RoastViewModel : ViewModel() {

    private val models by lazy { Style.entries.associateWith { modelFor(it) } }

    private val _uiState = MutableStateFlow(RoastUiState())
    val uiState: StateFlow<RoastUiState> = _uiState.asStateFlow()

    fun setCode(code: String) {
        _uiState.update { it.copy(code = code) }
    }

    fun setStyle(style: Style) {
        _uiState.update { it.copy(style = style) }
    }

    fun roast() {
        val state = _uiState.value
        if (state.code.isBlank() || state.isRoasting) return
        _uiState.update { it.copy(roastedCode = it.code.trim(), reply = "", error = null, isRoasting = true) }
        viewModelScope.launch {
            try {
                models.getValue(state.style).generateContentStream(state.code).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    _uiState.update { it.copy(reply = it.reply + chunkText) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: e.toString()) }
            } finally {
                _uiState.update { it.copy(isRoasting = false) }
            }
        }
    }
}
