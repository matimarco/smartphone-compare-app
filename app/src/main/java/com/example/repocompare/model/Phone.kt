package com.example.repocompare.model

import com.google.gson.annotations.SerializedName
import java.util.UUID

data class Phone(
    val id: String? = null, // ID simple del backend
    val brand: String,
    val model: String,
    val price: Double,
    val battery: Int? = null, // mAh
    val camera: Int? = null, // MP
    val processor: String? = null,
    val ram: Int? = null, // GB
    val storage: Int? = null, // GB
    @SerializedName("screen_size") val screenSize: Double? = null, // pulgadas
    val resolution: String? = null,
    val os: String? = null,
    val score: Double? = null,
    @SerializedName("release_year") val releaseYear: Int? = null,
    @SerializedName("image_url") val imageUrl: String? = null
) {
    // Helper para obtener el ID como string (útil para navegación)
    // Usa ID del backend si está disponible, sino genera uno determinístico basado en el contenido
    fun getIdAsString(): String = 
        if (!id.isNullOrBlank()) {
            id
        } else {
            // UUID determinístico basado en brand + model para consistencia
            UUID.nameUUIDFromBytes("${brand}_${model}".toByteArray()).toString()
        }
    
    // Helper para obtener el ID como Int (compatibilidad con código existente)
    fun getIdAsInt(): Int = getIdAsString().hashCode()
}
