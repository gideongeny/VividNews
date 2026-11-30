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

    private val _selectedCategory = MutableStateFlow("Home")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _forceRefresh = MutableStateFlow(false)

    // All categories including new ones
    val categories = listOf(
        "Home", "Breaking News", "Kenya", "Africa",
        "Sports", "Politics", "Entertainment", "Art", "Health",
        "Technology", "Business", "Science",
        "Asia", "Europe", "Americas", "Oceania"
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        // Pre-warm the Home + Kenya + Breaking News caches immediately on ViewModel
        // creation (which happens at app start via Hilt). By the time the user
        // finishes the splash/login screen, the articles are already loaded.
        viewModelScope.launch {
            repository.prewarm(listOf("Home", "Kenya", "Breaking News"))
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val articlesFlow: Flow<PagingData<ArticleEntity>> = _searchQuery.flatMapLatest { query ->
        if (query.isNotBlank()) {
            repository.searchNews(query)
        } else {
            _selectedCategory.flatMapLatest { category ->
                _forceRefresh.flatMapLatest { forceRefresh ->
                    repository.getNews(category, forceRefresh)
                }
            }
        }
    }.cachedIn(viewModelScope)

    private fun getNewsForCategory(category: String): Flow<PagingData<ArticleEntity>> {
        return repository.getNews(category)
    }

    fun selectCategory(category: String) {
        if (_selectedCategory.value == category) return
        _selectedCategory.value = category
        _searchQuery.value = ""
        viewModelScope.launch { userPreferences.recordCategoryRead(category) }
    }

    fun searchNews(query: String) {
        _searchQuery.value = query
    }

    /** Pull-to-refresh: forces a new network fetch bypassing all caches */
    fun refresh() {
        viewModelScope.launch {
            _forceRefresh.value = !_forceRefresh.value
        }
    }

    fun saveArticle(article: ArticleEntity, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.saveArticle(article)
            onSuccess()
        }
    }

    fun saveToHistory(article: ArticleEntity) {
        viewModelScope.launch {
            repository.saveToHistory(article)
        }
    }
}
