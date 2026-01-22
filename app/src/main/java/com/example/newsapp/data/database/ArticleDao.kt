package com.example.newsapp.data.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.newsapp.data.model.Article

@Dao
interface ArticleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: Article)

    @Query("SELECT * FROM articles WHERE category = :category")
    fun getArticlesByCategory(category: String): LiveData<List<Article>>

    @Query("SELECT * FROM articles")
    fun getAllArticles(): LiveData<List<Article>>

    @Delete
    suspend fun deleteArticle(article: Article)

    @Query("DELETE FROM articles")
    suspend fun deleteAllArticles()
}