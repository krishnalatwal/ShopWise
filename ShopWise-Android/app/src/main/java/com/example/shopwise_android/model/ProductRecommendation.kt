package com.example.shopwise_android.model

import java.io.Serializable

data class ProductRecommendation(
    val name: String,
    val price: String,
    val store: String,
    val pros: List<String>,
    val cons: List<String>,
    val rating: String,
    val description: String
) : Serializable