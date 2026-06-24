package com.example.shopwise_android.ui.history

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.shopwise_android.R
import com.example.shopwise_android.model.SearchHistory

class HistoryAdapter(
    private var historyList: List<SearchHistory>,
    private val onItemClick: (SearchHistory) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    inner class HistoryViewHolder(
        view: View
    ) : RecyclerView.ViewHolder(view) {

        val tvQuery: TextView =
            view.findViewById(R.id.tvQuery)

        val tvDate: TextView =
            view.findViewById(R.id.tvDate)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HistoryViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_history,
                parent,
                false
            )

        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: HistoryViewHolder,
        position: Int
    ) {

        val item = historyList[position]

        holder.tvQuery.text = item.query
        holder.tvDate.text = item.searchedAt

        holder.itemView.setOnClickListener {

            onItemClick(item)

        }
    }

    override fun getItemCount() =
        historyList.size

    fun updateData(
        newData: List<SearchHistory>
    ) {
        historyList = newData
        notifyDataSetChanged()
    }
}