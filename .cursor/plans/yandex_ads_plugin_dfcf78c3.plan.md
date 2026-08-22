---
name: Yandex Ads Plugin
overview: "Реализовать Capacitor 8 плагин `@quenary/capacitor-yandex-ads` для Banner (sticky), Interstitial и Rewarded Video на Android/iOS по Yandex Mobile Ads SDK 8 и конвенциям Capacitor: Promise-методы, `addListener`, GDPR до инициализации. Cordova-репозиторий — только ориентир по сценариям, не источник API."
todos:
  - id: api-defs
    content: "Заменить echo на definitions.ts: initialize, consent, banner/interstitial/rewarded, типизированные addListener, JSDoc"
    status: completed
  - id: web-stub
    content: "YandexAdsWeb: unimplemented() без console.log"
    status: completed
  - id: android-sdk
    content: Gradle 8.2.0, manifest (AD_ID, disable auto-init), Java plugin + controllers на SDK 8
    status: completed
  - id: ios-sdk
    content: CocoaPods 8.3.0 + SPM YandexMobileAds, Swift plugin + controllers
    status: completed
  - id: docs-example
    content: README/docgen, example-app с demo block ids и overlap, SKAdNetwork в example iOS
    status: completed
isProject: false
---

# Capacitor plugin: Yandex Ads (Banner / Interstitial / Rewarded)

Репозиторий уже сгенерирован (`@quenary/capacitor-yandex-ads`, Capacitor 8, Java/Swift scaffold, [example-app](example-app)). Первая версия заменяет `echo` на реальный SDK 8.

