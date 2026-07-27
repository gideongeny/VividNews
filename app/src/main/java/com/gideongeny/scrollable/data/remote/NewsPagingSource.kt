package com.gideongeny.scrollable.data.remote

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.gideongeny.scrollable.data.local.ArticleEntity
import retrofit2.HttpException
import java.io.IOException

class NewsPagingSource(
    private val api: NewsApi,
    private val category: String? = null,
    private val query: String? = null,
    private val country: String? = null,
    private val language: String = "en",
    private val sortBy: String = "relevancy"
) : PagingSource<Int, ArticleEntity>() {

    override fun getRefreshKey(state: PagingState<Int, ArticleEntity>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ArticleEntity> {
        return try {
            val page = params.key ?: 1
            val response = when {
                !query.isNullOrBlank() -> {
                    // Use /everything for free-text search with language and sort
                    api.searchNews(
                        query = query,
                        language = language,
                        sortBy = sortBy,
                        page = page,
                        pageSize = params.loadSize
                    )
                }
                !country.isNullOrBlank() -> {
                    // Country-scoped top headlines
                    api.getTopHeadlinesByCountry(
                        country = country,
                        page = page,
                        pageSize = params.loadSize
                    )
                }
                else -> {
                    // Category top-headlines (defaults to US)
                    api.getTopHeadlines(
                        category = category,
                        page = page,
                        pageSize = params.loadSize
                    )
                }
            }

            val articles = response.articles.filter {
                it.url != null && it.title != null && it.title != "[Removed]"
            }.map { dto ->
                ArticleEntity(
                    url = dto.url!!,
                    title = dto.title!!,
                    description = dto.description,
                    imageUrl = dto.urlToImage,
                    sourceName = dto.source?.name ?: "Unknown",
                    publishedAt = dto.publishedAt ?: "",
                    content = dto.content
                )
            }

            LoadResult.Page(
                data = articles,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (articles.isEmpty()) null else page + 1
            )
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
