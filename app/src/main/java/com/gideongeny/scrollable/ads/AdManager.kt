package com.gideongeny.scrollable.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var appOpenAd: AppOpenAd? = null
    var isShowingAd = false

    companion object {
        const val BANNER_AD_UNIT = "ca-app-pub-1281448884303417/6806396786"
        const val INTERSTITIAL_AD_UNIT = "ca-app-pub-1281448884303417/5726286818"
        const val REWARDED_AD_UNIT = "ca-app-pub-1281448884303417/4180233441"
        const val NATIVE_AD_UNIT = "ca-app-pub-1281448884303417/6983528167"
        const val APP_OPEN_AD_UNIT = "ca-app-pub-1281448884303417/3319615327"
    }

    fun loadInterstitialAd() {
        if (interstitialAd != null) return
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            INTERSTITIAL_AD_UNIT,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    interstitialAd = null
                }
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }
            }
        )
    }

    fun showInterstitialAd(activity: Activity, onAdDismissed: () -> Unit) {
        if (interstitialAd != null) {
            interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    isShowingAd = false
                    onAdDismissed()
                    loadInterstitialAd() // prefetch next
                }

                override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                    interstitialAd = null
                    isShowingAd = false
                    onAdDismissed()
                }

                override fun onAdShowedFullScreenContent() {
                    isShowingAd = true
                }
            }
            interstitialAd?.show(activity)
        } else {
            onAdDismissed()
            loadInterstitialAd() // try loading for next time
        }
    }

    fun loadRewardedAd() {
        if (rewardedAd != null) return
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(
            context,
            REWARDED_AD_UNIT,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    rewardedAd = null
                }
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                }
            }
        )
    }

    fun showRewardedAd(activity: Activity, onRewardEarned: () -> Unit, onAdDismissed: () -> Unit) {
        if (rewardedAd != null) {
            rewardedAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    rewardedAd = null
                    isShowingAd = false
                    onAdDismissed()
                    loadRewardedAd()
                }
                override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                    rewardedAd = null
                    isShowingAd = false
                    onAdDismissed()
                }
                override fun onAdShowedFullScreenContent() {
                    isShowingAd = true
                }
            }
            rewardedAd?.show(activity) {
                onRewardEarned()
            }
        } else {
            // Unlocked immediately if ad fails to load (good UX fallback)
            onRewardEarned()
            onAdDismissed()
            loadRewardedAd()
        }
    }

    fun loadAppOpenAd() {
        if (appOpenAd != null) return
        val adRequest = AdRequest.Builder().build()
        AppOpenAd.load(
            context, APP_OPEN_AD_UNIT, adRequest,
            AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    appOpenAd = null
                }
            }
        )
    }

    fun showAppOpenAd(activity: Activity, onAdDismissed: () -> Unit) {
        if (!isShowingAd && appOpenAd != null) {
            appOpenAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    appOpenAd = null
                    isShowingAd = false
                    onAdDismissed()
                    loadAppOpenAd()
                }

                override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                    appOpenAd = null
                    isShowingAd = false
                    onAdDismissed()
                }

                override fun onAdShowedFullScreenContent() {
                    isShowingAd = true
                }
            }
            appOpenAd?.show(activity)
        } else {
            onAdDismissed()
        }
    }
}
