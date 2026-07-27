package com.gideongeny.scrollable.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey
    val url: String,
    val title: String,
    val sourceName: String,
    val imageUrl: String?,
    val readAt: Long = System.currentTimeMillis()
)
