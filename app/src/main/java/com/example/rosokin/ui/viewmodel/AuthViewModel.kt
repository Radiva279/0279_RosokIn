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
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }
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
}