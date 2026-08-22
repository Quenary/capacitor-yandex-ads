---
name: Yandex remaining ad formats
overview: Добавить в плагин три формата Yandex SDK 8 по очереди (App Open → Native → Feed), каждый как отдельный срез для ревью. Instream не входит в работу.
todos:
  - id: app-open
    content: "Срез 1: App Open — API, AppOpenController Android/iOS, events, example, README; стоп для ревью"
    status: completed
  - id: native
    content: "Срез 2: Native — plugin layout + bind ассетов, load/show/hide, appearance options, example; стоп для ревью"
    status: completed
  - id: feed
    content: "Срез 3: Feed — overlay RecyclerView/UICollectionView, load/show/hide, example; стоп для ревью"
    status: completed
isProject: false
---

# Остальные форматы рекламы: App Open, Native, Feed

Работа идёт **тремя независимыми срезами**. После каждого среза останавливаемся: ты ревьюишь и коммитишь, затем продолжаем. Коммиты не создаём автоматически.

Порядок: **App Open** (как interstitial) → **Native** (свой layout в плагине) → **Feed** (нативный список поверх WebView). Instream / ExoPlayer **не делаем**.

Инварианты как у текущих форматов ([`src/definitions.ts`](src/definitions.ts), [`InterstitialController`](android/src/main/java/com/quenary/plugins/yandexads/InterstitialController.java)):
- `adUnitId` в каждом `load*`
- `load*` resolve/reject по факту загрузки **и** дублирует события
- `show*` resolve, когда показ **запущен**
- события camelCase, одинаковые на Android/iOS
- Web: `unimplemented()`
- SDK только с главного потока; retry остаётся в приложении
- `@since 1.1.0` на новых API

```mermaid
flowchart LR
  JS[YandexAds JS] --> Plugin[YandexAdsPlugin]
  Plugin --> AppOpen[AppOpenController]
  Plugin --> Native[NativeController]
  Plugin --> Feed[FeedController]
  AppOpen --> SDK[Yandex SDK 8]
  Native --> SDK
  Feed --> SDK
```

## Срез 1 — App Open (при открытии)

