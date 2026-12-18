package com.example.tp_32_securite.activities

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.tp_32_securite.R
import com.example.tp_32_securite.model.Photo
import com.example.tp_32_securite.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PhotoDetailActivity : AppCompatActivity() {

    private lateinit var imageViewDetail: ImageView
    private lateinit var tvDetailTitle: TextView
    private lateinit var tvDetailPhotoId: TextView
    private lateinit var tvDetailAlbumId: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_photo_detail)

        imageViewDetail = findViewById(R.id.imageViewDetail)
        tvDetailTitle = findViewById(R.id.tvDetailTitle)
        tvDetailPhotoId = findViewById(R.id.tvDetailPhotoId)
        tvDetailAlbumId = findViewById(R.id.tvDetailAlbumId)

        ViewCompat.setOnApplyWindowInsetsListener(imageViewDetail.parent as android.view.View) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Détail de la photo"

        val photo = intent.getSerializableExtra("PHOTO_OBJECT") as? Photo
        val photoId = intent.getIntExtra("PHOTO_ID", -1)

        if (photo != null) {
            displayPhoto(photo)
        } else if (photoId != -1) {
            fetchPhotoDetails(photoId)
        }
    }

    private fun displayPhoto(photo: Photo) {
        tvDetailTitle.text = photo.title
        tvDetailPhotoId.text = photo.id.toString()
        tvDetailAlbumId.text = photo.albumId.toString()

        Glide.with(this)
            .load(photo.url.ifEmpty { photo.thumbnailUrl })
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .into(imageViewDetail)
    }

    private fun fetchPhotoDetails(id: Int) {
        RetrofitClient.api.getPhotoById(id).enqueue(object : Callback<Photo> {
            override fun onResponse(call: Call<Photo>, response: Response<Photo>) {
                if (response.isSuccessful && response.body() != null) {
                    displayPhoto(response.body()!!)
                }
            }

            override fun onFailure(call: Call<Photo>, t: Throwable) {
                // handle failure
            }
        })
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
