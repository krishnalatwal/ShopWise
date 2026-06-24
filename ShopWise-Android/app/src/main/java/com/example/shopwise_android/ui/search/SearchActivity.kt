package com.example.shopwise_android.ui.search

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.shopwise_android.R
import com.example.shopwise_android.model.SearchRequest
import com.example.shopwise_android.network.RetrofitClient
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class SearchActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val btnSearch = findViewById<Button>(R.id.btnSearch)

        btnSearch.setOnClickListener {
            val query = etSearch.text.toString()
            if (query.isNotEmpty()) {
                performSearch(query)
            }
        }

        findViewById<Chip>(R.id.chipLaptop).setOnClickListener {
            etSearch.setText("best gaming laptop under 70000")
            performSearch("best gaming laptop under 70000")
        }

        findViewById<Chip>(R.id.chipPhone).setOnClickListener {
            etSearch.setText("best phone under 50000")
            performSearch("best phone under 50000")
        }
    }

    private fun performSearch(query: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.searchProducts(SearchRequest(query))
                Log.d("API_TEST", "Success! Found ${response.products.size} products.")
                // TODO: Pass response.products to your RecyclerView Adapter
            } catch (e: Exception) {
                Log.e("API_TEST", "Connection Failed: ${e.message}")
            }
        }
    }
}