package com.example.tp_32_securite.network

import com.example.tp_32_securite.model.Photo
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PhotoApi {
    @GET("photos")
    fun getPhotos(): Call<List<Photo>>

    @GET("photos/{id}")
    fun getPhotoById(@Path("id") id: Int): Call<Photo>

    @GET("photos")
    fun getPhotosByAlbum(@Query("albumId") albumId: Int): Call<List<Photo>>

    @GET("albums/{id}/photos")
    fun getAlbumPhotos(@Path("id") albumId: Int): Call<List<Photo>>
}
