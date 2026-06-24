package com.example.shopwise_android

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.shopwise_android.ui.adapter.ProductAdapter
import com.example.shopwise_android.ui.detials.ProductDetailsBottomSheet
import com.example.shopwise_android.ui.history.HistoryActivity
import com.example.shopwise_android.viewmodel.SearchViewModel
import com.google.android.material.chip.Chip
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: SearchViewModel by viewModels()

    private val historyLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if(result.resultCode == RESULT_OK){

                val query =
                    result.data?.getStringExtra(
                        "search_query"
                    )

                query?.let {

                    etSearch.setText(it)

                    viewModel.search(it)

                }
            }
        }

    private lateinit var adapter: ProductAdapter
    private lateinit var etSearch: TextInputEditText


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

//        enableEdgeToEdge()
        android.util.Log.d("SHOPWISE", "Before setContentView")

        setContentView(R.layout.activity_main)

        android.util.Log.d("SHOPWISE", "After setContentView")

        etSearch =
            findViewById(R.id.etSearch)

        val btnSearch = findViewById<Button>(R.id.btnSearch)

        adapter = ProductAdapter(
            emptyList()
        ) { product ->

            val sheet =
                ProductDetailsBottomSheet
                    .newInstance(product)

            sheet.show(
                supportFragmentManager,
                "PRODUCT_DETAILS"
            )
        }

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
                    "4.5",
                    "This is a test product"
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

                historyLauncher.launch(
                    Intent(
                        this,
                        HistoryActivity::class.java
                    )
                )
            }

    }
}