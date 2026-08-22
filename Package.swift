// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "QuenaryCapacitorYandexAds",
    platforms: [.iOS(.v15)],
    products: [
        .library(
            name: "QuenaryCapacitorYandexAds",
            targets: ["YandexAdsPlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "8.0.0")
    ],
    targets: [
        .target(
            name: "YandexAdsPlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm")
            ],
            path: "ios/Sources/YandexAdsPlugin"),
        .testTarget(
            name: "YandexAdsPluginTests",
            dependencies: ["YandexAdsPlugin"],
            path: "ios/Tests/YandexAdsPluginTests")
    ]
)