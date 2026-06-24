package com.example.shopwise_android.network

import com.example.shopwise_android.model.SearchHistory
import com.example.shopwise_android.model.SearchRequest
import com.example.shopwise_android.model.SearchResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @POST("api/search")
    suspend fun searchProducts(
        @Body request: SearchRequest
    ): SearchResponse


    @GET("api/history")
    suspend fun getHistory(): List<SearchHistory>
}