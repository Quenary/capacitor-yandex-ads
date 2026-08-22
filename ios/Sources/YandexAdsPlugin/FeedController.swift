import Capacitor
import UIKit
import YandexMobileAds

@MainActor
final class FeedController: NSObject, FeedAdDelegate {
    private weak var emitter: PluginEventEmitter?
    private weak var plugin: CAPPlugin?
    private var feedAd: FeedAd?
    private var feedAdAdapter: FeedAdCollectionViewAdapter?
    private var container: UIView?
    private var collectionView: UICollectionView?
    private var pendingLoad: CAPPluginCall?
    private var loaded = false
    private var shown = false
    private var overlap = true
    private var originalWebViewFrame: CGRect?
    private var containerConstraints: [NSLayoutConstraint] = []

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
            pendingLoad.reject("Feed load already in progress")
        }
        pendingLoad = call
        loaded = false
        overlap = call.getBool("overlap", true)
        let cornerRadius = CGFloat(call.getDouble("cardCornerRadius") ?? 16)

        detach()
        clearFeed()

        let width = containerWidth()
        let cardWidth = max(width - 48, 1)
        let appearance = FeedAdAppearance(cardWidth: cardWidth, cardCornerRadius: cornerRadius)
        let request = AdRequest(adUnitID: adUnitId)
        let feedAd = FeedAd(requestConfiguration: request, appearance: appearance)
        feedAd.delegate = self
        self.feedAd = feedAd
        feedAd.loadAd()
    }

    func show(_ call: CAPPluginCall) {
        guard loaded, let feedAd, let hostView = plugin?.bridge?.viewController?.view else {
            call.reject("Feed is not loaded")
            return
        }
        if shown {
            call.resolve()
            return
        }

        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .vertical
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .systemBackground
        collectionView.translatesAutoresizingMaskIntoConstraints = false

        let adapter = FeedAdCollectionViewAdapter(feedAd: feedAd)
        adapter.registerCells(in: collectionView)
        collectionView.dataSource = adapter.dataSource
        collectionView.delegate = adapter.delegate
        feedAdAdapter = adapter
        self.collectionView = collectionView

        let closeButton = UIButton(type: .system)
        closeButton.setTitle("Close", for: .normal)
        closeButton.translatesAutoresizingMaskIntoConstraints = false
        closeButton.addTarget(self, action: #selector(closeTapped), for: .touchUpInside)

        let container = UIView()
        container.backgroundColor = .systemBackground
        container.translatesAutoresizingMaskIntoConstraints = false
        container.addSubview(closeButton)
        container.addSubview(collectionView)
        self.container = container
        hostView.addSubview(container)

        var constraints = [
            closeButton.topAnchor.constraint(equalTo: container.safeAreaLayoutGuide.topAnchor, constant: 8),
            closeButton.trailingAnchor.constraint(equalTo: container.trailingAnchor, constant: -16),
            collectionView.topAnchor.constraint(equalTo: closeButton.bottomAnchor, constant: 8),
            collectionView.leadingAnchor.constraint(equalTo: container.leadingAnchor),
            collectionView.trailingAnchor.constraint(equalTo: container.trailingAnchor),
            collectionView.bottomAnchor.constraint(equalTo: container.bottomAnchor),
            container.leadingAnchor.constraint(equalTo: hostView.leadingAnchor),
            container.trailingAnchor.constraint(equalTo: hostView.trailingAnchor),
            container.bottomAnchor.constraint(equalTo: hostView.bottomAnchor),
        ]
        if overlap {
            constraints.append(container.topAnchor.constraint(equalTo: hostView.topAnchor))
        } else {
            constraints.append(container.heightAnchor.constraint(equalTo: hostView.heightAnchor, multiplier: 0.55))
        }
        containerConstraints = constraints
        NSLayoutConstraint.activate(containerConstraints)
        hostView.layoutIfNeeded()

        if !overlap, let webView = plugin?.bridge?.webView {
            if originalWebViewFrame == nil {
                originalWebViewFrame = webView.frame
            }
            let height = container.bounds.height
            var frame = originalWebViewFrame ?? webView.frame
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
        clearFeed()
    }

    func feedAdDidLoad(_ feedAd: FeedAd) {
        loaded = true
        emitter?.emit(PluginEvents.feedLoaded, data: [:])
        pendingLoad?.resolve()
        pendingLoad = nil
    }

    func feedAd(_ feedAd: FeedAd, didFailToLoadWithError error: Error) {
        if !loaded {
            emitter?.emit(
                PluginEvents.feedFailedToLoad,
                data: EventPayload.error(message: error.localizedDescription)
            )
            pendingLoad?.reject(error.localizedDescription)
            pendingLoad = nil
        }
    }

    func feedAdDidClick(_ feedAd: FeedAd) {
        emitter?.emit(PluginEvents.feedClicked, data: [:])
    }

    func feedAd(_ feedAd: FeedAd, didTrackImpression impressionData: ImpressionData?) {
        emitter?.emit(
            PluginEvents.feedImpression,
            data: EventPayload.impression(raw: impressionData?.rawData)
        )
    }

    func feedAdDidUpdateDataSource(_ feedAd: FeedAd) {
        collectionView?.reloadData()
    }

    @objc
    private func closeTapped() {
        detach()
    }

    private func containerWidth() -> CGFloat {
        if let width = plugin?.bridge?.webView?.bounds.width, width > 0 {
            return width
        }
        return UIScreen.main.bounds.width
    }

    private func detach() {
        NSLayoutConstraint.deactivate(containerConstraints)
        containerConstraints = []
        container?.removeFromSuperview()
        container = nil
        collectionView = nil
        feedAdAdapter = nil
        if let originalWebViewFrame, let webView = plugin?.bridge?.webView {
            webView.frame = originalWebViewFrame
        }
        originalWebViewFrame = nil
        shown = false
    }

    private func clearFeed() {
        feedAd?.delegate = nil
        feedAd = nil
        loaded = false
        shown = false
    }
}
