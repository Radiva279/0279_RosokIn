package com.example.rosokin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rosokin.data.model.ApiResult
import com.example.rosokin.data.model.CategoryDto
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.data.model.PickupRequest
import com.example.rosokin.data.repository.CategoryRepository
import com.example.rosokin.data.repository.PickupRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PickupUiState(
    val pickups: List<PickupDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val statusFilter: String = "Semua",
    val rtFilter: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null,
    val isFeedbackError: Boolean = false
)

class PickupViewModel(
    private val pickupRepository: PickupRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PickupUiState())
    val uiState: StateFlow<PickupUiState> = _uiState.asStateFlow()

    private var filterJob: Job? = null

    init {
        loadPickups()
        loadCategories()
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    fun onStatusFilterChange(status: String) {
        _uiState.update { it.copy(statusFilter = status) }
        loadPickups(status = status, rt = _uiState.value.rtFilter)
    }

    fun onRtFilterChange(rt: String) {
        _uiState.update { it.copy(rtFilter = rt) }
        filterJob?.cancel()
        filterJob = viewModelScope.launch {
            delay(300)
            loadPickups(status = _uiState.value.statusFilter, rt = rt)
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            when (val res = categoryRepository.getCategories()) {
                is ApiResult.Success -> _uiState.update { it.copy(categories = res.data) }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun loadPickups(
        status: String = _uiState.value.statusFilter,
        rt: String = _uiState.value.rtFilter
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = pickupRepository.getPickups(status = status, rt = rt)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, pickups = result.data) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun submitPickups(
        editingId: String?,
        categoryIds: List<String>,
        locationType: String,
        pickupOption: String,
        latitude: Double,
        longitude: Double,
        notes: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            val cleanNotes = notes.trim().ifEmpty { null }

            // Mode Edit: selalu 1 laporan
            if (editingId != null) {
                val req = PickupRequest(
                    categoryId = categoryIds.first(),
                    locationType = locationType,
                    pickupOption = pickupOption,
                    latitude = latitude,
                    longitude = longitude,
                    notes = cleanNotes
                )
                when (val result = pickupRepository.updatePickup(editingId, req)) {
                    is ApiResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                feedbackMessage = result.message,
                                isFeedbackError = false
                            )
                        }
                        loadPickups()
                        onSuccess()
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
                return@launch
            }

            // Mode Buat Baru: kirim 1 request per kategori yang dipilih
            var successCount = 0
            var lastError: String? = null

            for (catId in categoryIds) {
                val req = PickupRequest(
                    categoryId = catId,
                    locationType = locationType,
                    pickupOption = pickupOption,
                    latitude = latitude,
                    longitude = longitude,
                    notes = cleanNotes
                )
                when (val result = pickupRepository.createPickup(req)) {
                    is ApiResult.Success -> successCount++
                    is ApiResult.Error -> lastError = result.message
                }
            }

            if (successCount == categoryIds.size) {
                val msg = if (successCount == 1) {
                    "Laporan penjemputan berhasil dikirim."
                } else {
                    "$successCount laporan penjemputan berhasil dikirim."
                }
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = msg,
                        isFeedbackError = false
                    )
                }
                loadPickups()
                onSuccess()
            } else if (successCount > 0) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = "$successCount dari ${categoryIds.size} laporan terkirim. Sebagian gagal: ${lastError ?: "Error server"}",
                        isFeedbackError = true
                    )
                }
                loadPickups()
                onSuccess()
            } else {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = lastError ?: "Gagal mengirim laporan penjemputan.",
                        isFeedbackError = true
                    )
                }
            }
        }
    }

    fun cancelPickup(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            when (val result = pickupRepository.cancelPickup(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = result.message,
                            isFeedbackError = false
                        )
                    }
                    loadPickups()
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

    fun processPickup(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            when (val result = pickupRepository.processPickup(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = result.message,
                            isFeedbackError = false
                        )
                    }
                    loadPickups()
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

class PickupViewModelFactory(
    private val pickupRepository: PickupRepository,
    private val categoryRepository: CategoryRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PickupViewModel::class.java)) {
            return PickupViewModel(pickupRepository, categoryRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}