package com.example.dailynews.data.repository

import androidx.lifecycle.LiveData
import com.example.dailynews.data.local.ArticleDao
import com.example.dailynews.data.model.Article
import com.example.dailynews.data.network.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NewsRepository(
    private val apiService: ApiService,
    private val articleDao: ArticleDao
) {
    val allArticles: LiveData<List<Article>> = articleDao.getAllArticles()

    suspend fun fetchLatestNews(apiKey: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getLatestNews(apiKey)

                if (response.isSuccessful && response.body() != null) {

                    val articles = response.body()?.results ?: emptyList()

                    val validArticles = articles.filter {
                        it.articleId.isNotEmpty() &&
                                !it.title.isNullOrEmpty()
                    }

                    articleDao.deleteAllArticles()
                    articleDao.insertArticles(validArticles)

                    Result.success(Unit)

                } else {
                    Result.failure(
                        Exception("Failed: ${response.code()} - ${response.message()}")
                    )
                }

            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}