package com.example.newsapp.data.repository

import android.util.Log
import androidx.lifecycle.LiveData
import com.example.newsapp.data.api.RetrofitInstance
import com.example.newsapp.data.database.ArticleDao
import com.example.newsapp.data.model.Article
import com.example.newsapp.data.model.ArticleDto
import com.example.newsapp.data.model.NewsResponse
import retrofit2.Response

class NewsRepository(private val articleDao: ArticleDao) {

    private val apiKey = "19b109559a774c7b92777168e74aa799"

    companion object {
        private const val TAG = "NewsRepository"
    }

    suspend fun getTopHeadlines(category: String): Response<NewsResponse> {
        Log.d(TAG, "Fetching news: country=us, category=$category, apiKey=${apiKey.take(8)}...")

        return try {
            RetrofitInstance.api.getTopHeadlines(
                country = "us",
                category = category,
                apiKey = apiKey
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching headlines", e)
            throw e
        }
    }

    suspend fun searchNews(query: String): Response<NewsResponse> {
        return RetrofitInstance.api.searchNews(query = query, apiKey = apiKey)
    }

    suspend fun saveArticle(article: Article) {
        articleDao.insertArticle(article)
    }

    fun getSavedArticles(): LiveData<List<Article>> {
        return articleDao.getAllArticles()
    }

    suspend fun deleteArticle(article: Article) {
        articleDao.deleteArticle(article)
    }

    fun ArticleDto.toArticle(category: String = "general"): Article {
        return Article(
            author = this.author,
            title = this.title,
            description = this.description,
            url = this.url,
            urlToImage = this.urlToImage,
            publishedAt = this.publishedAt,
            content = this.content,
            category = category
        )
    }
}
