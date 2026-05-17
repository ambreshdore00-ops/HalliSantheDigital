package com.example.hallisanthedigital1.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.hallisanthedigital1.R

class ProductDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        val tvName = findViewById<TextView>(R.id.tvName)
        val tvPrice = findViewById<TextView>(R.id.tvPrice)
        val tvCategory = findViewById<TextView>(R.id.tvCategory)
        val ivProduct = findViewById<ImageView>(R.id.ivProduct)
        val btnCheckStock = findViewById<Button>(R.id.btnCheckStock)

        val name = intent.getStringExtra("name") ?: ""
        val price = intent.getStringExtra("price") ?: ""
        val category = intent.getStringExtra("category") ?: ""
        val phone = intent.getStringExtra("phone") ?: ""
        val imageBase64 = intent.getStringExtra("image") ?: ""

        tvName.text = name
        tvPrice.text = "₹$price"
        tvCategory.text = category

        if (imageBase64.isNotEmpty()) {
            try {
                val bytes = Base64.decode(imageBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ivProduct.setImageBitmap(bitmap)
            } catch (e: Exception) { }
        }

        btnCheckStock.setOnClickListener {
            val msg = "Hi! I saw '$name' on Halli-Santhe. Is it available?"
            val intent = Intent(Intent.ACTION_VIEW,
                Uri.parse("https://wa.me/$phone?text=${Uri.encode(msg)}"))
            startActivity(intent)
        }
    }
}