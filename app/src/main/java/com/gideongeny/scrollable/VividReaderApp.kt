package com.gideongeny.scrollable

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import coil.Coil
import coil.ImageLoader
import coil.decode.SvgDecoder
import com.google.android.gms.ads.MobileAds
import com.gideongeny.scrollable.notifications.NotificationHelper
import com.gideongeny.scrollable.worker.NewsSyncWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class VividReaderApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()

        // Initialize Google Mobile Ads
        MobileAds.initialize(this) {}

        // Initialize Coil with SVG support so channel logos render
        Coil.setImageLoader(
            ImageLoader.Builder(this)
                .components { add(SvgDecoder.Factory()) }
                .crossfade(true)
                .build()
        )

        // Create notification channels (required on Android O+)
        NotificationHelper.createChannels(this)

        // Schedule background news notifications every 1 hour (minimum allowed)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = PeriodicWorkRequestBuilder<com.gideongeny.scrollable.notifications.NewsNotificationWorker>(
            1, TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "news_notification_worker",
            ExistingPeriodicWorkPolicy.UPDATE, // UPDATE so new interval takes effect
            syncRequest
        )
    }
}
