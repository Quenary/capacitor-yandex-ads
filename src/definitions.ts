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
   * Remove all native listeners for this plugin.
   *
   * @since 0.0.1
   */
  removeAllListeners(): Promise<void>;
}
