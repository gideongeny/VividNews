package com.gideongeny.scrollable.ui.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gideongeny.scrollable.data.local.ArticleEntity
import com.gideongeny.scrollable.data.repository.NewsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import com.gideongeny.scrollable.data.local.UserPreferences
import javax.inject.Inject

@HiltViewModel
class NewsViewModel @Inject constructor(
    private val repository: NewsRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow("General")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val categories = listOf(
        "General", "Business", "Technology", "Entertainment", "Health", "Science", "Sports"
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val articlesFlow: Flow<PagingData<ArticleEntity>> = _searchQuery.flatMapLatest { query ->
        if (query.isNotBlank()) {
            repository.searchNews(query)
        } else {
            _selectedCategory.flatMapLatest { category ->
                repository.getTopHeadlines(category)
            }
        }
    }.cachedIn(viewModelScope)

    fun selectCategory(category: String) {
        if (_selectedCategory.value == category) return
        _selectedCategory.value = category
        _searchQuery.value = ""
        // Silently record the selection to power the For You algorithm
        viewModelScope.launch { userPreferences.recordCategoryRead(category) }
    }

    fun searchNews(query: String) {
        _searchQuery.value = query
    }

    fun saveArticle(article: ArticleEntity, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.saveArticle(article)
            onSuccess()
        }
    }
}
