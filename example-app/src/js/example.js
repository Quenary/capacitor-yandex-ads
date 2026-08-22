import { YandexAds } from '@quenary/capacitor-yandex-ads';

const logEl = document.getElementById('log');

const log = (message) => {
  const line = `${new Date().toISOString()} ${message}`;
  logEl.textContent = `${line}\n${logEl.textContent}`;
};

const run = (label, action) => {
  action()
    .then(() => log(`${label}: resolved`))
    .catch((error) => log(`${label}: ${error.message ?? error}`));
};

const events = [
  'bannerAdLoaded',
  'bannerAdFailedToLoad',
  'bannerAdClicked',
  'bannerAdImpression',
  'interstitialAdLoaded',
  'interstitialAdFailedToLoad',
  'interstitialAdShown',
  'interstitialAdFailedToShow',
  'interstitialAdDismissed',
  'interstitialAdClicked',
  'interstitialAdImpression',
  'rewardedVideoAdLoaded',
  'rewardedVideoAdFailedToLoad',
  'rewardedVideoAdShown',
  'rewardedVideoAdFailedToShow',
  'rewardedVideoAdDismissed',
  'rewardedVideoAdClicked',
  'rewardedVideoAdImpression',
  'rewardedVideoAdRewarded',
  'appOpenAdLoaded',
  'appOpenAdFailedToLoad',
  'appOpenAdShown',
  'appOpenAdFailedToShow',
  'appOpenAdDismissed',
  'appOpenAdClicked',
  'appOpenAdImpression',
  'nativeAdLoaded',
  'nativeAdFailedToLoad',
  'nativeAdClicked',
  'nativeAdImpression',
  'nativeAdLeftApplication',
  'nativeAdReturnedToApplication',
  'feedAdLoaded',
  'feedAdFailedToLoad',
  'feedAdClicked',
  'feedAdImpression',
];

for (const eventName of events) {
  YandexAds.addListener(eventName, (payload) => {
    log(`event ${eventName} ${payload ? JSON.stringify(payload) : ''}`);
  });
}

document.getElementById('consentTrue').addEventListener('click', () => {
  run('setUserConsent', () => YandexAds.setUserConsent({ value: true }));
});

document.getElementById('initialize').addEventListener('click', () => {
  run('initialize', () => YandexAds.initialize());
});

document.getElementById('loadBanner').addEventListener('click', () => {
  run('loadBanner', () =>
    YandexAds.loadBanner({
      adUnitId: 'demo-banner-yandex',
      position: 'top',
      overlap: false,
    }),
  );
});

document.getElementById('loadBannerOverlap').addEventListener('click', () => {
  run('loadBannerOverlap', () =>
    YandexAds.loadBanner({
      adUnitId: 'demo-banner-yandex',
      position: 'bottom',
      overlap: true,
    }),
  );
});

document.getElementById('showBanner').addEventListener('click', () => {
  run('showBanner', () => YandexAds.showBanner());
});

document.getElementById('hideBanner').addEventListener('click', () => {
  run('hideBanner', () => YandexAds.hideBanner());
});

document.getElementById('loadInterstitial').addEventListener('click', () => {
  run('loadInterstitial', () =>
    YandexAds.loadInterstitial({ adUnitId: 'demo-interstitial-yandex' }),
  );
});

document.getElementById('showInterstitial').addEventListener('click', () => {
  run('showInterstitial', () => YandexAds.showInterstitial());
});

document.getElementById('loadRewarded').addEventListener('click', () => {
  run('loadRewardedVideo', () =>
    YandexAds.loadRewardedVideo({ adUnitId: 'demo-rewarded-yandex' }),
  );
});

document.getElementById('showRewarded').addEventListener('click', () => {
  run('showRewardedVideo', () => YandexAds.showRewardedVideo());
});

document.getElementById('loadAppOpen').addEventListener('click', () => {
  run('loadAppOpen', () => YandexAds.loadAppOpen({ adUnitId: 'demo-appopenad-yandex' }));
});

document.getElementById('showAppOpen').addEventListener('click', () => {
  run('showAppOpen', () => YandexAds.showAppOpen());
});

document.getElementById('loadNative').addEventListener('click', () => {
  run('loadNative', () =>
    YandexAds.loadNative({
      adUnitId: 'demo-native-content-yandex',
      position: 'bottom',
      overlap: false,
    }),
  );
});

document.getElementById('loadNativeOverlap').addEventListener('click', () => {
  run('loadNativeOverlap', () =>
    YandexAds.loadNative({
      adUnitId: 'demo-native-content-yandex',
      position: 'top',
      overlap: true,
      backgroundColor: '#FFFFFF',
      titleColor: '#111111',
      bodyColor: '#333333',
      ctaBackgroundColor: '#1A73E8',
      ctaTextColor: '#FFFFFF',
      cornerRadius: 12,
    }),
  );
});

document.getElementById('showNative').addEventListener('click', () => {
  run('showNative', () => YandexAds.showNative());
});

document.getElementById('hideNative').addEventListener('click', () => {
  run('hideNative', () => YandexAds.hideNative());
});

document.getElementById('loadFeed').addEventListener('click', () => {
  run('loadFeed', () => YandexAds.loadFeed({ adUnitId: 'demo-feed-yandex' }));
});

document.getElementById('showFeed').addEventListener('click', () => {
  run('showFeed', () => YandexAds.showFeed());
});

document.getElementById('hideFeed').addEventListener('click', () => {
  run('hideFeed', () => YandexAds.hideFeed());
});
