package com.example.modoguardian.data.remote

import com.example.modoguardian.data.model.CamaraDto
import com.example.modoguardian.data.model.Post
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("/posts") suspend fun getPosts(): List<Post>
    @POST("/posts") suspend fun createPost(@Body post: Post): Post
    @PUT("/posts/{id}") suspend fun updatePost(@Path("id") id: String, @Body post: Post): Post
    @DELETE("/posts/{id}") suspend fun deletePost(@Path("id") id: String): Response<Unit>
    @GET("/camaras") suspend fun getCamaras(): List<CamaraDto>
}