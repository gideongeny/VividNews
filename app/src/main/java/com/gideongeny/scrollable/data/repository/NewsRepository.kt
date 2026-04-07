package com.gideongeny.scrollable.data.repository

import com.gideongeny.scrollable.data.local.ArticleDao
import com.gideongeny.scrollable.data.local.ArticleEntity
import com.gideongeny.scrollable.data.remote.ArticleDto
import com.gideongeny.scrollable.data.remote.NewsApi
import com.gideongeny.scrollable.data.remote.NewsPagingSource
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class NewsRepository @Inject constructor(
    private val api: NewsApi,
    private val dao: ArticleDao,
    private val okHttpClient: OkHttpClient
) {
    fun getTopHeadlines(category: String): Flow<PagingData<ArticleEntity>> {
        val cat = if (category == "General") null else category.lowercase()
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { NewsPagingSource(api = api, category = cat) }
        ).flow
    }

    fun searchNews(query: String): Flow<PagingData<ArticleEntity>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { NewsPagingSource(api = api, query = query) }
        ).flow
    }

    // Local DB Operations for Library
    fun getSavedArticles(): Flow<List<ArticleEntity>> = dao.getSavedArticles()
    
    suspend fun saveArticle(article: ArticleEntity) {
        var htmlContent: String? = null
        try {
            withContext(Dispatchers.IO) {
                // Scrape the raw HTML for offline reading
                val request = Request.Builder()
                    .url(article.url)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .build()
                val response = okHttpClient.newCall(request).execute()
                if (response.isSuccessful) {
                    htmlContent = response.body?.string()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        val finalArticle = article.copy(
            savedAt = System.currentTimeMillis(),
            offlineHtml = htmlContent
        )
        dao.saveArticle(finalArticle)
    }
    
    suspend fun deleteArticle(article: ArticleEntity) = dao.deleteArticle(article)
    
    fun isArticleSaved(url: String): Flow<Boolean> = dao.isArticleSaved(url)
}

// Extension to map API schema to our Local/UI schema
fun ArticleDto.toArticleEntity(): ArticleEntity? {
    if (url.isNullOrBlank() || title.isNullOrBlank() || title == "[Removed]") return null
    return ArticleEntity(
        url = url,
        title = title,
        description = description,
        imageUrl = urlToImage,
        sourceName = source?.name ?: "Unknown",
        publishedAt = publishedAt ?: "",
        content = content
    )
}
