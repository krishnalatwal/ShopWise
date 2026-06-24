package com.example.shopwise_android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopwise_android.model.SearchRequest
import com.example.shopwise_android.model.SearchResponse
import com.example.shopwise_android.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {

    private val _response =
        MutableStateFlow<SearchResponse?>(null)

    val response: StateFlow<SearchResponse?> =
        _response

    fun search(query: String) {

        viewModelScope.launch {

            try {

                val result =
                    RetrofitClient.api.searchProducts(
                        SearchRequest(query)
                    )

                _response.value = result

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}