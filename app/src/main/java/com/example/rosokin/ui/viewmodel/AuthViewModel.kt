package com.example.rosokin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rosokin.data.model.ApiResult
import com.example.rosokin.data.model.RegisterRequest
import com.example.rosokin.data.model.UpdateProfileRequest
import com.example.rosokin.data.model.UserDto
import com.example.rosokin.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val user: UserDto? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState(user = repository.getCachedUser()))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val sessionExpired = repository.sessionExpired

    fun isLoggedIn(): Boolean = repository.isLoggedIn()
    fun getUserRole(): String? = repository.getUserRole()

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun login(noHp: String, password: String, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = repository.login(noHp, password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = result.data.user,
                            successMessage = result.message
                        )
                    }
                    onSuccess(result.data.user.role)
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun register(
        fullName: String,
        noHp: String,
        password: String,
        address: String,
        rt: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val req = RegisterRequest(
                fullName = fullName.trim(),
                noHp = noHp.trim(),
                password = password,
                address = address.trim(),
                rt = rt.trim()
            )
            when (val result = repository.register(req)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = result.message ?: "Registrasi berhasil! Silakan login."
                        )
                    }
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.fetchProfile()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, user = result.data) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun updateProfile(fullName: String, noHp: String, address: String, rt: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val req = UpdateProfileRequest(
                fullName = fullName.trim(),
                noHp = noHp.trim(),
                address = address.trim(),
                rt = rt.trim()
            )
            when (val result = repository.updateProfile(req)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = result.data,
                            successMessage = result.message ?: "Profil berhasil diperbarui."
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.logout()
            _uiState.value = AuthUiState()
            onComplete()
        }
    }
}

class AuthViewModelFactory(private val repository: AuthRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}