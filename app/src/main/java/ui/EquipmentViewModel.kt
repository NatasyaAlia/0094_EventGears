package ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import data.repositori.EquipmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import model.Equipment
import model.EquipmentRequest

sealed interface EquipmentListUiState {
    data object Loading : EquipmentListUiState
    data class Success(val items: List<Equipment>) : EquipmentListUiState
    data class Error(val message: String) : EquipmentListUiState
}

sealed interface EquipmentActionUiState {
    data object Idle : EquipmentActionUiState
    data object Loading : EquipmentActionUiState
    data class Success(val message: String) : EquipmentActionUiState
    data class Error(val message: String) : EquipmentActionUiState
}

class EquipmentViewModel(
    private val repository: EquipmentRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<EquipmentListUiState>(EquipmentListUiState.Loading)
    val listState: StateFlow<EquipmentListUiState> = _listState.asStateFlow()

    private val _selectedEquipment = MutableStateFlow<Equipment?>(null)
    val selectedEquipment: StateFlow<Equipment?> = _selectedEquipment.asStateFlow()

    private val _actionState = MutableStateFlow<EquipmentActionUiState>(EquipmentActionUiState.Idle)
    val actionState: StateFlow<EquipmentActionUiState> = _actionState.asStateFlow()

    private var currentSearch: String = ""
    private var currentCategory: String = "Semua"

    init {
        loadEquipments()
    }

    fun loadEquipments(search: String = currentSearch, category: String = currentCategory) {
        currentSearch = search
        currentCategory = category
        viewModelScope.launch {
            _listState.value = EquipmentListUiState.Loading
            val result = repository.getAllEquipments(search, category)
            _listState.value = result.fold(
                onSuccess = { EquipmentListUiState.Success(it) },
                onFailure = { EquipmentListUiState.Error(it.message ?: "Gagal memuat alat.") }
            )
        }
    }

    fun loadEquipmentById(id: String) {
        viewModelScope.launch {
            val result = repository.getEquipmentById(id)
            result.onSuccess { _selectedEquipment.value = it }
        }
    }

    fun createEquipment(request: EquipmentRequest) {
        viewModelScope.launch {
            _actionState.value = EquipmentActionUiState.Loading
            val result = repository.createEquipment(request)
            _actionState.value = result.fold(
                onSuccess = {
                    loadEquipments()
                    EquipmentActionUiState.Success("Alat berhasil ditambahkan.")
                },
                onFailure = { EquipmentActionUiState.Error(it.message ?: "Gagal menambahkan alat.") }
            )
        }
    }

    fun updateEquipment(id: String, request: EquipmentRequest) {
        viewModelScope.launch {
            _actionState.value = EquipmentActionUiState.Loading
            val result = repository.updateEquipment(id, request)
            _actionState.value = result.fold(
                onSuccess = {
                    _selectedEquipment.value = it
                    loadEquipments()
                    EquipmentActionUiState.Success("Data alat berhasil diperbarui.")
                },
                onFailure = { EquipmentActionUiState.Error(it.message ?: "Gagal memperbarui alat.") }
            )
        }
    }

    fun deleteEquipment(id: String) {
        viewModelScope.launch {
            _actionState.value = EquipmentActionUiState.Loading
            val result = repository.deleteEquipment(id)
            _actionState.value = result.fold(
                onSuccess = { msg ->
                    loadEquipments()
                    EquipmentActionUiState.Success(msg)
                },
                onFailure = { EquipmentActionUiState.Error(it.message ?: "Gagal menghapus alat.") }
            )
        }
    }

    fun resetActionState() {
        _actionState.value = EquipmentActionUiState.Idle
    }

    companion object {
        fun provideFactory(repository: EquipmentRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return EquipmentViewModel(repository) as T
                }
            }
    }
}