package com.example.shopwise_android.ui.detials

import android.content.Intent
import android.os.Bundle
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.example.shopwise_android.R
import com.example.shopwise_android.model.ProductRecommendation
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class ProductDetailsBottomSheet :
    BottomSheetDialogFragment() {

    companion object {

        private const val PRODUCT_KEY = "product"

        fun newInstance(
            product: ProductRecommendation
        ): ProductDetailsBottomSheet {

            val bundle = Bundle()

            bundle.putSerializable(
                PRODUCT_KEY,
                product
            )

            val fragment =
                ProductDetailsBottomSheet()

            fragment.arguments = bundle

            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.bottom_sheet_product,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(
            view,
            savedInstanceState
        )

        val product =
            arguments?.getSerializable(
                PRODUCT_KEY
            ) as? ProductRecommendation
                ?: return

        view.findViewById<TextView>(R.id.tvName)
            .text = product.name

        view.findViewById<TextView>(R.id.tvPrice)
            .text = product.price

        view.findViewById<TextView>(R.id.tvStore)
            .text = product.store

        view.findViewById<TextView>(R.id.tvRating)
            .text = "⭐ ${product.rating}"

        view.findViewById<TextView>(R.id.tvDescription)
            .text = product.description

        view.findViewById<TextView>(R.id.tvPros)
            .text = product.pros.joinToString(
            "\n"
        ) { "✓ $it" }

        view.findViewById<TextView>(R.id.tvCons)
            .text = product.cons.joinToString(
            "\n"
        ) { "✗ $it" }

        val btnShare =
            view.findViewById<Button>(
                R.id.btnShare
            )

        btnShare.setOnClickListener {

            val shareIntent = Intent(
                Intent.ACTION_SEND
            )

            shareIntent.type = "text/plain"

            shareIntent.putExtra(
                Intent.EXTRA_TEXT,
                """
            ${product.name}
            
            Price: ${product.price}
            Store: ${product.store}
            Rating: ${product.rating}
            """.trimIndent()
            )

            startActivity(
                Intent.createChooser(
                    shareIntent,
                    "Share Product"
                )
            )
        }

        val btnOpenProduct =
            view.findViewById<Button>(
                R.id.btnOpenProduct
            )

        btnOpenProduct.setOnClickListener {

            val query =
                product.name.replace(
                    " ",
                    "+"
                )

            val url =
                when {

                    product.store.contains(
                        "amazon",
                        true
                    ) ->
                        "https://www.amazon.in/s?k=$query"

                    product.store.contains(
                        "flipkart",
                        true
                    ) ->
                        "https://www.flipkart.com/search?q=$query"

                    else ->
                        "https://www.google.com/search?q=$query"
                }

            val intent =
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
                )

            startActivity(intent)
        }
    }
}