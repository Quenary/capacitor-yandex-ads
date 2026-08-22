import { WebPlugin } from '@capacitor/core';

import type {
  AdUnitOptions,
  LoadBannerOptions,
  LoadFeedOptions,
  LoadNativeOptions,
  UserConsentOptions,
  YandexAdsPlugin,
} from './definitions';

export class YandexAdsWeb extends WebPlugin implements YandexAdsPlugin {
  async initialize(): Promise<void> {
    throw this.unimplemented('Not implemented on web.');
  }

  async setUserConsent(options: UserConsentOptions): Promise<void> {
    void options;
    throw this.unimplemented('Not implemented on web.');
  }

  async loadBanner(options: LoadBannerOptions): Promise<void> {
    void options;
    throw this.unimplemented('Not implemented on web.');
  }

  async showBanner(): Promise<void> {
    throw this.unimplemented('Not implemented on web.');
  }

  async hideBanner(): Promise<void> {
    throw this.unimplemented('Not implemented on web.');
  }

  async loadInterstitial(options: AdUnitOptions): Promise<void> {
    void options;
    throw this.unimplemented('Not implemented on web.');
  }

  async showInterstitial(): Promise<void> {
    throw this.unimplemented('Not implemented on web.');
  }

  async loadRewardedVideo(options: AdUnitOptions): Promise<void> {
    void options;
    throw this.unimplemented('Not implemented on web.');
  }

  async showRewardedVideo(): Promise<void> {
    throw this.unimplemented('Not implemented on web.');
  }

  async loadAppOpen(options: AdUnitOptions): Promise<void> {
    void options;
    throw this.unimplemented('Not implemented on web.');
  }

  async showAppOpen(): Promise<void> {
    throw this.unimplemented('Not implemented on web.');
  }

  async loadNative(options: LoadNativeOptions): Promise<void> {
    void options;
    throw this.unimplemented('Not implemented on web.');
  }

  async showNative(): Promise<void> {
    throw this.unimplemented('Not implemented on web.');
  }

  async hideNative(): Promise<void> {
    throw this.unimplemented('Not implemented on web.');
  }

  async loadFeed(options: LoadFeedOptions): Promise<void> {
    void options;
    throw this.unimplemented('Not implemented on web.');
  }

  async showFeed(): Promise<void> {
    throw this.unimplemented('Not implemented on web.');
  }

  async hideFeed(): Promise<void> {
    throw this.unimplemented('Not implemented on web.');
  }
}
