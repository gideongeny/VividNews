package com.gideongeny.scrollable.data.remote

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.gideongeny.scrollable.data.local.ArticleEntity
import retrofit2.HttpException
import java.io.IOException

class NewsPagingSource(
    private val api: NewsApi,
    private val category: String? = null,
    private val query: String? = null
) : PagingSource<Int, ArticleEntity>() {

    override fun getRefreshKey(state: PagingState<Int, ArticleEntity>): Int? {
        // Return the page index that corresponds to the most recently accessed index in the list.
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ArticleEntity> {
        return try {
            val page = params.key ?: 1
            // Choose the endpoint based on whether there's a search query
            val response = if (!query.isNullOrBlank()) {
                api.searchNews(query = query, page = page, pageSize = params.loadSize)
            } else {
                api.getTopHeadlines(category = category, page = page, pageSize = params.loadSize)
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
                nextKey = if (articles.isEmpty()) null else page + 1 // Assumes we reached end of list when no articles return
            )
        } catch (e: IOException) {
            LoadResult.Error(e) // No internet connection
        } catch (e: HttpException) {
            LoadResult.Error(e) // HTTP Error
        } catch (e: Exception) {
            LoadResult.Error(e) // Other generic errors
        }
    }
}
