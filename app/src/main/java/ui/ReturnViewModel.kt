package ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import data.repositori.ReturnRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import model.CreateReturnRequest
import model.ReturnVerification

sealed interface ReturnListUiState {
    data object Loading : ReturnListUiState
    data class Success(val items: List<ReturnVerification>) : ReturnListUiState
    data class Error(val message: String) : ReturnListUiState
}

sealed interface ReturnActionUiState {
    data object Idle : ReturnActionUiState
    data object Loading : ReturnActionUiState
    data class Success(val message: String) : ReturnActionUiState
    data class Error(val message: String) : ReturnActionUiState
}

class ReturnViewModel(
    private val repository: ReturnRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<ReturnListUiState>(ReturnListUiState.Loading)
    val listState: StateFlow<ReturnListUiState> = _listState.asStateFlow()

    private val _actionState = MutableStateFlow<ReturnActionUiState>(ReturnActionUiState.Idle)
    val actionState: StateFlow<ReturnActionUiState> = _actionState.asStateFlow()

    fun loadReturns() {
        viewModelScope.launch {
            _listState.value = ReturnListUiState.Loading
            val result = repository.getAllReturns()
            _listState.value = result.fold(
                onSuccess = { ReturnListUiState.Success(it) },
                onFailure = { ReturnListUiState.Error(it.message ?: "Gagal memuat riwayat pengembalian.") }
            )
        }
    }

    fun verifyReturn(request: CreateReturnRequest) {
        viewModelScope.launch {
            _actionState.value = ReturnActionUiState.Loading
            val result = repository.verifyReturn(request)
            _actionState.value = result.fold(
                onSuccess = {
                    loadReturns()
                    ReturnActionUiState.Success("Pengembalian berhasil diverifikasi & stok diperbarui.")
                },
                onFailure = { ReturnActionUiState.Error(it.message ?: "Gagal memverifikasi pengembalian.") }
            )
        }
    }

    fun resetActionState() {
        _actionState.value = ReturnActionUiState.Idle
    }

    companion object {
        fun provideFactory(repository: ReturnRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ReturnViewModel(repository) as T
                }
            }
    }
}