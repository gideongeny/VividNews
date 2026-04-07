package com.gideongeny.scrollable

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gideongeny.scrollable.ads.AdManager
import com.gideongeny.scrollable.ui.navigation.MainAppScreen
import com.gideongeny.scrollable.ui.theme.VividReaderTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var adManager: AdManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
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
            VividReaderTheme {
                MainAppScreen(adManager = adManager)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Show app open ad on cold starts / foregrounding
        adManager.showAppOpenAd(this) {}
    }
}