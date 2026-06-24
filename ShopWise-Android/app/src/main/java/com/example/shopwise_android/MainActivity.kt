package com.example.shopwise_android

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.shopwise_android.ui.adapter.ProductAdapter
import com.example.shopwise_android.ui.history.HistoryActivity
import com.example.shopwise_android.viewmodel.SearchViewModel
import com.google.android.material.chip.Chip
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: SearchViewModel by viewModels()

    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_main)

        val etSearch = findViewById<TextInputEditText>(R.id.etSearch)

        val btnSearch = findViewById<Button>(R.id.btnSearch)

        adapter = ProductAdapter(emptyList())

        val recyclerView =
            findViewById<RecyclerView>(R.id.rvProducts)

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter = adapter

        adapter.updateData(
            listOf(
                com.example.shopwise_android.model.ProductRecommendation(
                    "Test Product",
                    "₹999",
                    "Amazon",
                    listOf("Good quality"),
                    listOf("Limited stock"),
                    "4.5"
                )
            )
        )


        lifecycleScope.launch {

            viewModel.response.collect { response ->

                response?.let {

                    android.util.Log.d(
                        "SHOPWISE",
                        "Products received = ${it.products.size}"
                    )

                    adapter.updateData(
                        it.products
                    )
                }
            }
        }

        btnSearch.setOnClickListener {

            val query =
                etSearch.text.toString().trim()

            if(query.isNotEmpty()){

                viewModel.search(query)

            }

        }

        findViewById<Chip>(R.id.chipLaptop)
            .setOnClickListener {

                viewModel.search(
                    "best gaming laptop under 70000"
                )
            }

        findViewById<Chip>(R.id.chipPhone)
            .setOnClickListener {

                viewModel.search(
                    "best smartphone under 50000"
                )
            }

        findViewById<Chip>(R.id.chipSneakers)
            .setOnClickListener {

                viewModel.search(
                    "best sneakers under 10000"
                )
            }

        findViewById<Chip>(R.id.chipHeadphones)
            .setOnClickListener {

                viewModel.search(
                    "best headphones under 5000"
                )
            }

        findViewById<Button>(R.id.btnHistory)
            .setOnClickListener {

                startActivity(
                    Intent(
                        this,
                        HistoryActivity::class.java
                    )
                )
            }

    }
}