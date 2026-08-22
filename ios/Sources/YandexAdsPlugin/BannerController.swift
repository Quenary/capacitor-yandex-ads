import Capacitor
import UIKit
import YandexMobileAds

@MainActor
final class BannerController: NSObject, BannerAdViewDelegate {
    private weak var emitter: PluginEventEmitter?
    private weak var plugin: CAPPlugin?

    private var bannerAdView: BannerAdView?
    private var pendingLoad: CAPPluginCall?
    private var loaded = false
    private var shown = false
    private var overlap = false
    private var top = false
    private var originalWebViewFrame: CGRect?
    private var bannerConstraints: [NSLayoutConstraint] = []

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
            pendingLoad.reject("Banner load already in progress")
        }
        pendingLoad = call
        loaded = false
        overlap = call.getBool("overlap", false)
        top = call.getString("position", "bottom") == "top"

        detach()
        destroyBanner()

        let width = containerWidth()
        let adSize = BannerAdSize.sticky(containerWidth: width)
        let banner = BannerAdView(adSize: adSize)
        banner.delegate = self
        banner.translatesAutoresizingMaskIntoConstraints = false
        bannerAdView = banner
        banner.loadAd(with: AdRequest(adUnitID: adUnitId))
    }

    func show(_ call: CAPPluginCall) {
        guard loaded, let banner = bannerAdView, let hostView = plugin?.bridge?.viewController?.view else {
            call.reject("Banner is not loaded")
            return
        }
        if shown {
            call.resolve()
            return
        }

        banner.removeFromSuperview()
        hostView.addSubview(banner)

        let height = banner.adSize.size.height
        let topAnchor = top
            ? banner.topAnchor.constraint(equalTo: hostView.safeAreaLayoutGuide.topAnchor)
            : banner.bottomAnchor.constraint(equalTo: hostView.safeAreaLayoutGuide.bottomAnchor)

        bannerConstraints = [
            banner.leadingAnchor.constraint(equalTo: hostView.leadingAnchor),
            banner.trailingAnchor.constraint(equalTo: hostView.trailingAnchor),
            topAnchor,
        ]
        NSLayoutConstraint.activate(bannerConstraints)

        if !overlap, let webView = plugin?.bridge?.webView {
            if originalWebViewFrame == nil {
                originalWebViewFrame = webView.frame
            }
            var frame = originalWebViewFrame ?? webView.frame
            if top {
                frame.origin.y += height
            }
            frame.size.height -= height
            webView.frame = frame
        }

        shown = true
        call.resolve()
    }

    func hide(_ call: CAPPluginCall) {
        detach()
        call.resolve()
    }

    func destroy() {
        pendingLoad?.reject("Plugin is being destroyed")
        pendingLoad = nil
        detach()
        destroyBanner()
    }

    func bannerAdViewDidLoad(_ bannerAdView: BannerAdView) {
        loaded = true
        emitter?.emit(PluginEvents.bannerLoaded, data: [:])
        pendingLoad?.resolve()
        pendingLoad = nil
    }

    func bannerAdViewDidFailLoading(_ bannerAdView: BannerAdView, error: Error) {
        loaded = false
        emitter?.emit(
            PluginEvents.bannerFailedToLoad,
            data: EventPayload.error(message: error.localizedDescription)
        )
        pendingLoad?.reject(error.localizedDescription)
        pendingLoad = nil
        destroyBanner()
    }

    func bannerAdViewDidClick(_ bannerAdView: BannerAdView) {
        emitter?.emit(PluginEvents.bannerClicked, data: [:])
    }

    func bannerAdView(_ bannerAdView: BannerAdView, didTrackImpression impressionData: ImpressionData?) {
        emitter?.emit(
            PluginEvents.bannerImpression,
            data: EventPayload.impression(raw: impressionData?.rawData)
        )
    }

    private func containerWidth() -> CGFloat {
        if let width = plugin?.bridge?.webView?.bounds.width, width > 0 {
            return width
        }
        return UIScreen.main.bounds.width
    }

    private func detach() {
        NSLayoutConstraint.deactivate(bannerConstraints)
        bannerConstraints = []
        bannerAdView?.removeFromSuperview()
        if let originalWebViewFrame, let webView = plugin?.bridge?.webView {
            webView.frame = originalWebViewFrame
        }
        originalWebViewFrame = nil
        shown = false
    }

    private func destroyBanner() {
        bannerAdView?.delegate = nil
        bannerAdView = nil
        loaded = false
        shown = false
    }
}
