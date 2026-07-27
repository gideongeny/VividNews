package com.gideongeny.scrollable.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

// ── GNEWS API ───────────────────────────────────────────────────────────────
data class GNewsResponse(
    val totalArticles: Int,
    val articles: List<GNewsArticle>
)

data class GNewsArticle(
    val title: String,
    val description: String?,
    val content: String?,
    val url: String,
    val image: String?,
    val publishedAt: String,
    val source: GNewsSource
)

data class GNewsSource(
    val name: String,
    val url: String
)

interface GNewsApi {
    @GET("top-headlines")
    suspend fun getTopHeadlines(
        @Query("token") apiKey: String,
        @Query("lang") lang: String = "en",
        @Query("country") country: String = "us",
        @Query("max") max: Int = 10
    ): GNewsResponse
}

// ── NEWSDATA.IO ─────────────────────────────────────────────────────────────
data class NewsDataResponse(
    val status: String,
    val totalResults: Int,
    val results: List<NewsDataArticle>
)

data class NewsDataArticle(
    val article_id: String,
    val title: String,
    val link: String,
    val description: String?,
    val content: String?,
    val pubDate: String,
    val image_url: String?,
    val source_id: String?
)

interface NewsDataApi {
    @GET("news")
    suspend fun getLatestNews(
        @Query("apikey") apiKey: String,
        @Query("language") language: String = "en",
        @Query("country") country: String = "us"
    ): NewsDataResponse
}

// ── MEDIASTACK API ──────────────────────────────────────────────────────────
data class MediaStackResponse(
    val pagination: MediaStackPagination,
    val data: List<MediaStackArticle>
)

data class MediaStackPagination(
    val limit: Int,
    val offset: Int,
    val count: Int,
    val total: Int
)

data class MediaStackArticle(
    val author: String?,
    val title: String,
    val description: String?,
    val url: String,
    val source: String?,
    val image: String?,
    val category: String,
    val language: String,
    val country: String,
    val published_at: String
)

interface MediaStackApi {
    @GET("news")
    suspend fun getNews(
        @Query("access_key") accessKey: String,
        @Query("languages") languages: String = "en",
        @Query("countries") countries: String = "us",
        @Query("limit") limit: Int = 10
    ): MediaStackResponse
}


