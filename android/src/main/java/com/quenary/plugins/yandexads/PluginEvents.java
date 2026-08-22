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

    private PluginEvents() {}
}
