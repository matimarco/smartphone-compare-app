package viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import model.Phone
import network.ApiClient
import network.PhoneApiService

sealed class PhoneUiState {
    object Loading : PhoneUiState()
    data class Success(val phones: List<Phone>) : PhoneUiState()
    data class Error(val message: String) : PhoneUiState()
}

class PhoneViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<PhoneUiState>(PhoneUiState.Loading)
    val uiState: StateFlow<PhoneUiState> = _uiState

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
}
