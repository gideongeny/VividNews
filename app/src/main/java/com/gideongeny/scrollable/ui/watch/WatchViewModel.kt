package com.gideongeny.scrollable.ui.watch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gideongeny.scrollable.data.remote.DailymotionApi
import com.gideongeny.scrollable.data.remote.DailymotionVideoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WatchViewModel @Inject constructor(
    private val dailymotionApi: DailymotionApi
) : ViewModel() {

    private val _uiState = MutableStateFlow<WatchUiState>(WatchUiState.Loading)
    val uiState: StateFlow<WatchUiState> = _uiState.asStateFlow()

    private val _selectedChannel = MutableStateFlow("All")
    val selectedChannel: StateFlow<String> = _selectedChannel.asStateFlow()

    init {
        loadVideos()
    }

    fun selectChannel(channel: String) {
        if (_selectedChannel.value == channel) return
        _selectedChannel.value = channel
        loadVideos(channel)
    }

    fun refresh() {
        loadVideos(_selectedChannel.value)
    }

    fun loadVideos(channel: String = "All") {
        viewModelScope.launch {
            _uiState.value = WatchUiState.Loading
            try {
                val response = if (channel == "All") {
                    dailymotionApi.searchNewsVideos()
                } else {
                    val ownerUsername = DailymotionApi.NEWS_CHANNELS[channel] ?: "bloomberg"
                    dailymotionApi.searchChannelVideos(owners = ownerUsername)
                }
                val videos = response.list.filter { it.id.isNotBlank() }
                if (videos.isEmpty()) {
                    _uiState.value = WatchUiState.Error("No videos found. Please try again.")
                } else {
                    _uiState.value = WatchUiState.Success(videos)
                }
            } catch (e: Exception) {
                _uiState.value = WatchUiState.Error("Network Error: ${e.localizedMessage}")
            }
        }
    }
}

sealed class WatchUiState {
    object Loading : WatchUiState()
    data class Success(val videos: List<DailymotionVideoItem>) : WatchUiState()
    data class Error(val message: String) : WatchUiState()
}
