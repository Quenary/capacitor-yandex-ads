# API

Generated from JSDoc in `src/definitions.ts` by [`@capacitor/docgen`](https://github.com/ionic-team/capacitor-docgen). Do not edit by hand.

<docgen-index>

* [`initialize()`](#initialize)
* [`setUserConsent(...)`](#setuserconsent)
* [`loadBanner(...)`](#loadbanner)
* [`showBanner()`](#showbanner)
* [`hideBanner()`](#hidebanner)
* [`loadInterstitial(...)`](#loadinterstitial)
* [`showInterstitial()`](#showinterstitial)
* [`loadRewardedVideo(...)`](#loadrewardedvideo)
* [`showRewardedVideo()`](#showrewardedvideo)
* [`addListener('bannerAdLoaded', ...)`](#addlistenerbanneradloaded-)
* [`addListener('bannerAdFailedToLoad', ...)`](#addlistenerbanneradfailedtoload-)
* [`addListener('bannerAdClicked', ...)`](#addlistenerbanneradclicked-)
* [`addListener('bannerAdImpression', ...)`](#addlistenerbanneradimpression-)
* [`addListener('interstitialAdLoaded', ...)`](#addlistenerinterstitialadloaded-)
* [`addListener('interstitialAdFailedToLoad', ...)`](#addlistenerinterstitialadfailedtoload-)
* [`addListener('interstitialAdShown', ...)`](#addlistenerinterstitialadshown-)
* [`addListener('interstitialAdFailedToShow', ...)`](#addlistenerinterstitialadfailedtoshow-)
* [`addListener('interstitialAdDismissed', ...)`](#addlistenerinterstitialaddismissed-)
* [`addListener('interstitialAdClicked', ...)`](#addlistenerinterstitialadclicked-)
* [`addListener('interstitialAdImpression', ...)`](#addlistenerinterstitialadimpression-)
* [`addListener('rewardedVideoAdLoaded', ...)`](#addlistenerrewardedvideoadloaded-)
* [`addListener('rewardedVideoAdFailedToLoad', ...)`](#addlistenerrewardedvideoadfailedtoload-)
* [`addListener('rewardedVideoAdShown', ...)`](#addlistenerrewardedvideoadshown-)
* [`addListener('rewardedVideoAdFailedToShow', ...)`](#addlistenerrewardedvideoadfailedtoshow-)
* [`addListener('rewardedVideoAdDismissed', ...)`](#addlistenerrewardedvideoaddismissed-)
* [`addListener('rewardedVideoAdClicked', ...)`](#addlistenerrewardedvideoadclicked-)
* [`addListener('rewardedVideoAdImpression', ...)`](#addlistenerrewardedvideoadimpression-)
* [`addListener('rewardedVideoAdRewarded', ...)`](#addlistenerrewardedvideoadrewarded-)
* [`removeAllListeners()`](#removealllisteners)
* [Interfaces](#interfaces)
* [Type Aliases](#type-aliases)

</docgen-index>

<docgen-api>
<!--Update the source file JSDoc comments and rerun docgen to update the docs below-->

### initialize()

```typescript
initialize() => Promise<void>
```

Initialize Yandex Mobile Ads SDK.
Call `setUserConsent` first when you collect GDPR consent.

**Since:** 0.0.1

--------------------


### setUserConsent(...)

```typescript
setUserConsent(options: UserConsentOptions) => Promise<void>
```

Pass user consent for personal data processing into the SDK.
Must be called on every app launch, before `initialize`.

| Param         | Type                                                              |
| ------------- | ----------------------------------------------------------------- |
| **`options`** | <code><a href="#userconsentoptions">UserConsentOptions</a></code> |

**Since:** 0.0.1

--------------------


### loadBanner(...)

```typescript
loadBanner(options: LoadBannerOptions) => Promise<void>
```

Load a sticky adaptive banner. Resolves when the ad is loaded.

| Param         | Type                                                            |
| ------------- | --------------------------------------------------------------- |
| **`options`** | <code><a href="#loadbanneroptions">LoadBannerOptions</a></code> |

**Since:** 0.0.1

--------------------


### showBanner()

```typescript
showBanner() => Promise<void>
```

Show a previously loaded banner.

**Since:** 0.0.1

--------------------


### hideBanner()

```typescript
hideBanner() => Promise<void>
```

Hide the banner and restore the WebView layout.

**Since:** 0.0.1

--------------------


### loadInterstitial(...)

```typescript
loadInterstitial(options: AdUnitOptions) => Promise<void>
```

Load an interstitial ad. Resolves when the ad is loaded.

| Param         | Type                                                    |
| ------------- | ------------------------------------------------------- |
| **`options`** | <code><a href="#adunitoptions">AdUnitOptions</a></code> |

**Since:** 0.0.1

--------------------


### showInterstitial()

```typescript
showInterstitial() => Promise<void>
```

Show a previously loaded interstitial. Resolves when the show request starts.

**Since:** 0.0.1

--------------------


### loadRewardedVideo(...)

```typescript
loadRewardedVideo(options: AdUnitOptions) => Promise<void>
```

Load a rewarded video ad. Resolves when the ad is loaded.

| Param         | Type                                                    |
| ------------- | ------------------------------------------------------- |
| **`options`** | <code><a href="#adunitoptions">AdUnitOptions</a></code> |

**Since:** 0.0.1

--------------------


### showRewardedVideo()

```typescript
showRewardedVideo() => Promise<void>
```

Show a previously loaded rewarded video. Resolves when the show request starts.
Listen to `rewardedVideoAdRewarded` for the reward.

**Since:** 0.0.1

--------------------


### addListener('bannerAdLoaded', ...)

```typescript
addListener(eventName: 'bannerAdLoaded', listenerFunc: () => void) => Promise<PluginListenerHandle>
```

| Param              | Type                          |
| ------------------ | ----------------------------- |
| **`eventName`**    | <code>'bannerAdLoaded'</code> |
| **`listenerFunc`** | <code>() =&gt; void</code>    |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('bannerAdFailedToLoad', ...)

```typescript
addListener(eventName: 'bannerAdFailedToLoad', listenerFunc: (event: AdErrorEvent) => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                                                      |
| ------------------ | ------------------------------------------------------------------------- |
| **`eventName`**    | <code>'bannerAdFailedToLoad'</code>                                       |
| **`listenerFunc`** | <code>(event: <a href="#aderrorevent">AdErrorEvent</a>) =&gt; void</code> |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('bannerAdClicked', ...)

```typescript
addListener(eventName: 'bannerAdClicked', listenerFunc: () => void) => Promise<PluginListenerHandle>
```

| Param              | Type                           |
| ------------------ | ------------------------------ |
| **`eventName`**    | <code>'bannerAdClicked'</code> |
| **`listenerFunc`** | <code>() =&gt; void</code>     |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('bannerAdImpression', ...)

```typescript
addListener(eventName: 'bannerAdImpression', listenerFunc: (event: AdImpressionEvent) => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                                                                |
| ------------------ | ----------------------------------------------------------------------------------- |
| **`eventName`**    | <code>'bannerAdImpression'</code>                                                   |
| **`listenerFunc`** | <code>(event: <a href="#adimpressionevent">AdImpressionEvent</a>) =&gt; void</code> |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('interstitialAdLoaded', ...)

```typescript
addListener(eventName: 'interstitialAdLoaded', listenerFunc: () => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                |
| ------------------ | ----------------------------------- |
| **`eventName`**    | <code>'interstitialAdLoaded'</code> |
| **`listenerFunc`** | <code>() =&gt; void</code>          |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('interstitialAdFailedToLoad', ...)

```typescript
addListener(eventName: 'interstitialAdFailedToLoad', listenerFunc: (event: AdErrorEvent) => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                                                      |
| ------------------ | ------------------------------------------------------------------------- |
| **`eventName`**    | <code>'interstitialAdFailedToLoad'</code>                                 |
| **`listenerFunc`** | <code>(event: <a href="#aderrorevent">AdErrorEvent</a>) =&gt; void</code> |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('interstitialAdShown', ...)

```typescript
addListener(eventName: 'interstitialAdShown', listenerFunc: () => void) => Promise<PluginListenerHandle>
```

| Param              | Type                               |
| ------------------ | ---------------------------------- |
| **`eventName`**    | <code>'interstitialAdShown'</code> |
| **`listenerFunc`** | <code>() =&gt; void</code>         |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('interstitialAdFailedToShow', ...)

```typescript
addListener(eventName: 'interstitialAdFailedToShow', listenerFunc: (event: AdErrorEvent) => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                                                      |
| ------------------ | ------------------------------------------------------------------------- |
| **`eventName`**    | <code>'interstitialAdFailedToShow'</code>                                 |
| **`listenerFunc`** | <code>(event: <a href="#aderrorevent">AdErrorEvent</a>) =&gt; void</code> |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('interstitialAdDismissed', ...)

```typescript
addListener(eventName: 'interstitialAdDismissed', listenerFunc: () => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                   |
| ------------------ | -------------------------------------- |
| **`eventName`**    | <code>'interstitialAdDismissed'</code> |
| **`listenerFunc`** | <code>() =&gt; void</code>             |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('interstitialAdClicked', ...)

```typescript
addListener(eventName: 'interstitialAdClicked', listenerFunc: () => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                 |
| ------------------ | ------------------------------------ |
| **`eventName`**    | <code>'interstitialAdClicked'</code> |
| **`listenerFunc`** | <code>() =&gt; void</code>           |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('interstitialAdImpression', ...)

```typescript
addListener(eventName: 'interstitialAdImpression', listenerFunc: (event: AdImpressionEvent) => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                                                                |
| ------------------ | ----------------------------------------------------------------------------------- |
| **`eventName`**    | <code>'interstitialAdImpression'</code>                                             |
| **`listenerFunc`** | <code>(event: <a href="#adimpressionevent">AdImpressionEvent</a>) =&gt; void</code> |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('rewardedVideoAdLoaded', ...)

```typescript
addListener(eventName: 'rewardedVideoAdLoaded', listenerFunc: () => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                 |
| ------------------ | ------------------------------------ |
| **`eventName`**    | <code>'rewardedVideoAdLoaded'</code> |
| **`listenerFunc`** | <code>() =&gt; void</code>           |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('rewardedVideoAdFailedToLoad', ...)

```typescript
addListener(eventName: 'rewardedVideoAdFailedToLoad', listenerFunc: (event: AdErrorEvent) => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                                                      |
| ------------------ | ------------------------------------------------------------------------- |
| **`eventName`**    | <code>'rewardedVideoAdFailedToLoad'</code>                                |
| **`listenerFunc`** | <code>(event: <a href="#aderrorevent">AdErrorEvent</a>) =&gt; void</code> |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('rewardedVideoAdShown', ...)

```typescript
addListener(eventName: 'rewardedVideoAdShown', listenerFunc: () => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                |
| ------------------ | ----------------------------------- |
| **`eventName`**    | <code>'rewardedVideoAdShown'</code> |
| **`listenerFunc`** | <code>() =&gt; void</code>          |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('rewardedVideoAdFailedToShow', ...)

```typescript
addListener(eventName: 'rewardedVideoAdFailedToShow', listenerFunc: (event: AdErrorEvent) => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                                                      |
| ------------------ | ------------------------------------------------------------------------- |
| **`eventName`**    | <code>'rewardedVideoAdFailedToShow'</code>                                |
| **`listenerFunc`** | <code>(event: <a href="#aderrorevent">AdErrorEvent</a>) =&gt; void</code> |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('rewardedVideoAdDismissed', ...)

```typescript
addListener(eventName: 'rewardedVideoAdDismissed', listenerFunc: () => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                    |
| ------------------ | --------------------------------------- |
| **`eventName`**    | <code>'rewardedVideoAdDismissed'</code> |
| **`listenerFunc`** | <code>() =&gt; void</code>              |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('rewardedVideoAdClicked', ...)

```typescript
addListener(eventName: 'rewardedVideoAdClicked', listenerFunc: () => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                  |
| ------------------ | ------------------------------------- |
| **`eventName`**    | <code>'rewardedVideoAdClicked'</code> |
| **`listenerFunc`** | <code>() =&gt; void</code>            |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('rewardedVideoAdImpression', ...)

```typescript
addListener(eventName: 'rewardedVideoAdImpression', listenerFunc: (event: AdImpressionEvent) => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                                                                |
| ------------------ | ----------------------------------------------------------------------------------- |
| **`eventName`**    | <code>'rewardedVideoAdImpression'</code>                                            |
| **`listenerFunc`** | <code>(event: <a href="#adimpressionevent">AdImpressionEvent</a>) =&gt; void</code> |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### addListener('rewardedVideoAdRewarded', ...)

```typescript
addListener(eventName: 'rewardedVideoAdRewarded', listenerFunc: (event: RewardedEvent) => void) => Promise<PluginListenerHandle>
```

| Param              | Type                                                                        |
| ------------------ | --------------------------------------------------------------------------- |
| **`eventName`**    | <code>'rewardedVideoAdRewarded'</code>                                      |
| **`listenerFunc`** | <code>(event: <a href="#rewardedevent">RewardedEvent</a>) =&gt; void</code> |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 0.0.1

--------------------


### removeAllListeners()

```typescript
removeAllListeners() => Promise<void>
```

Remove all native listeners for this plugin.

**Since:** 0.0.1

--------------------


### Interfaces


#### UserConsentOptions

| Prop        | Type                 | Description                                                    | Since |
| ----------- | -------------------- | -------------------------------------------------------------- | ----- |
| **`value`** | <code>boolean</code> | Whether the user consented to personal data processing (GDPR). | 0.0.1 |


#### LoadBannerOptions

| Prop           | Type                                                      | Description                                                                                                           | Since |
| -------------- | --------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------- | ----- |
| **`position`** | <code><a href="#bannerposition">BannerPosition</a></code> | Sticky banner placement. Default is `bottom`.                                                                         | 0.0.1 |
| **`overlap`**  | <code>boolean</code>                                      | When `true`, the banner overlays the WebView. When `false` (default), the WebView is inset so content is not covered. | 0.0.1 |


#### AdUnitOptions

| Prop           | Type                | Description                                                                            | Since |
| -------------- | ------------------- | -------------------------------------------------------------------------------------- | ----- |
| **`adUnitId`** | <code>string</code> | Ad unit ID from Yandex Advertising Network, or a demo id such as `demo-banner-yandex`. | 0.0.1 |


#### PluginListenerHandle

| Prop         | Type                                      |
| ------------ | ----------------------------------------- |
| **`remove`** | <code>() =&gt; Promise&lt;void&gt;</code> |


#### AdErrorEvent

| Prop          | Type                | Description                                    | Since |
| ------------- | ------------------- | ---------------------------------------------- | ----- |
| **`message`** | <code>string</code> | Human-readable error description from the SDK. | 0.0.1 |
| **`code`**    | <code>string</code> | Optional SDK or plugin error code.             | 0.0.1 |


#### AdImpressionEvent

| Prop      | Type                | Description                                          | Since |
| --------- | ------------------- | ---------------------------------------------------- | ----- |
| **`raw`** | <code>string</code> | Raw impression payload from the SDK, when available. | 0.0.1 |


#### RewardedEvent

| Prop         | Type                | Description                        | Since |
| ------------ | ------------------- | ---------------------------------- | ----- |
| **`type`**   | <code>string</code> | Reward type reported by the SDK.   | 0.0.1 |
| **`amount`** | <code>number</code> | Reward amount reported by the SDK. | 0.0.1 |


### Type Aliases


#### BannerPosition

<code>'top' | 'bottom'</code>

</docgen-api>