Источники правды: [Capacitor Plugins](https://capacitorjs.com/docs/plugins/creating-plugins), [Android SDK](https://ads.yandex.com/helpcenter/ru/dev/android), [iOS SDK](https://ads.yandex.com/helpcenter/ru/dev/ios), [миграция 8.0](https://ads.yandex.com/helpcenter/en/dev/android/release/8-0-0-migration). [cordova-plugin-yandex-ads](https://github.com/maximnara/cordova-plugin-yandex-ads) и [Ekivokium `AdsService`](../Ekivokium/src/app/core/services/ads.service.ts) — сценарии load/show и retry в приложении, не копируемые хаки.

## Что не копировать из Cordova

- SDK **7.16** и `MobileAds` / `AdRequestConfiguration` — в SDK 8: `YandexAds`, `AdRequest.Builder(adUnitId)`.
- События через `window` (`interstitialDidLoad` и т.п.) — в Capacitor только `notifyListeners` + типизированный `addListener`.
- `load()` сразу `success()`, результат только в событии — `load*` должен **resolve/reject по факту загрузки** и дублировать события.
- Глобальные `blockId` только в `init` — `adUnitId` передаётся в каждый `load*` (гибче, как в доках Yandex).
- `reloadBanner`, кастомный `bannerSize {width,height}`, пересборка иерархии WebView через `LinearLayout`.
- Авто-retry внутри плагина при `onAdFailedToLoad` (Yandex явно запрещает бесконечные повторы; retry остаётся в приложении, как сейчас в Ekivokium).
- Instream/Feed/App Open, D-pad MainActivity, mediation, ExoPlayer.
- Слой совместимости `window`/`CustomEvent` с именами `interstitialDidLoad` — миграция через `addListener`, не dual-dispatch.
- Асимметрию Cordova: на iOS **обязательно** вызывать `YandexAds.initializeSDK` (upstream iOS `init` этого не делает).

## Публичный JS API

Файл: [`src/definitions.ts`](src/definitions.ts). Методы принимают options-объект, возвращают `Promise`. Интерфейс **не** `extends Plugin` целиком с generic `addListener` — явные перегрузки `addListener` + `removeAllListeners` (конвенция Ionic/docgen).

```ts
initialize(): Promise<void>
setUserConsent(options: { value: boolean }): Promise<void>

loadBanner(options: LoadBannerOptions): Promise<void>
showBanner(): Promise<void>
hideBanner(): Promise<void>

loadInterstitial(options: { adUnitId: string }): Promise<void>
showInterstitial(): Promise<void>

loadRewardedVideo(options: { adUnitId: string }): Promise<void>
showRewardedVideo(): Promise<void>

addListener(eventName, listener): Promise<PluginListenerHandle>
removeAllListeners(): Promise<void>
```

`LoadBannerOptions`:

- `adUnitId: string`
- `position?: 'top' | 'bottom'` (default `'bottom'`)
- `overlap?: boolean` (default `false`) — `false`: инсет WebView на высоту sticky-баннера; `true`: overlay поверх WebView

Семантика Promise:

| Метод | resolve | reject |
|---|---|---|
| `setUserConsent` | согласие передано в SDK | — |
| `initialize` | `YandexAds.initialize` / `initializeSDK` завершился | ошибка SDK |
| `load*` | объявление загружено | нет `adUnitId`, SDK не инициализирован, `failedToLoad` |
| `show*` | показ **запущен** (ad был загружен) | не загружено / нет Activity-VC |
| `hideBanner` | скрыт / уже скрыт | — |

Жизненный цикл показа (shown / dismissed / rewarded) — **события**, не ожидание закрытия в `show*` (иначе нельзя корректно обработать reward до dismiss).

Порядок вызовов (как требует Yandex): `setUserConsent` → `initialize` → `load*` → `show*`. Повторный `initialize` — no-op + resolve.

Web ([`src/web.ts`](src/web.ts)): `unimplemented()` на всех методах, без `console.log`.

## События

Имена camelCase, одинаковые на Android/iOS. Payload ошибок: `{ message: string, code?: string }`. Reward: `{ type: string, amount: number }`. Impression: `{ raw?: string }` (raw JSON SDK, если есть).

- Banner: `bannerAdLoaded`, `bannerAdFailedToLoad`, `bannerAdClicked`, `bannerAdImpression`
- Interstitial: `interstitialAdLoaded`, `interstitialAdFailedToLoad`, `interstitialAdShown`, `interstitialAdFailedToShow`, `interstitialAdDismissed`, `interstitialAdClicked`, `interstitialAdImpression`
- Rewarded: `rewardedVideoAdLoaded`, `rewardedVideoAdFailedToLoad`, `rewardedVideoAdShown`, `rewardedVideoAdFailedToShow`, `rewardedVideoAdDismissed`, `rewardedVideoAdClicked`, `rewardedVideoAdImpression`, `rewardedVideoAdRewarded`

`load*` и `failedToLoad` события **и** Promise — потребители вроде Ekivokium могут перейти на `await loadInterstitial()`, не теряя подписок.

## Нативная архитектура

```mermaid
flowchart LR
  JS[YandexAds JS] --> Plugin[YandexAdsPlugin]
  Plugin --> Init[initialize plus consent]
  Plugin --> Banner[BannerController]
  Plugin --> Interstitial[InterstitialController]
  Plugin --> Rewarded[RewardedController]
  Banner --> SDK[Yandex Mobile Ads SDK 8]
  Interstitial --> SDK
  Rewarded --> SDK
  Plugin --> Events[notifyListeners]
```

Все вызовы SDK — **главный поток**. `load*` держит `PluginCall` до listener/completion. После показа interstitial/rewarded: снять listener, обнулить ad (как в доках). `handleOnDestroy` / `deinit`: destroy banner, null loaders.

Android остаётся **Java** (scaffold). Хелперы рядом с плагином: `BannerController`, `InterstitialController`, `RewardedController`.

### Зависимости SDK 8

- Android [`android/build.gradle`](android/build.gradle): `implementation 'com.yandex.android:mobileads:8.2.0'` (актуальная из quick-start).
- [`android/src/main/AndroidManifest.xml`](android/src/main/AndroidManifest.xml): `INTERNET`, `ACCESS_NETWORK_STATE`, `com.google.android.gms.permission.AD_ID`; **отключить автоинит**, чтобы GDPR успел до `YandexAds.initialize`:

```xml
<meta-data
  android:name="com.yandex.mobile.ads.AUTOMATIC_SDK_INITIALIZATION"
  android:value="false" />
```

- iOS [`QuenaryCapacitorYandexAds.podspec`](QuenaryCapacitorYandexAds.podspec): `s.dependency 'YandexMobileAds', '8.3.0'` (версия из [iOS quick-start](https://ads.yandex.com/helpcenter/ru/dev/ios/quick-start)).
- [`Package.swift`](Package.swift): SPM `https://github.com/yandexmobile/yandex-ads-sdk-ios`, продукт `YandexMobileAds`. В README — `Other Linker Flags = -ObjC` для host-приложения.

### initialize / GDPR

- Android: `YandexAds.setUserConsent(boolean)` затем `YandexAds.initialize(context, callback)`.
- iOS: `YandexAds.setUserConsent(_:)` затем `YandexAds.initializeSDK(completionHandler:)`.
- Плагин **не** показывает GDPR-диалог (это UI приложения).

### Banner — sticky adaptive

По [Android sticky](https://ads.yandex.com/helpcenter/ru/dev/android/adaptive-sticky-banner) / [iOS sticky](https://ads.yandex.com/helpcenter/ru/dev/ios/adaptive-sticky-banner):

- Размер: `BannerAdSize.sticky(context, adWidth)` / `BannerAdSize.sticky(containerWidth:)` на всю ширину экрана (safe area). Высоту задаёт SDK (50dp…15% экрана), не `bannerSize` из Cordova.
- `loadBanner`: создать `BannerAdView`, `AdRequest`, слушатели; **не** показывать, пока не вызван `showBanner` (Android: view не в иерархии или `GONE`; iOS: load без `displayAd*`).
- `showBanner`:
  - `overlap: true` — overlay top/bottom (`displayAdTop` / `displayAdBottom` на iOS; `RelativeLayout` над WebView на Android).
  - `overlap: false` — закрепить баннер и сдвинуть WebView (`padding`/`frame`) на высоту sticky size, чтобы контент не перекрывался.
- `hideBanner`: убрать view, восстановить WebView.

### Interstitial / Rewarded

Один `InterstitialAdLoader` / `RewardedAdLoader` на жизнь плагина. `loadAd(AdRequest, listener)` (Android) / `loadAd(with:completion:)` (iOS). `show` с Activity / presenting VC из Capacitor bridge. Reward только из `onRewarded` / `didReward`.

## TypeScript / docs / example-app

- JSDoc + `@since 0.0.1` на публичных методах и событиях → `npm run docgen` обновит [`README.md`](README.md).
- README: порядок GDPR→init, demo ad unit ids (`demo-banner-yandex`, `demo-interstitial-yandex`, `demo-rewarded-yandex`), SKAdNetwork (ссылка на [iOS SKAdNetwork](https://ads.yandex.com/helpcenter/ru/dev/ios/skadnetwork.md) — ключи в **приложении**, не инжектить молча), таблица миграции с Cordova (`window` events → `addListener`, `init({blockId})` → `initialize` + `adUnitId` на load).
- [`example-app`](example-app): кнопки consent / initialize / load+show трёх форматов, лог событий, demo ids. iOS example: SKAdNetwork + `-ObjC` при необходимости.

## Верификация

- `npm run build` (tsc + docgen).
- `npm run verify:web`; Android `./gradlew :android:build` когда SDK подключён.
- Ручной прогон example-app на устройстве: demo blocks, overlap true/false, reward payload, consent до init.
- Юнит-тесты native SDK не мокаем в v1; web — только unimplemented. Retry/timeout остаются тестами приложения (Ekivokium).

## Миграция Ekivokium (после плагина, не в этом репо)

Фактический баннер в приложении уже sticky: `bannerSize: { height: window.outerHeight * 0.12 }` без `width` → Cordova падает в `BannerAdSize.stickySize`, а не inline. Соответствие: `loadBanner({ adUnitId, position: 'top', overlap: false })`.

`AdsService` слушает только load/fail (banner, interstitial, rewarded) и rewarded outcome (`rewarded` / `dismissed` / `failedToShow`). Может заменить `fromEvent(window, …)` на `await load*()` + `addListener('rewardedVideoAdRewarded', …)`. `configAds`: `setUserConsent` → `initialize`; block ids уходят из `init` на каждый `load*`. Retry/timeout остаются в сервисе приложения.
