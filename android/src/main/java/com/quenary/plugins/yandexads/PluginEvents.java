package com.quenary.plugins.yandexads;

final class PluginEvents {

    static final String BANNER_LOADED = "bannerAdLoaded";
    static final String BANNER_FAILED_TO_LOAD = "bannerAdFailedToLoad";
    static final String BANNER_CLICKED = "bannerAdClicked";
    static final String BANNER_IMPRESSION = "bannerAdImpression";

    static final String INTERSTITIAL_LOADED = "interstitialAdLoaded";
    static final String INTERSTITIAL_FAILED_TO_LOAD = "interstitialAdFailedToLoad";
    static final String INTERSTITIAL_SHOWN = "interstitialAdShown";
    static final String INTERSTITIAL_FAILED_TO_SHOW = "interstitialAdFailedToShow";
    static final String INTERSTITIAL_DISMISSED = "interstitialAdDismissed";
    static final String INTERSTITIAL_CLICKED = "interstitialAdClicked";
    static final String INTERSTITIAL_IMPRESSION = "interstitialAdImpression";

    static final String REWARDED_LOADED = "rewardedVideoAdLoaded";
    static final String REWARDED_FAILED_TO_LOAD = "rewardedVideoAdFailedToLoad";
    static final String REWARDED_SHOWN = "rewardedVideoAdShown";
    static final String REWARDED_FAILED_TO_SHOW = "rewardedVideoAdFailedToShow";
    static final String REWARDED_DISMISSED = "rewardedVideoAdDismissed";
    static final String REWARDED_CLICKED = "rewardedVideoAdClicked";
    static final String REWARDED_IMPRESSION = "rewardedVideoAdImpression";
    static final String REWARDED_REWARDED = "rewardedVideoAdRewarded";

    static final String APP_OPEN_LOADED = "appOpenAdLoaded";
    static final String APP_OPEN_FAILED_TO_LOAD = "appOpenAdFailedToLoad";
    static final String APP_OPEN_SHOWN = "appOpenAdShown";
    static final String APP_OPEN_FAILED_TO_SHOW = "appOpenAdFailedToShow";
    static final String APP_OPEN_DISMISSED = "appOpenAdDismissed";
    static final String APP_OPEN_CLICKED = "appOpenAdClicked";
    static final String APP_OPEN_IMPRESSION = "appOpenAdImpression";

    static final String NATIVE_LOADED = "nativeAdLoaded";
    static final String NATIVE_FAILED_TO_LOAD = "nativeAdFailedToLoad";
    static final String NATIVE_CLICKED = "nativeAdClicked";
    static final String NATIVE_IMPRESSION = "nativeAdImpression";
    static final String NATIVE_LEFT_APPLICATION = "nativeAdLeftApplication";
    static final String NATIVE_RETURNED_TO_APPLICATION = "nativeAdReturnedToApplication";

    static final String FEED_LOADED = "feedAdLoaded";
    static final String FEED_FAILED_TO_LOAD = "feedAdFailedToLoad";
    static final String FEED_CLICKED = "feedAdClicked";
    static final String FEED_IMPRESSION = "feedAdImpression";

    private PluginEvents() {}
}
