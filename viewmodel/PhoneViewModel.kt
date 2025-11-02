package com.example.repocompare.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.repocompare.model.Phone
import com.example.repocompare.network.ApiClient
import com.example.repocompare.network.PhoneApiService

sealed class PhoneUiState {
    object Loading : PhoneUiState()
    data class Success(val phones: List<Phone>) : PhoneUiState()
    data class Error(val message: String) : PhoneUiState()
}

class PhoneViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<PhoneUiState>(PhoneUiState.Loading)
    val uiState: StateFlow<PhoneUiState> = _uiState

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedPhone1 = MutableStateFlow<Phone?>(null)
    val selectedPhone1: StateFlow<Phone?> = _selectedPhone1

    private val _selectedPhone2 = MutableStateFlow<Phone?>(null)
    val selectedPhone2: StateFlow<Phone?> = _selectedPhone2

    private val apiService = ApiClient.retrofit.create(PhoneApiService::class.java)

    init {
        fetchPhones()
    }

    fun fetchPhones() {
        viewModelScope.launch {
            _uiState.value = PhoneUiState.Loading
            try {
                val phones = apiService.getPhones()
                Log.d("PhoneViewModel", "Phones received: ${phones.size}")
                phones.forEachIndexed { index, phone ->
                    Log.d("PhoneViewModel", "Phone[$index]: id=${phone.id}, brand=${phone.brand}, model=${phone.model}, getIdAsString()=${phone.getIdAsString()}")
                }
                _uiState.value = PhoneUiState.Success(phones)
            } catch (e: Exception) {
                Log.e("PhoneViewModel", "Error fetching phones", e)
                _uiState.value = PhoneUiState.Error("Error al cargar teléfonos: ${e.message}")
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectPhone(phone: Phone) {
        when {
            _selectedPhone1.value == null -> _selectedPhone1.value = phone
            _selectedPhone1.value?.getIdAsString() == phone.getIdAsString() -> _selectedPhone1.value = null
            _selectedPhone2.value == null -> _selectedPhone2.value = phone
            _selectedPhone2.value?.getIdAsString() == phone.getIdAsString() -> _selectedPhone2.value = null
            else -> _selectedPhone2.value = phone
        }
    }

    fun getFilteredPhones(): List<Phone> {
        val state = _uiState.value
        val phones = if (state is PhoneUiState.Success) state.phones else emptyList()
        val query = _searchQuery.value.lowercase()

        return if (query.isEmpty()) {
            phones
        } else {
            phones.filter { phone ->
                "${phone.brand} ${phone.model}".lowercase().contains(query)
            }
        }
    }

    fun clearSelection() {
        _selectedPhone1.value = null
        _selectedPhone2.value = null
        _searchQuery.value = ""
    }
}