Полноэкранный one-shot формат: [`AppOpenAdLoader` / `AppOpenAd`](https://ads.yandex.com/helpcenter/en/dev/android/app-open-ad) на Android, то же на [iOS](https://ads.yandex.com/helpcenter/en/dev/ios/app-open-ad). Шаблон — interstitial.

**JS**
- `loadAppOpen(options: AdUnitOptions)` / `showAppOpen()`
- События: `appOpenAdLoaded`, `appOpenAdFailedToLoad`, `appOpenAdShown`, `appOpenAdFailedToShow`, `appOpenAdDismissed`, `appOpenAdClicked`, `appOpenAdImpression`

Плагин **не** показывает рекламу сам на `resume` / `ProcessLifecycleOwner`. Частота, splash и «не грузить параллельно при старте» — в host-приложении (`@capacitor/app` `appStateChange`). После dismiss/fail show — `clearAd()`, как у interstitial.

**Нативка:** `AppOpenController.java` / `AppOpenController.swift`; Android loader с `activity.getApplication()`; iOS `AppOpenAdLoader` + `AppOpenAdDelegate`. Wiring в [`YandexAdsPlugin.java`](android/src/main/java/com/quenary/plugins/yandexads/YandexAdsPlugin.java) / [`YandexAdsPlugin.swift`](ios/Sources/YandexAdsPlugin/YandexAdsPlugin.swift), события в `PluginEvents`, stubs в [`src/web.ts`](src/web.ts), методы в iOS-тесте.

**Docs / example:** demo id `demo-appopenad-yandex`; README + example-app кнопки; `npm run build` обновит [`docs/DOCGEN.md`](docs/DOCGEN.md).

**Стоп.** Ревью и коммит.

---

## Срез 2 — Native (нативная)

В SDK 8 **шаблоны удалены** (`NativeBannerView` и appearance-классы). Нужен ручной bind ассетов ([Android](https://ads.yandex.com/helpcenter/en/dev/android/native), [iOS](https://ads.yandex.com/helpcenter/en/dev/ios/native)). HTML-карточка в WebView **не подходит**: клики/impressions считаются только через native bind.

Плагин поставляет **свой layout со всеми ассетами** (title, body, media, icon, CTA, sponsored, age, warning, и т.д.) и ограниченные опции внешнего вида — это реалистичный «под дизайн» для Capacitor без XML/XIB в host-приложении.

**JS**
- `loadNative(options: LoadNativeOptions)` / `showNative()` / `hideNative()`
- `LoadNativeOptions`: `adUnitId`, `position?: 'top' | 'bottom'` (default `bottom`), `overlap?: boolean` (default `false`, как баннер), плюс простые цвета/радиус: `backgroundColor`, `titleColor`, `bodyColor`, `ctaBackgroundColor`, `ctaTextColor`, `cornerRadius` (опционально, hex)
- События: `nativeAdLoaded`, `nativeAdFailedToLoad`, `nativeAdClicked`, `nativeAdImpression`, `nativeAdLeftApplication`, `nativeAdReturnedToApplication`

Не делаем в этом срезе: `NativeBulkAdLoader`, кастомный layout из JS, отдельный close-button fullscreen native.

**Нативка**
- Android: `res/layout/yandex_native_ad.xml` + `NativeController` (`NativeAdLoader`, `NativeAdViewBinder`)
- iOS: `PluginNativeAdView: NativeAdView` + `NativeController` (`bind(with:)`)
- Показ как sticky-баннер: attach к host view; `overlap: false` инсетит WebView на высоту карточки
- MediaView не меньше ~300×160 dp, где возможно

Demo: `demo-native-content-yandex`. Example-app: load/show/hide + overlap.

**Стоп.** Ревью и коммит.

---

## Срез 3 — Feed (лента)

[`FeedAd` + `FeedAdAdapter` / RecyclerView](https://ads.yandex.com/helpcenter/en/dev/android/feed-ad) на Android; [`FeedAd` + `FeedAdCollectionViewAdapter`](https://ads.yandex.com/helpcenter/en/dev/ios/feed-ad) на iOS (в SDK 8 лента уже есть, в отличие от Cordova).

В WebView нельзя вставить ленту «после ion-content». API: нативный скролл поверх приложения; host вызывает `showFeed` когда нужно показать ленту (например отдельный экран).

**JS**
- `loadFeed(options: LoadFeedOptions)` / `showFeed()` / `hideFeed()`
- `LoadFeedOptions`: `adUnitId`, `cardCornerRadius?: number`, опционально `overlap?: boolean` (default `true` — overlay на весь WebView; `false` — инсет, лента снизу на большую долю экрана)
- События: `feedAdLoaded`, `feedAdFailedToLoad`, `feedAdClicked`, `feedAdImpression` (и при наличии SDK-колбэка — обновление датасорса без отдельного публичного события, просто reload списка)

`loadFeed` preload (`preloadAd()` / `loadAd()`), resolve на первом успешном load; show вешает adapter на RecyclerView / UICollectionView.

**Нативка:** `FeedController` на обеих платформах; Android — зависимость `androidx.recyclerview:recyclerview`; destroy снимает adapter и listener.

Demo: `demo-feed-yandex`. Example-app: load/show/hide.

**Стоп.** Ревью и коммит.

---

## Общий чеклист на каждый срез

1. [`src/definitions.ts`](src/definitions.ts) + [`src/web.ts`](src/web.ts)
2. `PluginEvents` Java/Swift
3. `{Type}Controller` + wiring в plugin `load()` / `ensureControllers()` / `handleOnDestroy`
4. [`ios/Tests/YandexAdsPluginTests/YandexAdsTests.swift`](ios/Tests/YandexAdsPluginTests/YandexAdsPluginTests.swift)
5. [`example-app`](example-app) + [`README.md`](README.md)
6. `npm run build` (docgen) и `npm run lint`

Не трогаем: mediation, Instream, авто-retry, события в стиле Cordova `window`.
