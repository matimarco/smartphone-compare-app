package com.example.repocompare.network

import com.example.repocompare.model.Phone
import retrofit2.http.GET
import retrofit2.http.Query

interface PhoneApiService {
    @GET("/phones")
    suspend fun getPhones(): List<Phone>

    @GET("/phones/compare")
    suspend fun comparePhones(
        @Query("id1") id1: Int,
        @Query("id2") id2: Int
    ): Any // Puedes definir un modelo más adelante
}
