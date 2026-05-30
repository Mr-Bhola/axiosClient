package com.mediaclient.presentation.image

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediaclient.domain.model.MediaImage
import com.mediaclient.domain.model.Result
import com.mediaclient.domain.model.UiState
import com.mediaclient.domain.model.toUserMessage
import com.mediaclient.domain.repository.ImageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImageDetailViewModel @Inject constructor(
    private val imageRepository: ImageRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val initialImageId: String = checkNotNull(savedStateHandle["imageId"])
    private val _uiState = MutableStateFlow<UiState<List<MediaImage>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<MediaImage>>> = _uiState.asStateFlow()

    private val _initialIndex = MutableStateFlow(0)
    val initialIndex: StateFlow<Int> = _initialIndex.asStateFlow()

    init {
        loadImage()
    }

    fun loadImage() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = imageRepository.getAllImages()) {
                is Result.Success -> {
                    val images = result.data
                    val index = images.indexOfFirst { it.id == initialImageId }.coerceAtLeast(0)
                    _initialIndex.value = index
                    _uiState.value = UiState.Success(images)
                }
                is Result.Error -> _uiState.value = UiState.Error(result.error.toUserMessage())
            }
        }
    }
}
