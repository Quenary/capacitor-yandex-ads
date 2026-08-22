import Capacitor
import UIKit
import YandexMobileAds

@MainActor
final class AppOpenController: NSObject, AppOpenAdDelegate {
    private weak var emitter: PluginEventEmitter?
    private weak var plugin: CAPPlugin?
    private let loader = AppOpenAdLoader()
    private var appOpenAd: AppOpenAd?
    private var pendingLoad: CAPPluginCall?

    init(plugin: CAPPlugin, emitter: PluginEventEmitter) {
        self.plugin = plugin
        self.emitter = emitter
    }

    func load(_ call: CAPPluginCall) {
        guard let adUnitId = call.getString("adUnitId"), !adUnitId.isEmpty else {
            call.reject("adUnitId is required")
            return
        }

        if let pendingLoad {
            pendingLoad.reject("App open load already in progress")
        }
        pendingLoad = call
        clearAd()

        loader.loadAd(with: AdRequest(adUnitID: adUnitId)) { [weak self] result in
            Task { @MainActor in
                guard let self else { return }
                switch result {
                case .success(let ad):
                    self.appOpenAd = ad
                    ad.delegate = self
                    self.emitter?.emit(PluginEvents.appOpenLoaded, data: [:])
                    self.pendingLoad?.resolve()
                    self.pendingLoad = nil
                case .failure(let error):
                    self.clearAd()
                    self.emitter?.emit(
                        PluginEvents.appOpenFailedToLoad,
                        data: EventPayload.error(message: error.localizedDescription)
                    )
                    self.pendingLoad?.reject(error.localizedDescription)
                    self.pendingLoad = nil
                }
            }
        }
    }

    func show(_ call: CAPPluginCall) {
        guard let appOpenAd, let viewController = plugin?.bridge?.viewController else {
            call.reject("App open ad is not loaded")
            return
        }
        appOpenAd.show(from: viewController)
        call.resolve()
    }

    func destroy() {
        pendingLoad?.reject("Plugin is being destroyed")
        pendingLoad = nil
        clearAd()
    }

    func appOpenAdDidShow(_ appOpenAd: AppOpenAd) {
        emitter?.emit(PluginEvents.appOpenShown, data: [:])
    }

    func appOpenAdDidDismiss(_ appOpenAd: AppOpenAd) {
        emitter?.emit(PluginEvents.appOpenDismissed, data: [:])
        clearAd()
    }

    func appOpenAdDidClick(_ appOpenAd: AppOpenAd) {
        emitter?.emit(PluginEvents.appOpenClicked, data: [:])
    }

    func appOpenAd(_ appOpenAd: AppOpenAd, didFailToShow error: Error) {
        emitter?.emit(
            PluginEvents.appOpenFailedToShow,
            data: EventPayload.error(message: error.localizedDescription)
        )
        clearAd()
    }

    func appOpenAd(_ appOpenAd: AppOpenAd, didTrackImpression impressionData: ImpressionData?) {
        emitter?.emit(
            PluginEvents.appOpenImpression,
            data: EventPayload.impression(raw: impressionData?.rawData)
        )
    }

    private func clearAd() {
        appOpenAd?.delegate = nil
        appOpenAd = nil
    }
}
