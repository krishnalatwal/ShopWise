package com.example.shopwise_android.ui.history

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.shopwise_android.R
import com.example.shopwise_android.viewmodel.HistoryViewModel
import kotlinx.coroutines.launch

class HistoryActivity : AppCompatActivity() {

    private val viewModel: HistoryViewModel by viewModels()

    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_history)

        adapter = HistoryAdapter(
            emptyList()
        ) { selectedHistory ->

            val intent = Intent()

            intent.putExtra(
                "search_query",
                selectedHistory.query
            )

            setResult(RESULT_OK, intent)

            finish()
        }

        val recyclerView =
            findViewById<RecyclerView>(R.id.rvHistory)

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter = adapter

        lifecycleScope.launch {

            viewModel.history.collect {

                adapter.updateData(it)

            }
        }

        viewModel.loadHistory()
    }
}