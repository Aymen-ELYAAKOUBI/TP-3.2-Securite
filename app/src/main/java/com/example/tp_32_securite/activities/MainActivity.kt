package com.example.tp_32_securite.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tp_32_securite.R
import com.example.tp_32_securite.adapter.PhotoAdapter
import com.example.tp_32_securite.model.Photo
import com.example.tp_32_securite.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var btnLoadPhotos: Button
    private lateinit var btnSearch: Button
    private lateinit var etAlbumId: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var tvMessage: TextView
    private lateinit var recyclerViewPhotos: RecyclerView
    private lateinit var photoAdapter: PhotoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupRecyclerView()
        setupListeners()
    }

    private fun initViews() {
        btnLoadPhotos = findViewById(R.id.btnLoadPhotos)
        btnSearch = findViewById(R.id.btnSearch)
        etAlbumId = findViewById(R.id.etAlbumId)
        progressBar = findViewById(R.id.progressBar)
        tvMessage = findViewById(R.id.tvMessage)
        recyclerViewPhotos = findViewById(R.id.recyclerViewPhotos)
    }

    private fun setupRecyclerView() {
        photoAdapter = PhotoAdapter(emptyList()) { photo ->
            val intent = Intent(this, PhotoDetailActivity::class.java).apply {
                putExtra("PHOTO_ID", photo.id)
                putExtra("PHOTO_OBJECT", photo)
            }
            startActivity(intent)
        }
        recyclerViewPhotos.layoutManager = GridLayoutManager(this, 2)
        recyclerViewPhotos.adapter = photoAdapter
    }

    private fun setupListeners() {
        btnLoadPhotos.setOnClickListener {
            loadAllPhotos()
        }

        btnSearch.setOnClickListener {
            val albumIdStr = etAlbumId.text.toString().trim()
            if (albumIdStr.isEmpty()) {
                etAlbumId.error = "Veuillez saisir un identifiant d'album"
                return@setOnClickListener
            }
            val albumId = albumIdStr.toIntOrNull()
            if (albumId == null || albumId <= 0) {
                etAlbumId.error = "Veuillez saisir un entier positif"
                return@setOnClickListener
            }
            loadPhotosByAlbum(albumId)
        }
    }

    private fun loadAllPhotos() {
        showLoading(true)
        RetrofitClient.api.getPhotos().enqueue(object : Callback<List<Photo>> {
            override fun onResponse(call: Call<List<Photo>>, response: Response<List<Photo>>) {
                showLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    val photos = response.body()!!
                    photoAdapter.updateData(photos)
                    tvMessage.visibility = View.GONE
                } else {
                    showError("Erreur lors du chargement: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<List<Photo>>, t: Throwable) {
                showLoading(false)
                showError("Erreur réseau: ${t.localizedMessage}")
            }
        })
    }

    private fun loadPhotosByAlbum(albumId: Int) {
        showLoading(true)
        RetrofitClient.api.getPhotosByAlbum(albumId).enqueue(object : Callback<List<Photo>> {
            override fun onResponse(call: Call<List<Photo>>, response: Response<List<Photo>>) {
                showLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    val photos = response.body()!!
                    photoAdapter.updateData(photos)
                    tvMessage.visibility = View.GONE
                    if (photos.isEmpty()) {
                        Toast.makeText(this@MainActivity, "Aucune photo trouvée pour cet album", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    showError("Erreur lors du filtrage: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<List<Photo>>, t: Throwable) {
                showLoading(false)
                showError("Erreur réseau: ${t.localizedMessage}")
            }
        })
    }

    private fun showLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnLoadPhotos.isEnabled = !isLoading
        btnSearch.isEnabled = !isLoading
    }

    private fun showError(message: String) {
        tvMessage.visibility = View.VISIBLE
        tvMessage.text = message
    }
}
