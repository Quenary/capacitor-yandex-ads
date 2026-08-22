package com.quenary.plugins.yandexads;

import android.app.Activity;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.yandex.mobile.ads.common.YandexAds;

@CapacitorPlugin(name = "YandexAds")
public class YandexAdsPlugin extends Plugin implements PluginEventEmitter {

    private boolean sdkInitialized = false;
    private BannerController bannerController;
    private InterstitialController interstitialController;
    private RewardedController rewardedController;
    private AppOpenController appOpenController;
    private NativeController nativeController;
    private FeedController feedController;

    @Override
    public void load() {
        Activity activity = getActivity();
        bannerController = new BannerController(this, getBridge().getWebView());
        interstitialController = new InterstitialController(this, activity);
        rewardedController = new RewardedController(this, activity);
        appOpenController = new AppOpenController(this, activity);
        nativeController = new NativeController(this, getBridge().getWebView());
        feedController = new FeedController(this, getBridge().getWebView());
    }

    @Override
    public void emit(String eventName, JSObject data) {
        notifyListeners(eventName, data);
    }

    @PluginMethod
    public void setUserConsent(PluginCall call) {
        Boolean value = call.getBoolean("value");
        if (value == null) {
            call.reject("value is required");
            return;
        }
        getActivity().runOnUiThread(() -> {
            YandexAds.setUserConsent(value);
            call.resolve();
        });
    }

    @PluginMethod
    public void initialize(PluginCall call) {
        getActivity().runOnUiThread(() -> {
            if (sdkInitialized) {
                call.resolve();
                return;
            }
            YandexAds.initialize(getContext(), () -> {
                sdkInitialized = true;
                call.resolve();
            });
        });
    }

    @PluginMethod
    public void loadBanner(PluginCall call) {
        runIfInitialized(call, () -> bannerController.load(getActivity(), call));
    }

    @PluginMethod
    public void showBanner(PluginCall call) {
        runIfInitialized(call, () -> bannerController.show(getActivity(), call));
    }

    @PluginMethod
    public void hideBanner(PluginCall call) {
        getActivity().runOnUiThread(() -> bannerController.hide(call));
    }

    @PluginMethod
    public void loadInterstitial(PluginCall call) {
        runIfInitialized(call, () -> interstitialController.load(call));
    }

    @PluginMethod
    public void showInterstitial(PluginCall call) {
        runIfInitialized(call, () -> interstitialController.show(call));
    }

    @PluginMethod
    public void loadRewardedVideo(PluginCall call) {
        runIfInitialized(call, () -> rewardedController.load(call));
    }

    @PluginMethod
    public void showRewardedVideo(PluginCall call) {
        runIfInitialized(call, () -> rewardedController.show(call));
    }

    @PluginMethod
    public void loadAppOpen(PluginCall call) {
        runIfInitialized(call, () -> appOpenController.load(call));
    }

    @PluginMethod
    public void showAppOpen(PluginCall call) {
        runIfInitialized(call, () -> appOpenController.show(call));
    }

    @PluginMethod
    public void loadNative(PluginCall call) {
        runIfInitialized(call, () -> nativeController.load(getActivity(), call));
    }

    @PluginMethod
    public void showNative(PluginCall call) {
        runIfInitialized(call, () -> nativeController.show(getActivity(), call));
    }

    @PluginMethod
    public void hideNative(PluginCall call) {
        getActivity().runOnUiThread(() -> nativeController.hide(call));
    }

    @PluginMethod
    public void loadFeed(PluginCall call) {
        runIfInitialized(call, () -> feedController.load(getActivity(), call));
    }

    @PluginMethod
    public void showFeed(PluginCall call) {
        runIfInitialized(call, () -> feedController.show(getActivity(), call));
    }

    @PluginMethod
    public void hideFeed(PluginCall call) {
        getActivity().runOnUiThread(() -> feedController.hide(call));
    }

    @Override
    protected void handleOnDestroy() {
        if (bannerController != null) {
            bannerController.destroy();
        }
        if (interstitialController != null) {
            interstitialController.destroy();
        }
        if (rewardedController != null) {
            rewardedController.destroy();
        }
        if (appOpenController != null) {
            appOpenController.destroy();
        }
        if (nativeController != null) {
            nativeController.destroy();
        }
        if (feedController != null) {
            feedController.destroy();
        }
    }

    private void runIfInitialized(PluginCall call, Runnable action) {
        if (!sdkInitialized) {
            call.reject("SDK is not initialized. Call initialize() first.", "not_initialized");
            return;
        }
        getActivity().runOnUiThread(action);
    }
}
