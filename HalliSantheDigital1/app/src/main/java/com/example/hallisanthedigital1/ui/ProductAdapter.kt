package com.example.hallisanthedigital1.ui

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.hallisanthedigital1.data.Product
import com.example.hallisanthedigital1.databinding.ItemProductBinding

class ProductAdapter(
    private var products: List<Product>,
    private val onClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = products[position]
        holder.binding.tvName.text = product.name
        holder.binding.tvPrice.text = "₹${product.price}"
        holder.binding.tvCategory.text = product.category

        if (product.imageBase64.isNotEmpty()) {
            try {
                val bytes = Base64.decode(product.imageBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                holder.binding.ivProduct.setImageBitmap(bitmap)
            } catch (e: Exception) {
                holder.binding.ivProduct.setImageResource(
                    android.R.drawable.ic_menu_gallery
                )
            }
        }
        holder.binding.root.setOnClickListener { onClick(product) }
    }

    override fun getItemCount() = products.size

    fun updateList(newList: List<Product>) {
        products = newList
        notifyDataSetChanged()
    }
}