package com.gideongeny.scrollable

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.gideongeny.scrollable.ads.AdManager
import com.gideongeny.scrollable.data.local.UserPreferences
import com.gideongeny.scrollable.ui.navigation.MainAppScreen
import com.gideongeny.scrollable.ui.theme.VividReaderTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var adManager: AdManager

    @Inject
    lateinit var userPreferences: UserPreferences

    // Notification permission launcher (Android 13+)
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* handled silently */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request POST_NOTIFICATIONS on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Pre-load ads
        adManager.loadAppOpenAd()
        adManager.loadInterstitialAd()
        adManager.loadRewardedAd()

        // Configure Coil globally to bypass Wikipedia image blocks
        val imageLoader = coil.ImageLoader.Builder(this)
            .okHttpClient {
                okhttp3.OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        val request = chain.request().newBuilder()
                            .header("User-Agent", "VividNews/1.0 (Contact: admin@gideongeng.com)")
                            .build()
                        chain.proceed(request)
                    }
                    .build()
            }
            .build()
        coil.Coil.setImageLoader(imageLoader)

        enableEdgeToEdge()
        setContent {
            val themeMode by userPreferences.themeMode.collectAsState(initial = "auto")
            VividReaderTheme(themeMode = themeMode) {
                MainAppScreen(adManager = adManager, userPreferences = userPreferences)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Show app open ad on cold starts / foregrounding
        adManager.showAppOpenAd(this) {}
    }
}