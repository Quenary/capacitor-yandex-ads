import UIKit
import YandexMobileAds

@MainActor
final class PluginNativeAdView: NativeAdView {
    let sponsoredLabelView = UILabel()
    let feedbackButtonView = UIButton(type: .system)
    let iconImage = UIImageView()
    let titleLabelView = UILabel()
    let faviconImage = UIImageView()
    let domainLabelView = UILabel()
    let bodyLabelView = UILabel()
    let priceLabelView = UILabel()
    let reviewCountLabelView = UILabel()
    let callToAction = UIButton(type: .system)
    let media = NativeMediaView()
    let warningLabelView = UILabel()

    override init(frame: CGRect) {
        super.init(frame: frame)
        setupUI()
        bindAssets()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        setupUI()
        bindAssets()
    }

    func applyAppearance(
        backgroundColor: UIColor?,
        titleColor: UIColor?,
        bodyColor: UIColor?,
        ctaBackgroundColor: UIColor?,
        ctaTextColor: UIColor?,
        cornerRadius: CGFloat?
    ) {
        if let backgroundColor {
            self.backgroundColor = backgroundColor
        }
        if let titleColor {
            titleLabelView.textColor = titleColor
        }
        if let bodyColor {
            bodyLabelView.textColor = bodyColor
        }
        if let ctaBackgroundColor {
            callToAction.backgroundColor = ctaBackgroundColor
        }
        if let ctaTextColor {
            callToAction.setTitleColor(ctaTextColor, for: .normal)
        }
        if let cornerRadius {
            layer.cornerRadius = cornerRadius
            clipsToBounds = true
        }
    }

    private func bindAssets() {
        sponsoredLabel = sponsoredLabelView
        feedbackButton = feedbackButtonView
        iconImageView = iconImage
        titleLabel = titleLabelView
        faviconImageView = faviconImage
        domainLabel = domainLabelView
        bodyLabel = bodyLabelView
        priceLabel = priceLabelView
        reviewCountLabel = reviewCountLabelView
        callToActionButton = callToAction
        mediaView = media
        warningLabel = warningLabelView
    }

    private func setupUI() {
        backgroundColor = .systemBackground
        translatesAutoresizingMaskIntoConstraints = false

        sponsoredLabelView.font = .systemFont(ofSize: 12)
        titleLabelView.font = .boldSystemFont(ofSize: 16)
        titleLabelView.numberOfLines = 2
        domainLabelView.font = .systemFont(ofSize: 12)
        bodyLabelView.font = .systemFont(ofSize: 14)
        bodyLabelView.numberOfLines = 3
        priceLabelView.font = .boldSystemFont(ofSize: 14)
        reviewCountLabelView.font = .systemFont(ofSize: 12)
        warningLabelView.font = .systemFont(ofSize: 11)
        warningLabelView.numberOfLines = 2
        iconImage.contentMode = .scaleAspectFit
        faviconImage.contentMode = .scaleAspectFit
        callToAction.titleLabel?.font = .boldSystemFont(ofSize: 16)
        media.translatesAutoresizingMaskIntoConstraints = false

        let header = UIStackView(arrangedSubviews: [sponsoredLabelView, feedbackButtonView])
        header.axis = .horizontal
        header.alignment = .center
        header.spacing = 8

        let domainRow = UIStackView(arrangedSubviews: [faviconImage, domainLabelView])
        domainRow.axis = .horizontal
        domainRow.alignment = .center
        domainRow.spacing = 4

        let titleColumn = UIStackView(arrangedSubviews: [titleLabelView, domainRow])
        titleColumn.axis = .vertical
        titleColumn.spacing = 4

        let identity = UIStackView(arrangedSubviews: [iconImage, titleColumn])
        identity.axis = .horizontal
        identity.alignment = .center
        identity.spacing = 8

        let priceRow = UIStackView(arrangedSubviews: [priceLabelView, reviewCountLabelView])
        priceRow.axis = .horizontal
        priceRow.spacing = 8

        let stack = UIStackView(arrangedSubviews: [
            header,
            identity,
            bodyLabelView,
            priceRow,
            callToAction,
            media,
            warningLabelView,
        ])
        stack.axis = .vertical
        stack.spacing = 8
        stack.translatesAutoresizingMaskIntoConstraints = false
        addSubview(stack)

        NSLayoutConstraint.activate([
            stack.topAnchor.constraint(equalTo: topAnchor, constant: 12),
            stack.leadingAnchor.constraint(equalTo: leadingAnchor, constant: 12),
            stack.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -12),
            stack.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -12),
            iconImage.widthAnchor.constraint(equalToConstant: 48),
            iconImage.heightAnchor.constraint(equalToConstant: 48),
            faviconImage.widthAnchor.constraint(equalToConstant: 16),
            faviconImage.heightAnchor.constraint(equalToConstant: 16),
            feedbackButtonView.widthAnchor.constraint(equalToConstant: 24),
            feedbackButtonView.heightAnchor.constraint(equalToConstant: 24),
            media.heightAnchor.constraint(greaterThanOrEqualToConstant: 160),
            callToAction.heightAnchor.constraint(equalToConstant: 44),
        ])
    }
}
