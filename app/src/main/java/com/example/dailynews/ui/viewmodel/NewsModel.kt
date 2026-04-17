package com.example.dailynews.ui.viewmodel

data class NewsModel(
    val title: String,
    val description: String,
    val imageResId: Int,
    val time: String,
    val source: String = "BBC News"
)