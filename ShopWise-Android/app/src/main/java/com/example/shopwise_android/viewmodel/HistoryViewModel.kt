package com.example.shopwise_android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopwise_android.model.SearchHistory
import com.example.shopwise_android.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HistoryViewModel : ViewModel() {

    private val _history =
        MutableStateFlow<List<SearchHistory>>(emptyList())

    val history: StateFlow<List<SearchHistory>>
        get() = _history

    fun loadHistory() {

        viewModelScope.launch {

            try {

                val response =
                    RetrofitClient.api.getHistory()

                _history.value = response

            } catch (e: Exception) {

                e.printStackTrace()

            }
        }
    }
}