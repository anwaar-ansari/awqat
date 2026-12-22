package com.adhkar.app.ui.sources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.model.SourceInfo
import com.adhkar.app.data.SourcesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SourcesViewModel(repository: SourcesRepository) : ViewModel() {

    private val _state = MutableStateFlow<List<SourceInfo>?>(null)
    val state: StateFlow<List<SourceInfo>?> = _state.asStateFlow()

    init {
        viewModelScope.launch { _state.value = repository.load() }
    }
}
