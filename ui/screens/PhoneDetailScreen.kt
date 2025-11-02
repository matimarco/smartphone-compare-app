package ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import model.Phone

@Composable
fun PhoneDetailScreen(phone: Phone) {
    Column(Modifier.padding(24.dp)) {
        Text(
            text = "${phone.brand} ${phone.model}",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(12.dp))
        Text(text = "Precio: $${phone.price}")
        Spacer(Modifier.height(8.dp))
        Text(text = "Puntuación: ${phone.score}")
    }
}
