import type { PluginListenerHandle } from '@capacitor/core';

export type BannerPosition = 'top' | 'bottom';

export interface UserConsentOptions {
  /**
   * Whether the user consented to personal data processing (GDPR).
   *
   * @since 0.0.1
   */
  value: boolean;
}

export interface AdUnitOptions {
  /**
   * Ad unit ID from Yandex Advertising Network, or a demo id such as `demo-banner-yandex`.
   *
   * @since 0.0.1
   */
  adUnitId: string;
}

export interface LoadNativeOptions extends AdUnitOptions {
  /**
   * Native ad placement. Default is `bottom`.
   *
   * @since 1.1.0
   */
  position?: BannerPosition;
  /**
   * When `true`, the native ad overlays the WebView.
   * When `false` (default), the WebView is inset so content is not covered.
   *
   * @since 1.1.0
   */
  overlap?: boolean;
  /**
   * Optional card background color (`#RRGGBB` or `#AARRGGBB`).
   *
   * @since 1.1.0
   */
  backgroundColor?: string;
  /**
   * Optional title text color (`#RRGGBB` or `#AARRGGBB`).
   *
   * @since 1.1.0
   */
  titleColor?: string;
  /**
   * Optional body text color (`#RRGGBB` or `#AARRGGBB`).
   *
   * @since 1.1.0
   */
  bodyColor?: string;
  /**
   * Optional call-to-action background color (`#RRGGBB` or `#AARRGGBB`).
   *
   * @since 1.1.0
   */
  ctaBackgroundColor?: string;
  /**
   * Optional call-to-action text color (`#RRGGBB` or `#AARRGGBB`).
   *
   * @since 1.1.0
   */
  ctaTextColor?: string;
  /**
   * Optional card corner radius in density-independent pixels.
   *
   * @since 1.1.0
   */
  cornerRadius?: number;
}

export interface LoadFeedOptions extends AdUnitOptions {
  /**
   * Corner radius of feed cards in density-independent pixels. Default is `16`.
   *
   * @since 1.1.0
   */
  cardCornerRadius?: number;
  /**
   * When `true` (default), the feed overlays the WebView.
   * When `false`, the WebView is inset and the feed is shown at the bottom.
   *
   * @since 1.1.0
   */
  overlap?: boolean;
}

export interface LoadBannerOptions extends AdUnitOptions {
  /**
   * Sticky banner placement. Default is `bottom`.
   *
   * @since 0.0.1
   */
  position?: BannerPosition;
  /**
   * When `true`, the banner overlays the WebView.
   * When `false` (default), the WebView is inset so content is not covered.
   *
   * @since 0.0.1
   */
  overlap?: boolean;
}

export interface AdErrorEvent {
  /**
   * Human-readable error description from the SDK.
   *
   * @since 0.0.1
   */
  message: string;
  /**
   * Optional SDK or plugin error code.
   *
   * @since 0.0.1
   */
  code?: string;
}

export interface AdImpressionEvent {
  /**
   * Raw impression payload from the SDK, when available.
   *
   * @since 0.0.1
   */
  raw?: string;
}

export interface RewardedEvent {
  /**
   * Reward type reported by the SDK.
   *
   * @since 0.0.1
   */
  type: string;
  /**
   * Reward amount reported by the SDK.
   *
   * @since 0.0.1
   */
  amount: number;
}

export interface YandexAdsPlugin {
  /**
   * Initialize Yandex Mobile Ads SDK.
   * Call `setUserConsent` first when you collect GDPR consent.
   *
   * @since 0.0.1
   */
  initialize(): Promise<void>;

  /**
   * Pass user consent for personal data processing into the SDK.
   * Must be called on every app launch, before `initialize`.
   *
   * @since 0.0.1
   */
  setUserConsent(options: UserConsentOptions): Promise<void>;

  /**
   * Load a sticky adaptive banner. Resolves when the ad is loaded.
   *
   * @since 0.0.1
   */
  loadBanner(options: LoadBannerOptions): Promise<void>;

  /**
   * Show a previously loaded banner.
   *
   * @since 0.0.1
   */
  showBanner(): Promise<void>;

  /**
   * Hide the banner and restore the WebView layout.
   *
   * @since 0.0.1
   */
  hideBanner(): Promise<void>;

  /**
   * Load an interstitial ad. Resolves when the ad is loaded.
   *
   * @since 0.0.1
   */
  loadInterstitial(options: AdUnitOptions): Promise<void>;

  /**
   * Show a previously loaded interstitial. Resolves when the show request starts.
   *
   * @since 0.0.1
   */
  showInterstitial(): Promise<void>;

  /**
   * Load a rewarded video ad. Resolves when the ad is loaded.
   *
   * @since 0.0.1
   */
  loadRewardedVideo(options: AdUnitOptions): Promise<void>;

