import Capacitor
import UIKit
import YandexMobileAds

@MainActor
final class InterstitialController: NSObject, InterstitialAdDelegate {
    private weak var emitter: PluginEventEmitter?
    private weak var plugin: CAPPlugin?
    private let loader = InterstitialAdLoader()
    private var interstitialAd: InterstitialAd?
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
            pendingLoad.reject("Interstitial load already in progress")
        }
        pendingLoad = call
        clearAd()

        loader.loadAd(with: AdRequest(adUnitID: adUnitId)) { [weak self] result in
            Task { @MainActor in
                guard let self else { return }
                switch result {
                case .success(let ad):
                    self.interstitialAd = ad
                    ad.delegate = self
                    self.emitter?.emit(PluginEvents.interstitialLoaded, data: [:])
                    self.pendingLoad?.resolve()
                    self.pendingLoad = nil
                case .failure(let error):
                    self.clearAd()
                    self.emitter?.emit(
                        PluginEvents.interstitialFailedToLoad,
                        data: EventPayload.error(message: error.localizedDescription)
                    )
                    self.pendingLoad?.reject(error.localizedDescription)
                    self.pendingLoad = nil
                }
            }
        }
    }

    func show(_ call: CAPPluginCall) {
        guard let interstitialAd, let viewController = plugin?.bridge?.viewController else {
            call.reject("Interstitial is not loaded")
            return
        }
        interstitialAd.show(from: viewController)
        call.resolve()
    }

    func destroy() {
        pendingLoad?.reject("Plugin is being destroyed")
        pendingLoad = nil
        clearAd()
    }

    func interstitialAdDidShow(_ interstitialAd: InterstitialAd) {
        emitter?.emit(PluginEvents.interstitialShown, data: [:])
    }

    func interstitialAdDidDismiss(_ interstitialAd: InterstitialAd) {
        emitter?.emit(PluginEvents.interstitialDismissed, data: [:])
        clearAd()
    }

    func interstitialAdDidClick(_ interstitialAd: InterstitialAd) {
        emitter?.emit(PluginEvents.interstitialClicked, data: [:])
    }

    func interstitialAd(_ interstitialAd: InterstitialAd, didFailToShow error: Error) {
        emitter?.emit(
            PluginEvents.interstitialFailedToShow,
            data: EventPayload.error(message: error.localizedDescription)
        )
        clearAd()
    }

    func interstitialAd(_ interstitialAd: InterstitialAd, didTrackImpression impressionData: ImpressionData?) {
        emitter?.emit(
            PluginEvents.interstitialImpression,
            data: EventPayload.impression(raw: impressionData?.rawData)
        )
    }

    private func clearAd() {
        interstitialAd?.delegate = nil
        interstitialAd = nil
    }
}
