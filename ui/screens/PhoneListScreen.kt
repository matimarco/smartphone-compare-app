package com.example.repocompare.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.repocompare.model.Phone
import com.example.repocompare.viewmodel.PhoneUiState
import com.example.repocompare.viewmodel.PhoneViewModel

@Composable
fun PhoneListScreen(
    viewModel: PhoneViewModel,
    onPhoneClick: (Phone) -> Unit,
    onCompareClick: (Phone, Phone) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedPhone1 by viewModel.selectedPhone1.collectAsState()
    val selectedPhone2 by viewModel.selectedPhone2.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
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
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header con búsqueda
                    SearchBar(
                        searchQuery = searchQuery,
                        onSearchChange = { viewModel.updateSearchQuery(it) }
                    )

                    // Lista de teléfonos
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        val filteredPhones = viewModel.getFilteredPhones()
                        if (filteredPhones.isEmpty()) {
                            item {
                                Text(
                                    "No se encontraron teléfonos",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        } else {
                            items(
                                filteredPhones,
                                key = { phone -> phone.getIdAsString() }
                            ) { phone ->
                                val isSelected1 = selectedPhone1?.getIdAsString() == phone.getIdAsString()
                                val isSelected2 = selectedPhone2?.getIdAsString() == phone.getIdAsString()

                                PhoneItem(
                                    phone = phone,
                                    isSelected = isSelected1 || isSelected2,
                                    selectionNumber = when {
                                        isSelected1 -> 1
                                        isSelected2 -> 2
                                        else -> 0
                                    },
                                    onClick = { viewModel.selectPhone(phone) }
                                )
                            }
                        }
                    }

                    // Footer con botón comparar
                    if (selectedPhone1 != null && selectedPhone2 != null) {
                        CompareFooter(
                            phone1 = selectedPhone1!!,
                            phone2 = selectedPhone2!!,
                            onCompare = {
                                onCompareClick(selectedPhone1!!, selectedPhone2!!)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    TextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(12.dp)),
        placeholder = { Text("Buscar teléfono...") },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "Buscar")
        },
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                }
            }
        },
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    )
}

@Composable
fun PhoneItem(
    phone: Phone,
    isSelected: Boolean,
    selectionNumber: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface
            ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 4.dp
        ),
        border = if (isSelected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${phone.brand} ${phone.model}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )

                    if (isSelected) {
                        Surface(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = selectionNumber.toString(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Precio: \$${phone.price}")
                    Text(text = "Puntuación: ${phone.score}")
                }
            }
        }
    }
}

@Composable
fun CompareFooter(
    phone1: Phone,
    phone2: Phone,
    onCompare: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Comparación seleccionada:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${phone1.brand} ${phone1.model}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("vs", style = MaterialTheme.typography.labelSmall)
                Text(
                    text = "${phone2.brand} ${phone2.model}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = onCompare,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Ir a la Comparación")
            }
        }
    }
}
