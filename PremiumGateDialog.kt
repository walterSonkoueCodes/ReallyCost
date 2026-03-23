package net.trivialapps.reallycost.core.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class AdMobController(
    private val appContext: Context
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    private var initialized = false
    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial = false

    fun initialize() {
        if (initialized) return
        initialized = true

        mainHandler.post {
            MobileAds.initialize(appContext) {}
            preloadInterstitial()
        }
    }

    fun preloadInterstitial() {
        if (!initialized) {
            initialize()
            return
        }

        if (isLoadingInterstitial || interstitialAd != null) return

        mainHandler.post {
            if (isLoadingInterstitial || interstitialAd != null) return@post

            isLoadingInterstitial = true

            InterstitialAd.load(
                appContext,
                AdsConfig.TEST_INTERSTITIAL_AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        isLoadingInterstitial = false
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
                        isLoadingInterstitial = false
                        interstitialAd = null
                    }
                }
            )
        }
    }

    fun showInterstitial(
        activity: Activity,
        onDismissed: () -> Unit = {}
    ) {
        mainHandler.post {
            val ad = interstitialAd
            if (ad == null) {
                preloadInterstitial()
                onDismissed()
                return@post
            }

            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdShowedFullScreenContent() {
                    interstitialAd = null
                }

                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    preloadInterstitial()
                    onDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    interstitialAd = null
                    preloadInterstitial()
                    onDismissed()
                }
            }

            ad.show(activity)
        }
    }
}