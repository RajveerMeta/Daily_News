package com.example.dailynews.data.model

import com.google.gson.annotations.SerializedName

data class NewsResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("totalResults")
    val totalResults: Int?,

    @SerializedName("results")
    val results: List<com.example.dailynews.data.model.Article>?,

    @SerializedName("nextPage")
    val nextPage: String?
)