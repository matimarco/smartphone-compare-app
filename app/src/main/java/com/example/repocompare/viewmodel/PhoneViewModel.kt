package com.example.repocompare.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.repocompare.model.Phone
import com.example.repocompare.network.ApiClient
import com.example.repocompare.network.PhoneApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class PhoneUiState {
    object Loading : PhoneUiState()
    data class Success(val phones: List<Phone>) : PhoneUiState()
    data class Error(val message: String) : PhoneUiState()
}

class PhoneViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<PhoneUiState>(PhoneUiState.Loading)
    val uiState: StateFlow<PhoneUiState> = _uiState
    private val apiService = ApiClient.retrofit.create(PhoneApiService::class.java)
    init { fetchPhones() }
    fun fetchPhones() {
        viewModelScope.launch {
            _uiState.value = PhoneUiState.Loading
            try {
                val phones = apiService.getPhones()
                _uiState.value = PhoneUiState.Success(phones)
            } catch (e: Exception) {
                _uiState.value = PhoneUiState.Error("Error al cargar teléfonos: ${e.message}")
            }
        }
    }
}
