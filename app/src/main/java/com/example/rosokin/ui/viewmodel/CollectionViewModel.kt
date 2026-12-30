package com.example.rosokin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rosokin.data.model.RecapItemDto
import com.example.rosokin.data.model.RecapSummaryDto
import com.example.rosokin.data.model.ReceiptDto
import com.example.rosokin.data.repository.CollectionRepository
import com.example.rosokin.data.repository.CollectionResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectionUiState(
    val isLoadingRecap: Boolean = false,
    val isSubmitting: Boolean = false,
    val isLoadingReceipt: Boolean = false,
    val isExportingCsv: Boolean = false,
    val summary: RecapSummaryDto = RecapSummaryDto(),
    val recapItems: List<RecapItemDto> = emptyList(),
    val selectedReceipt: ReceiptDto? = null,
    val feedbackMessage: String? = null,
    val isFeedbackError: Boolean = false
)

class CollectionViewModel(
    private val repository: CollectionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CollectionUiState())
    val uiState: StateFlow<CollectionUiState> = _uiState.asStateFlow()

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null, isFeedbackError = false) }
    }

    fun clearReceipt() {
        _uiState.update { it.copy(selectedReceipt = null) }
    }

    fun recordCollection(
        pickupId: String,
        categoryId: String,
        weightKg: Double,
        sackCount: Int,
        notes: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            when (val res = repository.createCollection(pickupId, categoryId, weightKg, sackCount, notes)) {
                is CollectionResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = res.message,
                            isFeedbackError = false
                        )
                    }
                    onSuccess()
                }
                is CollectionResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = res.message,
                            isFeedbackError = true
                        )
                    }
                }
            }
        }
    }

    fun loadReceipt(pickupId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingReceipt = true, selectedReceipt = null, feedbackMessage = null) }
            when (val res = repository.getReceipt(pickupId)) {
                is CollectionResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingReceipt = false,
                            selectedReceipt = res.data
                        )
                    }
                }
                is CollectionResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingReceipt = false,
                            feedbackMessage = res.message,
                            isFeedbackError = true
                        )
                    }
                }
            }
        }
    }

    fun loadRecap(
        rt: String? = null,
        categoryId: String? = null,
        startDate: String? = null,
        endDate: String? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRecap = true) }
            when (val res = repository.getRecap(rt, categoryId, startDate, endDate)) {
                is CollectionResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingRecap = false,
                            summary = res.data.summary,
                            recapItems = res.data.data
                        )
                    }
                }
                is CollectionResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingRecap = false,
                            feedbackMessage = res.message,
                            isFeedbackError = true
                        )
                    }
                }
            }
        }
    }

    fun exportCsv(
        rt: String? = null,
        categoryId: String? = null,
        startDate: String? = null,
        endDate: String? = null,
        onCsvReady: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingCsv = true, feedbackMessage = null) }
            when (val res = repository.exportRecapCsv(rt, categoryId, startDate, endDate)) {
                is CollectionResult.Success -> {
                    _uiState.update { it.copy(isExportingCsv = false) }
                    onCsvReady(res.data)
                }
                is CollectionResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isExportingCsv = false,
                            feedbackMessage = res.message,
                            isFeedbackError = true
                        )
                    }
                }
            }
        }
    }
}