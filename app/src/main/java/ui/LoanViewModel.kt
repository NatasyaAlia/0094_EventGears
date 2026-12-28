package ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import data.repositori.LoanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import model.CreateLoanRequest
import model.RentalRequest

sealed interface LoanListUiState {
    data object Loading : LoanListUiState
    data class Success(val items: List<RentalRequest>) : LoanListUiState
    data class Error(val message: String) : LoanListUiState
}

sealed interface LoanActionUiState {
    data object Idle : LoanActionUiState
    data object Loading : LoanActionUiState
    data class Success(val message: String) : LoanActionUiState
    data class Error(val message: String) : LoanActionUiState
}

class LoanViewModel(
    private val repository: LoanRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<LoanListUiState>(LoanListUiState.Loading)
    val listState: StateFlow<LoanListUiState> = _listState.asStateFlow()

    private val _selectedLoan = MutableStateFlow<RentalRequest?>(null)
    val selectedLoan: StateFlow<RentalRequest?> = _selectedLoan.asStateFlow()

    private val _actionState = MutableStateFlow<LoanActionUiState>(LoanActionUiState.Idle)
    val actionState: StateFlow<LoanActionUiState> = _actionState.asStateFlow()

    private var currentStatusFilter: String = "Semua"

    fun loadLoans(status: String = currentStatusFilter) {
        currentStatusFilter = status
        viewModelScope.launch {
            _listState.value = LoanListUiState.Loading
            val result = repository.getAllLoans(status)
            _listState.value = result.fold(
                onSuccess = { LoanListUiState.Success(it) },
                onFailure = { LoanListUiState.Error(it.message ?: "Gagal memuat peminjaman.") }
            )
        }
    }

    fun loadLoanById(id: String) {
        viewModelScope.launch {
            val result = repository.getLoanById(id)
            result.onSuccess { _selectedLoan.value = it }
        }
    }

    fun createLoan(request: CreateLoanRequest) {
        viewModelScope.launch {
            _actionState.value = LoanActionUiState.Loading
            val result = repository.createLoan(request)
            _actionState.value = result.fold(
                onSuccess = {
                    loadLoans()
                    LoanActionUiState.Success("Pengajuan peminjaman berhasil dikirim.")
                },
                onFailure = { LoanActionUiState.Error(it.message ?: "Gagal mengajukan peminjaman.") }
            )
        }
    }

    fun approveLoan(id: String, note: String? = null) {
        viewModelScope.launch {
            _actionState.value = LoanActionUiState.Loading
            val result = repository.approveLoan(id, note)
            _actionState.value = result.fold(
                onSuccess = {
                    _selectedLoan.value = it
                    loadLoans()
                    LoanActionUiState.Success("Peminjaman disetujui & stok diperbarui.")
                },
                onFailure = { LoanActionUiState.Error(it.message ?: "Gagal menyetujui peminjaman.") }
            )
        }
    }

    fun rejectLoan(id: String, note: String) {
        viewModelScope.launch {
            _actionState.value = LoanActionUiState.Loading
            val result = repository.rejectLoan(id, note)
            _actionState.value = result.fold(
                onSuccess = {
                    _selectedLoan.value = it
                    loadLoans()
                    LoanActionUiState.Success("Peminjaman ditolak.")
                },
                onFailure = { LoanActionUiState.Error(it.message ?: "Gagal menolak peminjaman.") }
            )
        }
    }

    fun cancelLoan(id: String) {
        viewModelScope.launch {
            _actionState.value = LoanActionUiState.Loading
            val result = repository.cancelLoan(id)
            _actionState.value = result.fold(
                onSuccess = {
                    _selectedLoan.value = it
                    loadLoans()
                    LoanActionUiState.Success("Pengajuan peminjaman dibatalkan.")
                },
                onFailure = { LoanActionUiState.Error(it.message ?: "Gagal membatalkan peminjaman.") }
            )
        }
    }

    fun resetActionState() {
        _actionState.value = LoanActionUiState.Idle
    }

    companion object {
        fun provideFactory(repository: LoanRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LoanViewModel(repository) as T
                }
            }
    }
}