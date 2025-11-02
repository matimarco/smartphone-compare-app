package com.example.repocompare.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.FloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.repocompare.model.Phone
import com.example.repocompare.viewmodel.PhoneUiState
import com.example.repocompare.viewmodel.PhoneViewModel

@Composable
fun PhoneListScreen(
    viewModel: PhoneViewModel,
    selectingSecond: Boolean = false,
    firstPhoneId: String = "",
    onPhoneClick: (Phone) -> Unit = {},
    onCompareClick: (Phone, Phone) -> Unit = { _, _ -> }
) {
    val state by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedPhone1 by viewModel.selectedPhone1.collectAsState()
    val selectedPhone2 by viewModel.selectedPhone2.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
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
                        onSearchChange = { viewModel.updateSearchQuery(it) },
                        selectingSecond = selectingSecond
                    )

                    // Lista de teléfonos
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        val filteredPhones = viewModel.getFilteredPhones().sortedWith(compareBy {
                            when {
                                it.getIdAsString() == selectedPhone1?.getIdAsString() -> 0
                                it.getIdAsString() == selectedPhone2?.getIdAsString() -> 1
                                else -> 2
                            }
                        })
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
                                    onClick = { onPhoneClick(phone) }
                                )
                            }
                        }
                    }

                }
            }
        }

        // Floating Action Button for comparison (only show when not selecting second phone)
        if (!selectingSecond && selectedPhone1 != null && selectedPhone2 != null) {
            FloatingActionButton(
                onClick = { onCompareClick(selectedPhone1!!, selectedPhone2!!) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Text("Comparar")
            }
        }
    }
}

@Composable
fun SearchBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectingSecond: Boolean = false
) {
    TextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(12.dp)),
        placeholder = {
            Text(if (selectingSecond) "Buscar segundo teléfono para comparar..." else "Buscar teléfono...")
        },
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
            )
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                } else {
                    Modifier
                }
            ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 16.dp else 4.dp
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "${phone.brand} ${phone.model}",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Seleccionado",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }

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
                    Text(text = "Precio: $${phone.price}")
                    phone.score?.let {
                        Text(text = "Puntuación: $it")
                    }
                }
            }
        }
    }
}

