package com.gideongeny.scrollable.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class VividNewsMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "Breaking News"
        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: "Tap to read the latest story."
        val articleUrl = remoteMessage.data["url"]

        NotificationHelper.showBreakingNewsNotification(
            context = applicationContext,
            title = title,
            body = body,
            articleUrl = articleUrl
        )
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // In production you would send this token to your backend server
        // so it can target push notifications to this specific device
    }
}
