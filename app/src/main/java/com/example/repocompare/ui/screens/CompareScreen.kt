package com.example.repocompare.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.repocompare.model.ComparisonResult
import com.example.repocompare.model.Phone
import com.example.repocompare.network.ApiClient
import com.example.repocompare.network.PhoneApiService
import android.util.Log

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(id1: String, id2: String?, phone1: Phone?, phone2: Phone?, onBack: () -> Unit, onAddSecondPhone: () -> Unit) {
    var result by remember { mutableStateOf<ComparisonResult?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(id1, id2) {
        if (!id2.isNullOrEmpty()) {
            loading = true
            error = null
            result = null
            try {
                Log.d("CompareScreen", "Llamando API para comparar id1=$id1, id2=$id2")
                val api = ApiClient.retrofit.create(PhoneApiService::class.java)
                result = api.comparePhones(id1, id2)
                Log.d("CompareScreen", "Comparación exitosa: ${result?.winner}")
                Log.d("CompareScreen", "Categorías recibidas: ${result?.categories?.size ?: 0}")
                result?.categories?.forEach { cat ->
                    Log.d("CompareScreen", "  - ${cat.name}: ${cat.phone1Value} vs ${cat.phone2Value}")
                }
            } catch (e: Exception) {
                Log.e("CompareScreen", "Error al comparar: ${e.message}", e)
                error = "Error al comparar teléfonos: ${e.message ?: e.javaClass.simpleName}"
            } finally {
                loading = false
            }
        } else {
            loading = false
            error = null
            result = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Comparar Teléfonos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                error != null -> {
                    Column(
                        Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(error ?: "Error desconocido", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onBack) {
                            Text("Volver")
                        }
                    }
                }
                phone2 == null -> {
                    // Single phone view - show phone details and add second phone option
                    phone1?.let { p1 ->
                        SinglePhoneView(p1, onAddSecondPhone)
                    }
                }
                result != null -> {
                    phone1?.let { p1 -> phone2?.let { p2 ->
                        ComparisonResultView(result!!, p1, p2)
                    } }
                }
            }
        }
    }
}

@Composable
fun SinglePhoneView(phone: Phone, onAddSecondPhone: () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            // Selected phone display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = phone.brand,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = phone.model,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$${phone.price}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${phone.score}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                // Add second phone button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onAddSecondPhone() },
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp), // Match the height of the phone card
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.Phone,
                                contentDescription = "Agregar teléfono",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Agregar teléfono\npara comparar",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Phone specifications
        item {
            PhoneSpecificationsView(phone)
        }
    }
}

