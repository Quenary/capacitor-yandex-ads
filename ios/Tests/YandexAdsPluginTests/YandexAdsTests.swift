import XCTest
@testable import YandexAdsPlugin

class YandexAdsTests: XCTestCase {
    func testPluginRegistersExpectedMethods() {
        let plugin = YandexAdsPlugin()
        let names = Set(plugin.pluginMethods.map { $0.name })
        XCTAssertTrue(names.contains("initialize"))
        XCTAssertTrue(names.contains("loadBanner"))
        XCTAssertTrue(names.contains("loadInterstitial"))
        XCTAssertTrue(names.contains("loadRewardedVideo"))
        XCTAssertTrue(names.contains("loadAppOpen"))
        XCTAssertTrue(names.contains("showAppOpen"))
        XCTAssertTrue(names.contains("loadNative"))
        XCTAssertTrue(names.contains("showNative"))
        XCTAssertTrue(names.contains("hideNative"))
        XCTAssertTrue(names.contains("loadFeed"))
        XCTAssertTrue(names.contains("showFeed"))
        XCTAssertTrue(names.contains("hideFeed"))
        XCTAssertFalse(names.contains("echo"))
    }
}
