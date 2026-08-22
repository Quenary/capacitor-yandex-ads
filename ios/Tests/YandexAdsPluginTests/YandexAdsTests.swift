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
        XCTAssertFalse(names.contains("echo"))
    }
}
