package ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import model.Phone
import viewmodel.PhoneUiState
import viewmodel.PhoneViewModel

@Composable
fun PhoneListScreen(
    viewModel: PhoneViewModel,
    onPhoneClick: (Phone) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    when (state) {
        is PhoneUiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is PhoneUiState.Error -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text((state as PhoneUiState.Error).message)
            }
        }
        is PhoneUiState.Success -> {
            val phones = (state as PhoneUiState.Success).phones
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(phones, key = { phone -> phone.getIdAsString() }) { phone ->
                    PhoneItem(phone = phone, onClick = { onPhoneClick(phone) })
                }
            }
        }
    }
}

@Composable
fun PhoneItem(phone: Phone, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(text = "${phone.brand} ${phone.model}", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(text = "Precio: $${phone.price}")
            Spacer(Modifier.height(4.dp))
            Text(text = "Puntuación: ${phone.score}")
        }
    }
}
