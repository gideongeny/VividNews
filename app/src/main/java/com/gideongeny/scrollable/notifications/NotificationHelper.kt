package com.gideongeny.scrollable.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.gideongeny.scrollable.MainActivity
import com.gideongeny.scrollable.R

object NotificationHelper {

    const val CHANNEL_ID_BREAKING = "breaking_news"
    const val CHANNEL_ID_GENERAL = "general_news"
    const val CHANNEL_ID_MARKETS = "market_news"
    const val CHANNEL_ID_CATEGORIES = "category_briefings"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val breakingChannel = NotificationChannel(
                CHANNEL_ID_BREAKING,
                "Breaking News",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Urgent breaking news alerts delivered instantly"
                enableVibration(true)
            }

            val marketsChannel = NotificationChannel(
                CHANNEL_ID_MARKETS,
                "Market & Stock Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily stock exchange, indices, and business market briefings"
            }

            val categoriesChannel = NotificationChannel(
                CHANNEL_ID_CATEGORIES,
                "Daily Category Briefings",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily updates from Sports, Politics, Entertainment, and Art"
            }

            val generalChannel = NotificationChannel(
                CHANNEL_ID_GENERAL,
                "News Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Periodic news sync updates"
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannels(
                listOf(breakingChannel, marketsChannel, categoriesChannel, generalChannel)
            )
        }
    }

    fun showBreakingNewsNotification(
        context: Context,
        title: String,
        body: String,
        articleUrl: String? = null
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            articleUrl?.let { putExtra("article_url", it) }
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_BREAKING)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("🔴 Breaking: $title")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            val notificationId = articleUrl?.hashCode() ?: System.currentTimeMillis().toInt()
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (e: SecurityException) {
            // POST_NOTIFICATIONS permission not granted — silently skip
        }
    }

    fun showNewsSyncNotification(context: Context, newArticlesCount: Int) {
        if (newArticlesCount <= 0) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 1, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_GENERAL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("VividNews — Fresh Stories Ready")
            .setContentText("$newArticlesCount new articles waiting for you")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(2001, notification)
        } catch (e: SecurityException) {
            // POST_NOTIFICATIONS permission not granted — silently skip
        }
    }

    fun showCategoryBriefingNotification(
        context: Context,
        category: String,
        title: String,
        body: String,
        articleUrl: String? = null,
        channelId: String = CHANNEL_ID_CATEGORIES
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            articleUrl?.let { putExtra("article_url", it) }
        }
        val pendingIntent = PendingIntent.getActivity(
            context, category.hashCode(), intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("$category • $title")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(3000 + (category.hashCode() and 0xFFF), notification)
        } catch (_: SecurityException) {
        }
    }
}
