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
