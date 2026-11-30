package com.gideongeny.scrollable.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gideongeny.scrollable.data.local.ArticleEntity
import com.gideongeny.scrollable.data.repository.NewsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: NewsRepository
) : ViewModel() {

    val savedArticles: StateFlow<List<ArticleEntity>> = repository.getSavedArticles()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun deleteArticle(article: ArticleEntity) {
        viewModelScope.launch {
            repository.deleteArticle(article)
        }
    }

    fun saveOfflineArticle(
        url: String,
        title: String,
        imageUrl: String?,
        rawHtml: String?
    ) {
        viewModelScope.launch {
            val entity = ArticleEntity(
                url = url,
                title = title.ifBlank { "Saved Article" },
                description = null,
                imageUrl = imageUrl,
                sourceName = try {
                    android.net.Uri.parse(url).host?.removePrefix("www.") ?: "VividNews"
                } catch (_: Exception) { "VividNews" },
                publishedAt = "",
                content = null,
                offlineHtml = rawHtml
            )
            repository.saveArticle(entity)
        }
    }
}
