package com.example.hallisanthedigital1.ui

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.hallisanthedigital1.R
import com.example.hallisanthedigital1.data.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream
import java.util.UUID

class UploadActivity : AppCompatActivity() {

    private lateinit var ivPreview: ImageView
    private lateinit var tvImageHint: TextView
    private lateinit var btnPickImage: Button
    private lateinit var etName: EditText
    private lateinit var etPrice: EditText
    private lateinit var etCategory: EditText
    private lateinit var etPhone: EditText
    private lateinit var btnUpload: Button
    private lateinit var progressBar: ProgressBar
    private var selectedImageBase64: String = ""
    private val db = FirebaseFirestore.getInstance()

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, it)
            val compressed = compressBitmap(bitmap)
            selectedImageBase64 = bitmapToBase64(compressed)
            ivPreview.setImageBitmap(compressed)
            tvImageHint.visibility = View.GONE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload)

        ivPreview = findViewById(R.id.ivPreview)
        tvImageHint = findViewById(R.id.tvImageHint)
        btnPickImage = findViewById(R.id.btnPickImage)
        etName = findViewById(R.id.etName)
        etPrice = findViewById(R.id.etPrice)
        etCategory = findViewById(R.id.etCategory)
        etPhone = findViewById(R.id.etPhone)
        btnUpload = findViewById(R.id.btnUpload)
        progressBar = findViewById(R.id.progressBar)

        btnPickImage.setOnClickListener { pickImage.launch("image/*") }
        ivPreview.setOnClickListener { pickImage.launch("image/*") }
        btnUpload.setOnClickListener { uploadProduct() }
    }

    private fun compressBitmap(bitmap: Bitmap): Bitmap {
        val maxSize = 400
        val ratio = minOf(
            maxSize.toFloat() / bitmap.width,
            maxSize.toFloat() / bitmap.height
        )
        val width = (bitmap.width * ratio).toInt()
        val height = (bitmap.height * ratio).toInt()
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 60, stream)
        return Base64.encodeToString(stream.toByteArray(), Base64.DEFAULT)
    }

    private fun uploadProduct() {
        val name = etName.text.toString().trim()
        val price = etPrice.text.toString().trim()
        val category = etCategory.text.toString().trim()
        val phone = etPhone.text.toString().trim()

        if (name.isEmpty() || price.isEmpty() ||
            category.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill all fields",
                Toast.LENGTH_SHORT).show()
            return
        }
        if (selectedImageBase64.isEmpty()) {
            Toast.makeText(this, "Please select a photo",
                Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnUpload.isEnabled = false

        val product = Product(
            id = UUID.randomUUID().toString(),
            name = name,
            price = price,
            category = category,
            imageBase64 = selectedImageBase64,
            sellerPhone = phone,
            sellerId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        )

        db.collection("products")
            .document(product.id)
            .set(product)
            .addOnSuccessListener {
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Product uploaded!",
                    Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                progressBar.visibility = View.GONE
                btnUpload.isEnabled = true
                Toast.makeText(this, "Failed: ${it.message}",
                    Toast.LENGTH_LONG).show()
            }
    }
}