package com.example.repocompare.model

import java.util.UUID

data class Phone(
    val id: String?,
    val brand: String,
    val model: String,
    val price: Double,
    val score: Float
) {
    private val generatedId: String by lazy {
        id ?: UUID.randomUUID().toString()
    }

    fun getIdAsString(): String = generatedId
}