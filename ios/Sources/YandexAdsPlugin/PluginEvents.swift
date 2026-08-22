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
}
