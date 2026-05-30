package com.mediaclient.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediaclient.data.local.SecureStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val secureStorage: SecureStorage
) : ViewModel() {

    private val _state = MutableStateFlow<LoginState>(LoginState.Idle)
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private val _endpoint = MutableStateFlow("")
    val endpoint: StateFlow<String> = _endpoint.asStateFlow()

    init {
        viewModelScope.launch {
            _endpoint.value = secureStorage.getEndpoint() ?: ""
        }
    }

    fun updateEndpoint(newEndpoint: String) {
        _endpoint.value = newEndpoint
    }

    fun authenticateWithApiKey(apiKey: String) {
        viewModelScope.launch {
            _state.value = LoginState.Loading
            try {
                if (apiKey.isBlank()) {
                    _state.value = LoginState.Error("API Key cannot be empty")
                    return@launch
                }

                if (_endpoint.value.isBlank()) {
                    _state.value = LoginState.Error("Endpoint cannot be empty")
                    return@launch
                }

                // Save credentials
                secureStorage.saveAuthToken(apiKey.trim())
                secureStorage.saveEndpoint(_endpoint.value.trim())

                _state.value = LoginState.Success
            } catch (e: Exception) {
                _state.value = LoginState.Error(e.message ?: "Authentication failed")
            }
        }
    }

    fun checkExistingAuth() {
        viewModelScope.launch {
            val token = secureStorage.getAuthToken()
            if (!token.isNullOrEmpty()) {
                _state.value = LoginState.Success
            }
        }
    }
}
