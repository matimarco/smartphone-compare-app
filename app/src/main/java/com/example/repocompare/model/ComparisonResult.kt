package com.example.repocompare.model

data class ComparisonCategory(
    val name: String,
    val phone1Value: String,
    val phone2Value: String
)

data class ComparisonResult(
    val winner: String? = null, // nombre del modelo ganador
    val categories: List<ComparisonCategory>? = null,
    val recommendation: String? = null
)
