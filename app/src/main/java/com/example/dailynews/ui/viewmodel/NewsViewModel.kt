package com.example.dailynews.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.dailynews.data.local.AppDatabase
import com.example.dailynews.data.model.Article
import com.example.dailynews.data.network.RetrofitClient
import com.example.dailynews.data.repository.NewsRepository
import kotlinx.coroutines.launch

class NewsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NewsRepository
    val articles: LiveData<List<Article>>

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    companion object {
        private const val API_KEY = "pub_5a327a874e4e4928b9bad55c63be8500"
    }

    init {
        val articleDao = AppDatabase.Companion.getDatabase(application).articleDao()
        repository = NewsRepository(RetrofitClient.apiService, articleDao)
        articles = repository.allArticles
        fetchNews()
    }

    fun fetchNews() {
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            val result = repository.fetchLatestNews(API_KEY)
            _isLoading.value = false

            result.onFailure { exception ->
                _error.value = exception.message ?: "Unknown error occurred"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}