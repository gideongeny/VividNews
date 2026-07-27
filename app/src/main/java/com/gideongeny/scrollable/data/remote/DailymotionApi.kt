package com.gideongeny.scrollable.data.remote

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Query

interface DailymotionApi {
    @GET("videos")
    suspend fun searchNewsVideos(
        @Query("search") query: String = "world news",
        @Query("fields") fields: String = "id,title,thumbnail_480_url,created_time,owner.username",
        @Query("limit") limit: Int = 20,
        @Query("page") page: Int = 1
    ): DailymotionSearchResponse

    @GET("videos")
    suspend fun searchChannelVideos(
        @Query("owners") owners: String,
        @Query("fields") fields: String = "id,title,thumbnail_480_url,created_time,owner.username",
        @Query("limit") limit: Int = 20,
        @Query("page") page: Int = 1
    ): DailymotionSearchResponse

    companion object {
        const val BASE_URL = "https://api.dailymotion.com/"
        // Major world news channel usernames on Dailymotion
        val NEWS_CHANNELS = mapOf(
            "Bloomberg" to "Bloomberg",
            "Al Jazeera" to "aljazeeraenglish",
            "France 24" to "france24_en",
            "Euronews" to "euronews-en",
            "CNA" to "cna",
            "TRT World" to "trtworld",
            "Newsweek" to "newsweek",
            "Reuters" to "reuters",
            "The Guardian" to "theguardian",
            "Global News" to "GlobalNews"
        )
    }
}

data class DailymotionSearchResponse(
    @Json(name = "list") val list: List<DailymotionVideoItem>
)

data class DailymotionVideoItem(
    @Json(name = "id") val id: String,
    @Json(name = "title") val title: String?,
    @Json(name = "thumbnail_480_url") val thumbnailUrl: String?,
    @Json(name = "created_time") val createdTime: Long?,
    @Json(name = "owner.username") val ownerUsername: String?
)
