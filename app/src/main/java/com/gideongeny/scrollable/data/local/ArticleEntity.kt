package com.gideongeny.scrollable.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey
    val url: String,
    val title: String,
    val description: String?,
    val imageUrl: String?,
    val sourceName: String,
    val publishedAt: String,
    val content: String?,
    val savedAt: Long = System.currentTimeMillis(),
    val offlineHtml: String? = null
)
