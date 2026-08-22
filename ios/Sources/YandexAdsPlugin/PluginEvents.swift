import Foundation

enum PluginEvents {
    static let bannerLoaded = "bannerAdLoaded"
    static let bannerFailedToLoad = "bannerAdFailedToLoad"
    static let bannerClicked = "bannerAdClicked"
    static let bannerImpression = "bannerAdImpression"

    static let interstitialLoaded = "interstitialAdLoaded"
    static let interstitialFailedToLoad = "interstitialAdFailedToLoad"
    static let interstitialShown = "interstitialAdShown"
    static let interstitialFailedToShow = "interstitialAdFailedToShow"
    static let interstitialDismissed = "interstitialAdDismissed"
    static let interstitialClicked = "interstitialAdClicked"
    static let interstitialImpression = "interstitialAdImpression"

    static let rewardedLoaded = "rewardedVideoAdLoaded"
    static let rewardedFailedToLoad = "rewardedVideoAdFailedToLoad"
    static let rewardedShown = "rewardedVideoAdShown"
    static let rewardedFailedToShow = "rewardedVideoAdFailedToShow"
    static let rewardedDismissed = "rewardedVideoAdDismissed"
    static let rewardedClicked = "rewardedVideoAdClicked"
    static let rewardedImpression = "rewardedVideoAdImpression"
    static let rewardedRewarded = "rewardedVideoAdRewarded"

    static let appOpenLoaded = "appOpenAdLoaded"
    static let appOpenFailedToLoad = "appOpenAdFailedToLoad"
    static let appOpenShown = "appOpenAdShown"
    static let appOpenFailedToShow = "appOpenAdFailedToShow"
    static let appOpenDismissed = "appOpenAdDismissed"
    static let appOpenClicked = "appOpenAdClicked"
    static let appOpenImpression = "appOpenAdImpression"

    static let nativeLoaded = "nativeAdLoaded"
    static let nativeFailedToLoad = "nativeAdFailedToLoad"
    static let nativeClicked = "nativeAdClicked"
    static let nativeImpression = "nativeAdImpression"
    static let nativeLeftApplication = "nativeAdLeftApplication"
    static let nativeReturnedToApplication = "nativeAdReturnedToApplication"

    static let feedLoaded = "feedAdLoaded"
    static let feedFailedToLoad = "feedAdFailedToLoad"
    static let feedClicked = "feedAdClicked"
    static let feedImpression = "feedAdImpression"
}
