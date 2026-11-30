package com.gideongeny.scrollable.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.gideongeny.scrollable.data.remote.RssParser
import com.gideongeny.scrollable.data.repository.NewsRepository
import com.gideongeny.scrollable.ui.markets.MarketFetcher
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

@HiltWorker
class NewsNotificationWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val newsRepository: NewsRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val prefs = appContext.getSharedPreferences("vivid_notif_prefs", Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()
            val lastDailyBriefing = prefs.getLong("last_daily_briefing_ms", 0L)
            val isDailyDue = (now - lastDailyBriefing) >= 20 * 60 * 60 * 1000L // ~daily

            // 1. Breaking News alert (top headline)
            val breakingSources = listOf(
                "https://feeds.bbci.co.uk/news/world/rss.xml" to "BBC News",
                "https://feeds.skynews.com/feeds/rss/world.xml" to "Sky News"
            )
            val topBreaking = breakingSources.firstNotNullOfOrNull { (url, name) ->
                try { RssParser.fetchFeed(url, name).firstOrNull() } catch (_: Exception) { null }
            }
            if (topBreaking != null) {
                NotificationHelper.showBreakingNewsNotification(
                    context = appContext,
                    title = topBreaking.title,
                    body = topBreaking.description ?: "Read the latest breaking story on VividNews",
                    articleUrl = topBreaking.url
                )
            }

            // 2. Daily Market News + Category Briefings (Sports, Politics, Entertainment, Art)
            if (isDailyDue) {
                val quotes = MarketFetcher.fetchQuotes().take(3)
                if (quotes.isNotEmpty()) {
                    val summary = quotes.joinToString("  |  ") { q ->
                        val sign = if (q.changePercent >= 0) "+" else ""
                        String.format(Locale.US, "%s %.2f (%s%.2f%%)", q.displayName, q.price, sign, q.changePercent)
                    }
                    NotificationHelper.showCategoryBriefingNotification(
                        context = appContext,
                        category = "Market News",
                        title = "Daily Stock Exchange Briefing",
                        body = summary,
                        channelId = NotificationHelper.CHANNEL_ID_MARKETS
                    )
                }

                val categoryFeeds = listOf(
                    "Sports" to ("https://feeds.bbci.co.uk/sport/rss.xml" to "BBC Sport"),
                    "Politics" to ("https://feeds.bbci.co.uk/news/politics/rss.xml" to "BBC Politics"),
                    "Entertainment" to ("https://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml" to "Entertainment"),
                    "Art & Culture" to ("https://www.theguardian.com/artanddesign/rss" to "The Guardian Art")
                )

                categoryFeeds.forEach { (cat, feed) ->
                    val article = try {
                        RssParser.fetchFeed(feed.first, feed.second).firstOrNull()
                    } catch (_: Exception) { null }
                    if (article != null) {
                        NotificationHelper.showCategoryBriefingNotification(
                            context = appContext,
                            category = cat,
                            title = article.title,
                            body = article.description ?: "Tap to read today's $cat briefing",
                            articleUrl = article.url
                        )
                    }
                }

                prefs.edit().putLong("last_daily_briefing_ms", now).apply()
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