@Composable
fun PhoneSpecificationsView(phone: Phone) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Especificaciones",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Display specifications in a grid-like layout
            val specs = listOf(
                "Batería" to "${phone.battery ?: "N/A"} mAh",
                "Cámara" to "${phone.camera ?: "N/A"} MP",
                "Procesador" to (phone.processor ?: "N/A"),
                "RAM" to "${phone.ram ?: "N/A"} GB",
                "Almacenamiento" to "${phone.storage ?: "N/A"} GB",
                "Pantalla" to "${phone.screenSize ?: "N/A"}\"",
                "Resolución" to (phone.resolution ?: "N/A"),
                "SO" to (phone.os ?: "N/A"),
                "Año" to "${phone.releaseYear ?: "N/A"}"
            )

            specs.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    row.forEach { (label, value) ->
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    // Fill empty space if odd number
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun ComparisonResultView(result: ComparisonResult, phone1: Phone, phone2: Phone) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            // Títulos de los teléfonos en dos columnas mejoradas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = phone1.brand,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = phone1.model,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$${phone1.price}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${phone1.score}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
                
                Card(
                    modifier = Modifier.weight(1f),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = phone2.brand,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = phone2.model,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$${phone2.price}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${phone2.score}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }
        
        // Comparación por categorías del backend
        items(result.categories?.size ?: 0) { index ->
            result.categories?.get(index)?.let { category ->
                ComparisonCategoryRow(
                    categoryName = category.name,
                    phone1Value = category.phone1Value,
                    phone2Value = category.phone2Value,
                    phone1Name = "${phone1.brand} ${phone1.model}",
                    phone2Name = "${phone2.brand} ${phone2.model}"
                )
            }
        }
        
        // Características adicionales desde los modelos Phone
        item {
            AdditionalFeaturesComparison(phone1, phone2)
        }
        
        // Recomendación final
        item {
            if (!result.recommendation.isNullOrBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Recomendación Final",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = result.recommendation,
                            style = MaterialTheme.typography.bodyLarge,
                            lineHeight = MaterialTheme.typography.bodyLarge.fontSize * 1.5,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ComparisonCategoryRow(
    categoryName: String,
    phone1Value: String,
    phone2Value: String,
    phone1Name: String,
    phone2Name: String
) {
    val winner = determineWinner(categoryName, phone1Value, phone2Value)
    val icon = getIconForCategory(categoryName)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (winner > 0) 2.dp else 1.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Título de la categoría con ícono
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = categoryName,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            // Comparación lado a lado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Columna teléfono 1
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (winner == 1) 
                            MaterialTheme.colorScheme.primaryContainer 
                        else 
                            MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (winner == 1) 4.dp else 1.dp
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = phone1Value,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (winner == 1) 
                                    MaterialTheme.colorScheme.onPrimaryContainer 
                                else 
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (winner == 1) {
                                Spacer(Modifier.height(4.dp))
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = "Mejor",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
                
                // Columna teléfono 2
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (winner == 2) 
                            MaterialTheme.colorScheme.secondaryContainer 
                        else 
                            MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (winner == 2) 4.dp else 1.dp
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = phone2Value,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (winner == 2) 
                                    MaterialTheme.colorScheme.onSecondaryContainer 
                                else 
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (winner == 2) {
                                Spacer(Modifier.height(4.dp))
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.secondary
                                ) {
                                    Text(
                                        text = "Mejor",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun getIconForCategory(categoryName: String): ImageVector {
    val lower = categoryName.lowercase()
    return when {
        lower.contains("batería") || lower.contains("battery") -> Icons.Default.Phone
        lower.contains("cámara") || lower.contains("camera") || lower.contains("foto") -> Icons.Default.Star
        lower.contains("procesador") || lower.contains("proces") || lower.contains("cpu") || lower.contains("rendimiento") -> Icons.Default.Settings
        lower.contains("almacenamiento") || lower.contains("storage") || lower.contains("memoria") -> Icons.Default.Settings
        lower.contains("pantalla") || lower.contains("display") || lower.contains("screen") -> Icons.Default.Phone
        lower.contains("precio") || lower.contains("price") -> Icons.Default.Star
        lower.contains("puntuación") || lower.contains("score") || lower.contains("rating") -> Icons.Default.Star
        else -> Icons.Default.Star
    }
}

// Función auxiliar para determinar el ganador de cada categoría
// Retorna: 1 si phone1 gana, 2 si phone2 gana, 0 si empate o no se puede determinar
fun determineWinner(categoryName: String, phone1Value: String, phone2Value: String): Int {
    // Intentar comparar numéricamente si es posible
    try {
        val val1 = phone1Value.replace(Regex("[^0-9.]"), "").toDoubleOrNull()
        val val2 = phone2Value.replace(Regex("[^0-9.]"), "").toDoubleOrNull()
        
        if (val1 != null && val2 != null) {
            // Para algunos campos, más alto es mejor, para otros más bajo
            return when {
                categoryName.contains("precio", ignoreCase = true) ||
                categoryName.contains("price", ignoreCase = true) -> {
                    // Precio más bajo es mejor
                    if (val1 < val2) 1 else if (val2 < val1) 2 else 0
                }
                else -> {
                    // Para el resto, más alto es mejor
                    if (val1 > val2) 1 else if (val2 > val1) 2 else 0
                }
            }
        }
    } catch (e: Exception) {
        // Si no se puede comparar numéricamente, comparar strings
    }
    
    // Comparación por texto (casos como "Alto", "Muy Alto", etc.)
    val lower1 = phone1Value.lowercase()
    val lower2 = phone2Value.lowercase()
    
    // Si son iguales, es empate
    if (lower1 == lower2) return 0
    
    // Comparar términos comunes
    val order = listOf("muy bajo", "bajo", "medio", "alto", "muy alto")
    val index1 = order.indexOfFirst { lower1.contains(it) }
    val index2 = order.indexOfFirst { lower2.contains(it) }
    
    if (index1 != -1 && index2 != -1) {
        return if (index1 > index2) 1 else if (index2 > index1) 2 else 0
    }
    
    // Si no se puede determinar, no hay ganador
    return 0
}

@Composable
fun AdditionalFeaturesComparison(phone1: Phone, phone2: Phone) {
    // Lista de características adicionales a mostrar
    val features = mutableListOf<Triple<String, String?, String?>>()
    
    // Batería
    if (phone1.battery != null || phone2.battery != null) {
        features.add(Triple("Batería", "${phone1.battery ?: "N/A"} mAh", "${phone2.battery ?: "N/A"} mAh"))
    }
    
    // Cámara
    if (phone1.camera != null || phone2.camera != null) {
        features.add(Triple("Cámara", "${phone1.camera ?: "N/A"} MP", "${phone2.camera ?: "N/A"} MP"))
    }
    
    // Procesador
    if (phone1.processor != null || phone2.processor != null) {
        features.add(Triple("Procesador", phone1.processor ?: "N/A", phone2.processor ?: "N/A"))
    }
    
    // RAM
    if (phone1.ram != null || phone2.ram != null) {
        features.add(Triple("RAM", "${phone1.ram ?: "N/A"} GB", "${phone2.ram ?: "N/A"} GB"))
    }
    
    // Almacenamiento
    if (phone1.storage != null || phone2.storage != null) {
        features.add(Triple("Almacenamiento", "${phone1.storage ?: "N/A"} GB", "${phone2.storage ?: "N/A"} GB"))
    }
    
    // Pantalla
    if (phone1.screenSize != null || phone2.screenSize != null) {
        features.add(Triple("Tamaño Pantalla", "${phone1.screenSize ?: "N/A"}\"", "${phone2.screenSize ?: "N/A"}\""))
    }
    
    // Resolución
    if (phone1.resolution != null || phone2.resolution != null) {
        features.add(Triple("Resolución", phone1.resolution ?: "N/A", phone2.resolution ?: "N/A"))
    }
    
    // SO
    if (phone1.os != null || phone2.os != null) {
        features.add(Triple("Sistema Operativo", phone1.os ?: "N/A", phone2.os ?: "N/A"))
    }
    
    // Año de lanzamiento
    if (phone1.releaseYear != null || phone2.releaseYear != null) {
        features.add(Triple("Año Lanzamiento", "${phone1.releaseYear ?: "N/A"}", "${phone2.releaseYear ?: "N/A"}"))
    }
    
    if (features.isNotEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            // Separador visual
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Especificaciones Técnicas",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp),
                color = MaterialTheme.colorScheme.primary
            )
            
            // Mostrar cada característica
            features.forEach { (name, value1, value2) ->
                ComparisonCategoryRow(
                    categoryName = name,
                    phone1Value = value1 ?: "N/A",
                    phone2Value = value2 ?: "N/A",
                    phone1Name = "",
                    phone2Name = ""
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
