package com.example.shopwise_android.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.shopwise_android.R
import com.example.shopwise_android.model.ProductRecommendation

class ProductAdapter(
    private var products: List<ProductRecommendation>,
    private var onProductClick: (ProductRecommendation) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(view: View)
        : RecyclerView.ViewHolder(view) {

        val tvName: TextView =
            view.findViewById(R.id.tvName)

        val tvPrice: TextView =
            view.findViewById(R.id.tvPrice)

        val tvStore: TextView =
            view.findViewById(R.id.tvStore)

        val tvRating: TextView =
            view.findViewById(R.id.tvRating)

        val tvPros: TextView =
            view.findViewById(R.id.tvPros)

        val tvCons: TextView =
            view.findViewById(R.id.tvCons)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProductViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_product,
                parent,
                false
            )

        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ProductViewHolder,
        position: Int
    ) {

        val product = products[position]

        holder.tvName.text = product.name
        holder.tvPrice.text = product.price
        holder.tvStore.text = product.store
        holder.tvRating.text = "⭐ ${product.rating}"

        holder.itemView.setOnClickListener {

            onProductClick(product)

        }
//        holder.tvPros.text =
//            "✓ " + product.pros.joinToString("\n✓ ")
//
//        holder.tvCons.text =
//            "✗ " + product.cons.joinToString("\n✗ ")
    }

    override fun getItemCount() = products.size

    fun updateData(
        newProducts: List<ProductRecommendation>
    ) {
        products = newProducts
        notifyDataSetChanged()
    }
}