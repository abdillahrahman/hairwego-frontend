package com.app.hairwego.ui.screen.tryon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.hairwego.data.Result
import com.app.hairwego.data.repository.TryOnRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TryOnViewModel(private val repository: TryOnRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<TryOnUiState>(TryOnUiState.Idle)
    val uiState: StateFlow<TryOnUiState> = _uiState

    fun performTryOn(scanResultId: String, haircutName: String, faceUri: String, hairstyleId: String) {
        _uiState.value = TryOnUiState.Loading
        viewModelScope.launch {
            when (val result = repository.performVirtualTryOn(scanResultId, haircutName, faceUri, hairstyleId)) {
                is Result.Success -> _uiState.value = TryOnUiState.Success(result.data)
                is Result.Error -> _uiState.value = TryOnUiState.Error(result.message)
                else -> Unit
            }
        }
    }
}

sealed class TryOnUiState {
    object Idle : TryOnUiState()
    object Loading : TryOnUiState()
    data class Success(val resultImagePath: String) : TryOnUiState()
    data class Error(val message: String?) : TryOnUiState()
}
