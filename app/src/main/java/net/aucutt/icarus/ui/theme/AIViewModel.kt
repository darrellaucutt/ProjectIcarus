package net.aucutt.icarus.ui.theme

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.aucutt.icarus.IcarusApplication


sealed interface UiState {
    object Idle : UiState
    object Loading : UiState
    data class Success(val response: String) : UiState
    data class Error(val message: String) : UiState
}


class AIViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val icarusApplication: IcarusApplication = application as IcarusApplication
    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val chatRepository = icarusApplication.chatRepository

    private val speaker = icarusApplication.speaker
    fun sendPrompt(prompt: String) {
        if (prompt.isBlank()) return

        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching {
                chatRepository.fetchResponse(prompt)
            }.onSuccess { response ->
                _uiState.value = UiState.Success(response)
                Log.d("AIViewModel", "Success: $response" )
                speaker.speak( response)
            }.onFailure { error ->
                _uiState.value = UiState.Error(error.localizedMessage ?: "Unknown error")
                Log.e("AIViewModel", "Error: ${error.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun getModel() : String {
        return chatRepository.modelId
    }
}