  /**
   * Show a previously loaded rewarded video. Resolves when the show request starts.
   * Listen to `rewardedVideoAdRewarded` for the reward.
   *
   * @since 0.0.1
   */
  showRewardedVideo(): Promise<void>;

  /**
   * Load an app open ad. Resolves when the ad is loaded.
   * The plugin does not show the ad automatically on app resume.
   *
   * @since 1.1.0
   */
  loadAppOpen(options: AdUnitOptions): Promise<void>;

  /**
   * Show a previously loaded app open ad. Resolves when the show request starts.
   *
   * @since 1.1.0
   */
  showAppOpen(): Promise<void>;

  /**
   * Load a native ad into the plugin layout. Resolves when the ad is loaded.
   *
   * @since 1.1.0
   */
  loadNative(options: LoadNativeOptions): Promise<void>;

  /**
   * Show a previously loaded native ad.
   *
   * @since 1.1.0
   */
  showNative(): Promise<void>;

  /**
   * Hide the native ad and restore the WebView layout.
   *
   * @since 1.1.0
   */
  hideNative(): Promise<void>;

  /**
   * Preload a feed of ads. Resolves when the first ads are ready.
   *
   * @since 1.1.0
   */
  loadFeed(options: LoadFeedOptions): Promise<void>;

  /**
   * Show the native ad feed overlay.
   *
   * @since 1.1.0
   */
  showFeed(): Promise<void>;

  /**
   * Hide the native ad feed overlay and restore the WebView layout.
   *
   * @since 1.1.0
   */
  hideFeed(): Promise<void>;

  /**
   * @since 0.0.1
   */
  addListener(eventName: 'bannerAdLoaded', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(
    eventName: 'bannerAdFailedToLoad',
    listenerFunc: (event: AdErrorEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(eventName: 'bannerAdClicked', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(
    eventName: 'bannerAdImpression',
    listenerFunc: (event: AdImpressionEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(eventName: 'interstitialAdLoaded', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(
    eventName: 'interstitialAdFailedToLoad',
    listenerFunc: (event: AdErrorEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(eventName: 'interstitialAdShown', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(
    eventName: 'interstitialAdFailedToShow',
    listenerFunc: (event: AdErrorEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(eventName: 'interstitialAdDismissed', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(eventName: 'interstitialAdClicked', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(
    eventName: 'interstitialAdImpression',
    listenerFunc: (event: AdImpressionEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(eventName: 'rewardedVideoAdLoaded', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(
    eventName: 'rewardedVideoAdFailedToLoad',
    listenerFunc: (event: AdErrorEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(eventName: 'rewardedVideoAdShown', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(
    eventName: 'rewardedVideoAdFailedToShow',
    listenerFunc: (event: AdErrorEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(eventName: 'rewardedVideoAdDismissed', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(eventName: 'rewardedVideoAdClicked', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(
    eventName: 'rewardedVideoAdImpression',
    listenerFunc: (event: AdImpressionEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 0.0.1
   */
  addListener(
    eventName: 'rewardedVideoAdRewarded',
    listenerFunc: (event: RewardedEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(eventName: 'appOpenAdLoaded', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(
    eventName: 'appOpenAdFailedToLoad',
    listenerFunc: (event: AdErrorEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(eventName: 'appOpenAdShown', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(
    eventName: 'appOpenAdFailedToShow',
    listenerFunc: (event: AdErrorEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(eventName: 'appOpenAdDismissed', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(eventName: 'appOpenAdClicked', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(
    eventName: 'appOpenAdImpression',
    listenerFunc: (event: AdImpressionEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(eventName: 'nativeAdLoaded', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(
    eventName: 'nativeAdFailedToLoad',
    listenerFunc: (event: AdErrorEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(eventName: 'nativeAdClicked', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(
    eventName: 'nativeAdImpression',
    listenerFunc: (event: AdImpressionEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * Emitted when the user leaves the app after clicking a native ad.
   * Not all SDK versions emit this event.
   *
   * @since 1.1.0
   */
  addListener(eventName: 'nativeAdLeftApplication', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * Emitted when the SDK reports a return to the app after an ad click.
   * Not all SDK versions emit this event.
   *
   * @since 1.1.0
   */
  addListener(eventName: 'nativeAdReturnedToApplication', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(eventName: 'feedAdLoaded', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(
    eventName: 'feedAdFailedToLoad',
    listenerFunc: (event: AdErrorEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(eventName: 'feedAdClicked', listenerFunc: () => void): Promise<PluginListenerHandle>;

  /**
   * @since 1.1.0
   */
  addListener(
    eventName: 'feedAdImpression',
    listenerFunc: (event: AdImpressionEvent) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * Remove all native listeners for this plugin.
   *
   * @since 0.0.1
   */
  removeAllListeners(): Promise<void>;
}
