package com.mediaclient.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediaclient.data.local.SecureStorage
import com.mediaclient.domain.model.MediaImage
import com.mediaclient.domain.model.Result
import com.mediaclient.domain.model.Scene
import com.mediaclient.domain.model.UiState
import com.mediaclient.domain.model.toUserMessage
import com.mediaclient.domain.repository.ImageRepository
import com.mediaclient.domain.repository.SceneRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val sceneRepository: SceneRepository,
    private val imageRepository: ImageRepository,
    private val secureStorage: SecureStorage
) : ViewModel() {

    private val _scenesState = MutableStateFlow<UiState<List<Scene>>>(UiState.Loading)
    val scenesState: StateFlow<UiState<List<Scene>>> = _scenesState.asStateFlow()

    private val _imagesState = MutableStateFlow<UiState<List<MediaImage>>>(UiState.Loading)
    val imagesState: StateFlow<UiState<List<MediaImage>>> = _imagesState.asStateFlow()

    init {
        loadScenes()
        loadImages()
    }

    fun loadScenes() {
        viewModelScope.launch {
            _scenesState.value = UiState.Loading
            when (val result = sceneRepository.getAllScenes()) {
                is Result.Success -> _scenesState.value = UiState.Success(result.data)
                is Result.Error -> _scenesState.value = UiState.Error(result.error.toUserMessage())
            }
        }
    }

    fun loadImages() {
        viewModelScope.launch {
            _imagesState.value = UiState.Loading
            when (val result = imageRepository.getAllImages()) {
                is Result.Success -> _imagesState.value = UiState.Success(result.data)
                is Result.Error -> _imagesState.value = UiState.Error(result.error.toUserMessage())
            }
        }
    }

    fun refresh() {
        loadScenes()
        loadImages()
    }

    fun logout() {
        viewModelScope.launch {
            secureStorage.clear()
        }
    }
}
