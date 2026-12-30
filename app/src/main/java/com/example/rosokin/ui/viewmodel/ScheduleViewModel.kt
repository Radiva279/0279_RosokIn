package com.example.rosokin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rosokin.data.model.ApiResult
import com.example.rosokin.data.model.ScheduleDto
import com.example.rosokin.data.model.ScheduleRequest
import com.example.rosokin.data.repository.ScheduleRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScheduleUiState(
    val schedules: List<ScheduleDto> = emptyList(),
    val rtFilter: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null,
    val isFeedbackError: Boolean = false
)

class ScheduleViewModel(private val repository: ScheduleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadSchedules()
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    fun onRtFilterChange(rt: String) {
        _uiState.update { it.copy(rtFilter = rt) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadSchedules(rt)
        }
    }

    fun loadSchedules(rt: String = _uiState.value.rtFilter) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getSchedules(rt)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, schedules = result.data) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun saveSchedule(
        editingId: String?,
        rt: String,
        collectionDate: String,
        startTime: String,
        endTime: String,
        notes: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            val req = ScheduleRequest(
                rt = rt.trim(),
                collectionDate = collectionDate.trim(),
                startTime = startTime.trim(),
                endTime = endTime.trim(),
                notes = notes.trim().ifEmpty { null }
            )
            val result = if (editingId == null) {
                repository.createSchedule(req)
            } else {
                repository.updateSchedule(editingId, req)
            }

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = result.message,
                            isFeedbackError = false
                        )
                    }
                    onSuccess()
                    loadSchedules()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = result.message,
                            isFeedbackError = true
                        )
                    }
                }
            }
        }
    }

    fun deleteSchedule(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            when (val result = repository.deleteSchedule(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = result.message,
                            isFeedbackError = false
                        )
                    }
                    loadSchedules()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = result.message,
                            isFeedbackError = true
                        )
                    }
                }
            }
        }
    }
}

class ScheduleViewModelFactory(
    private val repository: ScheduleRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScheduleViewModel::class.java)) {
            return ScheduleViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}