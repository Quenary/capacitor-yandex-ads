import Capacitor
import UIKit
import YandexMobileAds

@MainActor
final class NativeController: NSObject, NativeAdDelegate {
    private weak var emitter: PluginEventEmitter?
    private weak var plugin: CAPPlugin?
    private let loader = NativeAdLoader()
    private var nativeAd: NativeAd?
    private var nativeAdView: PluginNativeAdView?
    private var pendingLoad: CAPPluginCall?
    private var loaded = false
    private var shown = false
    private var overlap = false
    private var top = false
    private var originalWebViewFrame: CGRect?
    private var adConstraints: [NSLayoutConstraint] = []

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
            pendingLoad.reject("Native ad load already in progress")
        }
        pendingLoad = call
        loaded = false
        overlap = call.getBool("overlap", false)
        top = call.getString("position", "bottom") == "top"

        detach()
        clearAd()

        let appearance = NativeAppearance.from(call)
        loader.loadAd(with: AdRequest(adUnitID: adUnitId), options: NativeAdOptions()) { [weak self] result in
            Task { @MainActor in
                guard let self else { return }
                switch result {
                case .success(let ad):
                    do {
                        let adView = PluginNativeAdView()
                        adView.applyAppearance(
                            backgroundColor: appearance.backgroundColor,
                            titleColor: appearance.titleColor,
                            bodyColor: appearance.bodyColor,
                            ctaBackgroundColor: appearance.ctaBackgroundColor,
                            ctaTextColor: appearance.ctaTextColor,
                            cornerRadius: appearance.cornerRadius
                        )
                        ad.delegate = self
                        try ad.bind(with: adView)
                        self.nativeAd = ad
                        self.nativeAdView = adView
                        self.loaded = true
                        self.emitter?.emit(PluginEvents.nativeLoaded, data: [:])
                        self.pendingLoad?.resolve()
                        self.pendingLoad = nil
                    } catch {
                        self.clearAd()
                        self.emitter?.emit(
                            PluginEvents.nativeFailedToLoad,
                            data: EventPayload.error(message: error.localizedDescription)
                        )
                        self.pendingLoad?.reject(error.localizedDescription)
                        self.pendingLoad = nil
                    }
                case .failure(let error):
                    self.clearAd()
                    self.emitter?.emit(
                        PluginEvents.nativeFailedToLoad,
                        data: EventPayload.error(message: error.localizedDescription)
                    )
                    self.pendingLoad?.reject(error.localizedDescription)
                    self.pendingLoad = nil
                }
            }
        }
    }

    func show(_ call: CAPPluginCall) {
        guard loaded, let adView = nativeAdView, let hostView = plugin?.bridge?.viewController?.view else {
            call.reject("Native ad is not loaded")
            return
        }
        if shown {
            call.resolve()
            return
        }

        adView.removeFromSuperview()
        hostView.addSubview(adView)

        let edge = top
            ? adView.topAnchor.constraint(equalTo: hostView.safeAreaLayoutGuide.topAnchor)
            : adView.bottomAnchor.constraint(equalTo: hostView.safeAreaLayoutGuide.bottomAnchor)
        adConstraints = [
            adView.leadingAnchor.constraint(equalTo: hostView.leadingAnchor),
            adView.trailingAnchor.constraint(equalTo: hostView.trailingAnchor),
            edge,
        ]
        NSLayoutConstraint.activate(adConstraints)
        hostView.layoutIfNeeded()

        if !overlap, let webView = plugin?.bridge?.webView {
            if originalWebViewFrame == nil {
                originalWebViewFrame = webView.frame
            }
            let height = adView.bounds.height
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
        clearAd()
    }

    func nativeAdDidClick(_ ad: NativeAd) {
        emitter?.emit(PluginEvents.nativeClicked, data: [:])
    }

    func nativeAd(_ ad: NativeAd, didTrackImpression impressionData: ImpressionData?) {
        emitter?.emit(
            PluginEvents.nativeImpression,
            data: EventPayload.impression(raw: impressionData?.rawData)
        )
    }

    private func detach() {
        NSLayoutConstraint.deactivate(adConstraints)
        adConstraints = []
        nativeAdView?.removeFromSuperview()
        if let originalWebViewFrame, let webView = plugin?.bridge?.webView {
            webView.frame = originalWebViewFrame
        }
        originalWebViewFrame = nil
        shown = false
    }

    private func clearAd() {
        nativeAd?.delegate = nil
        nativeAd = nil
        nativeAdView = nil
        loaded = false
        shown = false
    }
}

private struct NativeAppearance {
    let backgroundColor: UIColor?
    let titleColor: UIColor?
    let bodyColor: UIColor?
    let ctaBackgroundColor: UIColor?
    let ctaTextColor: UIColor?
    let cornerRadius: CGFloat?

    static func from(_ call: CAPPluginCall) -> NativeAppearance {
        NativeAppearance(
            backgroundColor: ColorParser.color(from: call.getString("backgroundColor")),
            titleColor: ColorParser.color(from: call.getString("titleColor")),
            bodyColor: ColorParser.color(from: call.getString("bodyColor")),
            ctaBackgroundColor: ColorParser.color(from: call.getString("ctaBackgroundColor")),
            ctaTextColor: ColorParser.color(from: call.getString("ctaTextColor")),
            cornerRadius: call.getDouble("cornerRadius").map { CGFloat($0) }
        )
    }
}

enum ColorParser {
    static func color(from value: String?) -> UIColor? {
        guard var hex = value, !hex.isEmpty else {
            return nil
        }
        if hex.hasPrefix("#") {
            hex.removeFirst()
        }
        guard hex.count == 6 || hex.count == 8, let intValue = UInt64(hex, radix: 16) else {
            return nil
        }
        if hex.count == 8 {
            let alpha = CGFloat((intValue & 0xFF00_0000) >> 24) / 255
            let red = CGFloat((intValue & 0x00FF_0000) >> 16) / 255
            let green = CGFloat((intValue & 0x0000_FF00) >> 8) / 255
            let blue = CGFloat(intValue & 0x0000_00FF) / 255
            return UIColor(red: red, green: green, blue: blue, alpha: alpha)
        }
        let red = CGFloat((intValue & 0xFF0000) >> 16) / 255
        let green = CGFloat((intValue & 0x00FF00) >> 8) / 255
        let blue = CGFloat(intValue & 0x0000FF) / 255
        return UIColor(red: red, green: green, blue: blue, alpha: 1)
    }
}
