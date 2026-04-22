package com.example.gestoviagem01.data

import com.google.gson.annotations.SerializedName

data class Product(
    @SerializedName("id")
    val id: Int,
    @SerializedName("title")
    val title: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("price")
    val price: Double,
    @SerializedName("images")
    val images: List<String>
)
