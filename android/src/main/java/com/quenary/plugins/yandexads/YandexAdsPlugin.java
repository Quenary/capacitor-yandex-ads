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

    @Override
    public void load() {
        Activity activity = getActivity();
        bannerController = new BannerController(this, getBridge().getWebView());
        interstitialController = new InterstitialController(this, activity);
        rewardedController = new RewardedController(this, activity);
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
    }

    private void runIfInitialized(PluginCall call, Runnable action) {
        if (!sdkInitialized) {
            call.reject("SDK is not initialized. Call initialize() first.", "not_initialized");
            return;
        }
        getActivity().runOnUiThread(action);
    }
}
