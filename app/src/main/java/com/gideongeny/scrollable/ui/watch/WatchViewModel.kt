package com.gideongeny.scrollable.ui.watch

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class WatchViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow<WatchUiState>(WatchUiState.Success(LiveChannelsRepository.channels))
    val uiState: StateFlow<WatchUiState> = _uiState.asStateFlow()

    private val _selectedRegion = MutableStateFlow("All")
    val selectedRegion: StateFlow<String> = _selectedRegion.asStateFlow()

    // Legacy alias kept to avoid breaking existing usages
    val selectedChannel: StateFlow<String> = _selectedRegion

    fun selectChannel(region: String) = selectRegion(region)

    fun selectRegion(region: String) {
        if (_selectedRegion.value == region) return
        _selectedRegion.value = region

        if (region == "All") {
            _uiState.value = WatchUiState.Success(LiveChannelsRepository.channels)
        } else {
            val filtered = LiveChannelsRepository.channels.filter { it.region == region }
            _uiState.value = WatchUiState.Success(filtered)
        }
    }

    fun refresh() {
        selectRegion(_selectedRegion.value)
    }
}

sealed class WatchUiState {
    object Loading : WatchUiState()
    data class Success(val videos: List<LiveChannel>) : WatchUiState()
    data class Error(val message: String) : WatchUiState()
}
