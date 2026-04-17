package com.example.dailynews.data.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import com.example.dailynews.data.model.NewsResponse

interface ApiService {
    @GET("latest")
    suspend fun getLatestNews(
        @Query("apikey") apiKey: String,
        @Query("language") language: String = "en",
        @Query("country") country: String = "in",
        @Query("size") size: Int = 10,
        @Query("page") nextPage: String? = null
    ): Response<NewsResponse>
}