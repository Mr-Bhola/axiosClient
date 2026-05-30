package com.mediaclient.presentation.scene

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediaclient.domain.model.Result
import com.mediaclient.domain.model.Scene
import com.mediaclient.domain.model.UiState
import com.mediaclient.domain.model.toUserMessage
import com.mediaclient.domain.repository.SceneRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SceneDetailViewModel @Inject constructor(
    private val sceneRepository: SceneRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val sceneId: String = checkNotNull(savedStateHandle["sceneId"])
    private val _uiState = MutableStateFlow<UiState<Scene>>(UiState.Loading)
    val uiState: StateFlow<UiState<Scene>> = _uiState.asStateFlow()

    init {
        loadScene()
    }

    fun loadScene() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = sceneRepository.getSceneById(sceneId)) {
                is Result.Success -> _uiState.value = UiState.Success(result.data)
                is Result.Error -> _uiState.value = UiState.Error(result.error.toUserMessage())
            }
        }
    }
}
