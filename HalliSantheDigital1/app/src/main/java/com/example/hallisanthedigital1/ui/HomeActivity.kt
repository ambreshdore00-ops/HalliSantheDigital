package com.example.hallisanthedigital1.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.hallisanthedigital1.R
import com.example.hallisanthedigital1.data.Product
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.Button

class HomeActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProductAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var fabUpload: FloatingActionButton
    private lateinit var searchView: SearchView
    private lateinit var btnLogout: Button
    private val db = FirebaseFirestore.getInstance()
    private val productList = mutableListOf<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        tvEmpty = findViewById(R.id.tvEmpty)
        fabUpload = findViewById(R.id.fabUpload)
        searchView = findViewById(R.id.searchView)
        btnLogout = findViewById(R.id.btnLogout)

        setupRecyclerView()
        loadProducts()

        fabUpload.setOnClickListener {
            startActivity(Intent(this, UploadActivity::class.java))
        }

        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = true
            override fun onQueryTextChange(newText: String?): Boolean {
                filterProducts(newText ?: "")
                return true
            }
        })
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(productList) { product ->
            val intent = Intent(this, ProductDetailActivity::class.java)
            intent.putExtra("name", product.name)
            intent.putExtra("price", product.price)
            intent.putExtra("category", product.category)
            intent.putExtra("phone", product.sellerPhone)
            intent.putExtra("image", product.imageBase64)
            startActivity(intent)
        }
        recyclerView.layoutManager = GridLayoutManager(this, 2)
        recyclerView.adapter = adapter
    }

    private fun loadProducts() {
        progressBar.visibility = View.VISIBLE
        db.collection("products")
            .addSnapshotListener { snapshot, _ ->
                progressBar.visibility = View.GONE
                productList.clear()
                if (snapshot != null && !snapshot.isEmpty) {
                    for (doc in snapshot.documents) {
                        val product = doc.toObject(Product::class.java)
                        if (product != null) productList.add(product)
                    }
                    tvEmpty.visibility = View.GONE
                } else {
                    tvEmpty.visibility = View.VISIBLE
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun filterProducts(query: String) {
        val filtered = productList.filter {
            it.name.contains(query, ignoreCase = true)
        }
        adapter.updateList(filtered)
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }
}