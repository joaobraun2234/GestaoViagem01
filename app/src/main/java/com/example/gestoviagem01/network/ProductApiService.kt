package com.example.gestoviagem01.network

import com.example.gestoviagem01.data.ProductResponse
import retrofit2.http.GET

interface ProductApiService {
    @GET("products")
    suspend fun getProducts(): ProductResponse
}
