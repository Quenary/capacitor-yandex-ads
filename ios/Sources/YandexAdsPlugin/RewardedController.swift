import Capacitor
import UIKit
import YandexMobileAds

@MainActor
final class RewardedController: NSObject, RewardedAdDelegate {
    private weak var emitter: PluginEventEmitter?
    private weak var plugin: CAPPlugin?
    private let loader = RewardedAdLoader()
    private var rewardedAd: RewardedAd?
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
            pendingLoad.reject("Rewarded video load already in progress")
        }
        pendingLoad = call
        clearAd()

        loader.loadAd(with: AdRequest(adUnitID: adUnitId)) { [weak self] result in
            Task { @MainActor in
                guard let self else { return }
                switch result {
                case .success(let ad):
                    self.rewardedAd = ad
                    ad.delegate = self
                    self.emitter?.emit(PluginEvents.rewardedLoaded, data: [:])
                    self.pendingLoad?.resolve()
                    self.pendingLoad = nil
                case .failure(let error):
                    self.clearAd()
                    self.emitter?.emit(
                        PluginEvents.rewardedFailedToLoad,
                        data: EventPayload.error(message: error.localizedDescription)
                    )
                    self.pendingLoad?.reject(error.localizedDescription)
                    self.pendingLoad = nil
                }
            }
        }
    }

    func show(_ call: CAPPluginCall) {
        guard let rewardedAd, let viewController = plugin?.bridge?.viewController else {
            call.reject("Rewarded video is not loaded")
            return
        }
        rewardedAd.show(from: viewController)
        call.resolve()
    }

    func destroy() {
        pendingLoad?.reject("Plugin is being destroyed")
        pendingLoad = nil
        clearAd()
    }

    func rewardedAdDidShow(_ rewardedAd: RewardedAd) {
        emitter?.emit(PluginEvents.rewardedShown, data: [:])
    }

    func rewardedAdDidDismiss(_ rewardedAd: RewardedAd) {
        emitter?.emit(PluginEvents.rewardedDismissed, data: [:])
        clearAd()
    }

    func rewardedAdDidClick(_ rewardedAd: RewardedAd) {
        emitter?.emit(PluginEvents.rewardedClicked, data: [:])
    }

    func rewardedAd(_ rewardedAd: RewardedAd, didFailToShow error: Error) {
        emitter?.emit(
            PluginEvents.rewardedFailedToShow,
            data: EventPayload.error(message: error.localizedDescription)
        )
        clearAd()
    }

    func rewardedAd(_ rewardedAd: RewardedAd, didTrackImpression impressionData: ImpressionData?) {
        emitter?.emit(
            PluginEvents.rewardedImpression,
            data: EventPayload.impression(raw: impressionData?.rawData)
        )
    }

    func rewardedAd(_ rewardedAd: RewardedAd, didReward reward: Reward) {
        emitter?.emit(
            PluginEvents.rewardedRewarded,
            data: [
                "type": reward.type,
                "amount": reward.amount,
            ]
        )
    }

    private func clearAd() {
        rewardedAd?.delegate = nil
        rewardedAd = nil
    }
}
