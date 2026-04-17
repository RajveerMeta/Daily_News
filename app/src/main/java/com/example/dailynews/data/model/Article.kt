package com.example.dailynews.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "articles")
data class Article(
    @PrimaryKey
    @SerializedName("article_id")
    val articleId: String,

    @SerializedName("title")
    val title: String?,

    @SerializedName("description")
    val description: String?,

    @SerializedName("image_url")
    val imageUrl: String?,

    @SerializedName("link")
    val link: String?,

    @SerializedName("pubDate")
    val pubDate: String?,

    @SerializedName("source_id")
    val sourceId: String?,

    @SerializedName("source_name")
    val sourceName: String?,

    @SerializedName("content")
    val content: String?
)