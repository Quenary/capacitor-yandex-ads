import Capacitor
import Foundation
import YandexMobileAds

@objc(YandexAdsPlugin)
public class YandexAdsPlugin: CAPPlugin, CAPBridgedPlugin, PluginEventEmitter {
    public let identifier = "YandexAdsPlugin"
    public let jsName = "YandexAds"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "initialize", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "setUserConsent", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "loadBanner", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "showBanner", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "hideBanner", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "loadInterstitial", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "showInterstitial", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "loadRewardedVideo", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "showRewardedVideo", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "loadAppOpen", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "showAppOpen", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "loadNative", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "showNative", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "hideNative", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "loadFeed", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "showFeed", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "hideFeed", returnType: CAPPluginReturnPromise),
    ]

    private var sdkInitialized = false
    private var bannerController: BannerController?
    private var interstitialController: InterstitialController?
    private var rewardedController: RewardedController?
    private var appOpenController: AppOpenController?
    private var nativeController: NativeController?
    private var feedController: FeedController?

    func emit(_ eventName: String, data: [String: Any]) {
        notifyListeners(eventName, data: data)
    }

    @objc func setUserConsent(_ call: CAPPluginCall) {
        guard let value = call.getBool("value") else {
            call.reject("value is required")
            return
        }
        Task { @MainActor in
            YandexAds.setUserConsent(value)
            call.resolve()
        }
    }

    @objc func initialize(_ call: CAPPluginCall) {
        Task { @MainActor in
            if self.sdkInitialized {
                call.resolve()
                return
            }
            YandexAds.initializeSDK {
                Task { @MainActor in
                    self.sdkInitialized = true
                    call.resolve()
                }
            }
        }
    }

    @objc func loadBanner(_ call: CAPPluginCall) {
        runIfInitialized(call) {
            self.bannerController?.load(call)
        }
    }

    @objc func showBanner(_ call: CAPPluginCall) {
        runIfInitialized(call) {
            self.bannerController?.show(call)
        }
    }

    @objc func hideBanner(_ call: CAPPluginCall) {
        Task { @MainActor in
            self.ensureControllers()
            self.bannerController?.hide(call)
        }
    }

    @objc func loadInterstitial(_ call: CAPPluginCall) {
        runIfInitialized(call) {
            self.interstitialController?.load(call)
        }
    }

    @objc func showInterstitial(_ call: CAPPluginCall) {
        runIfInitialized(call) {
            self.interstitialController?.show(call)
        }
    }

    @objc func loadRewardedVideo(_ call: CAPPluginCall) {
        runIfInitialized(call) {
            self.rewardedController?.load(call)
        }
    }

    @objc func showRewardedVideo(_ call: CAPPluginCall) {
        runIfInitialized(call) {
            self.rewardedController?.show(call)
        }
    }

    @objc func loadAppOpen(_ call: CAPPluginCall) {
        runIfInitialized(call) {
            self.appOpenController?.load(call)
        }
    }

    @objc func showAppOpen(_ call: CAPPluginCall) {
        runIfInitialized(call) {
            self.appOpenController?.show(call)
        }
    }

    @objc func loadNative(_ call: CAPPluginCall) {
        runIfInitialized(call) {
            self.nativeController?.load(call)
        }
    }

    @objc func showNative(_ call: CAPPluginCall) {
        runIfInitialized(call) {
            self.nativeController?.show(call)
        }
    }

    @objc func hideNative(_ call: CAPPluginCall) {
        Task { @MainActor in
            self.ensureControllers()
            self.nativeController?.hide(call)
        }
    }

    @objc func loadFeed(_ call: CAPPluginCall) {
        runIfInitialized(call) {
            self.feedController?.load(call)
        }
    }

    @objc func showFeed(_ call: CAPPluginCall) {
        runIfInitialized(call) {
            self.feedController?.show(call)
        }
    }

    @objc func hideFeed(_ call: CAPPluginCall) {
        Task { @MainActor in
            self.ensureControllers()
            self.feedController?.hide(call)
        }
    }

    private func runIfInitialized(_ call: CAPPluginCall, action: @escaping @MainActor () -> Void) {
        Task { @MainActor in
            guard self.sdkInitialized else {
                call.reject("SDK is not initialized. Call initialize() first.", "not_initialized")
                return
            }
            self.ensureControllers()
            action()
        }
    }

    @MainActor
    private func ensureControllers() {
        if bannerController == nil {
            bannerController = BannerController(plugin: self, emitter: self)
        }
        if interstitialController == nil {
            interstitialController = InterstitialController(plugin: self, emitter: self)
        }
        if rewardedController == nil {
            rewardedController = RewardedController(plugin: self, emitter: self)
        }
        if appOpenController == nil {
            appOpenController = AppOpenController(plugin: self, emitter: self)
        }
        if nativeController == nil {
            nativeController = NativeController(plugin: self, emitter: self)
        }
        if feedController == nil {
            feedController = FeedController(plugin: self, emitter: self)
        }
    }
}
