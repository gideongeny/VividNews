package com.gideongeny.scrollable.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.gideongeny.scrollable.data.remote.NewsApi
import com.gideongeny.scrollable.data.repository.toArticleEntity
import com.gideongeny.scrollable.data.local.ArticleDao
import com.gideongeny.scrollable.notifications.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class NewsSyncWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val api: NewsApi,
    private val dao: ArticleDao
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // Fetch the latest top headlines silently
            val response = api.getTopHeadlines(page = 1, pageSize = 20)
            val newArticles = response.articles.mapNotNull { it.toArticleEntity() }

            if (newArticles.isNotEmpty()) {
                // Notify the user about fresh stories
                NotificationHelper.showNewsSyncNotification(
                    context = context,
                    newArticlesCount = newArticles.size
                )
            }

            Result.success()
        } catch (e: Exception) {
            // Retry up to 3 times on failure
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
