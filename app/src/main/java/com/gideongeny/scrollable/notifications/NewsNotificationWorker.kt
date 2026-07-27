package com.gideongeny.scrollable.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.gideongeny.scrollable.data.repository.NewsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.firstOrNull
import androidx.paging.PagingData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class NewsNotificationWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val newsRepository: NewsRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // Fetch the latest "Home" feed
            // Since getNews() returns a Flow<PagingData<ArticleEntity>>, we need to consume it
            // This might trigger a network fetch under the hood depending on caching
            // For simplicity in this worker, we'll just invoke a search for top headlines
            // Or better, let's just trigger a small fetch if NewsRepository had a direct suspend function.
            // Since getNews emits PagingData, we can't easily extract the list.
            // Let's use the search function directly or parse a quick RSS feed to trigger a breaking news.
            
            val sources = listOf(
                "https://feeds.reuters.com/reuters/topNews" to "Reuters",
                "https://feeds.bbci.co.uk/news/world/rss.xml" to "BBC",
                "http://rss.cnn.com/rss/edition_world.rss" to "CNN"
            )
            
            // Fetch top article from each source
            val topArticles = sources.mapNotNull { (url, name) ->
                try {
                    com.gideongeny.scrollable.data.remote.RssParser.fetchFeed(url, name).firstOrNull()
                } catch (e: Exception) {
                    null
                }
            }

            topArticles.forEach { article ->
                NotificationHelper.showBreakingNewsNotification(
                    context = appContext,
                    title = article.title,
                    body = article.description ?: "Read the latest news on VividNews",
                    articleUrl = article.url
                )
            }
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
