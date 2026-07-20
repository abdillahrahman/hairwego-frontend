package com.app.hairwego.ui.screen.HistoryDetail

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.hairwego.data.local.ScanResultWithRecomendations
import com.app.hairwego.data.local.TryOnEntity
import com.app.hairwego.data.repository.HistoryDetailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HistoryDetailViewModel(context: Context) : ViewModel() {
    private val repository = HistoryDetailRepository(context)

    private val _detail = MutableStateFlow<ScanResultWithRecomendations?>(null)
    val detail: StateFlow<ScanResultWithRecomendations?> get() = _detail

    private val _tryOns = MutableStateFlow<List<TryOnEntity>>(emptyList())
    val tryOns: StateFlow<List<TryOnEntity>> get() = _tryOns

    fun loadDetail(faceScanId: String) {
        viewModelScope.launch {
            _detail.value = repository.getDetail(faceScanId)
        }
        viewModelScope.launch {
            repository.getTryOnsFlow(faceScanId).collect {
                _tryOns.value = it
            }
        }
    }
}