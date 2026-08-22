package com.quenary.plugins.yandexads;

import android.app.Activity;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import com.yandex.mobile.ads.common.AdError;
import com.yandex.mobile.ads.common.AdRequest;
import com.yandex.mobile.ads.common.AdRequestError;
import com.yandex.mobile.ads.common.ImpressionData;
import com.yandex.mobile.ads.interstitial.InterstitialAd;
import com.yandex.mobile.ads.interstitial.InterstitialAdEventListener;
import com.yandex.mobile.ads.interstitial.InterstitialAdLoadListener;
import com.yandex.mobile.ads.interstitial.InterstitialAdLoader;

final class InterstitialController {

    private final PluginEventEmitter emitter;
    private final Activity activity;

    @Nullable
    private InterstitialAdLoader loader;

    @Nullable
    private InterstitialAd interstitialAd;

    @Nullable
    private PluginCall pendingLoad;

    InterstitialController(PluginEventEmitter emitter, Activity activity) {
        this.emitter = emitter;
        this.activity = activity;
    }

    void load(PluginCall call) {
        String adUnitId = call.getString("adUnitId");
        if (adUnitId == null || adUnitId.isEmpty()) {
            call.reject("adUnitId is required");
            return;
        }

        if (pendingLoad != null) {
            pendingLoad.reject("Interstitial load already in progress");
            pendingLoad = null;
        }

        pendingLoad = call;
        clearAd();
        ensureLoader();
        loader.loadAd(new AdRequest.Builder(adUnitId).build(), loadListener);
    }

    void show(PluginCall call) {
        if (interstitialAd == null) {
            call.reject("Interstitial is not loaded");
            return;
        }
        interstitialAd.show(activity);
        call.resolve();
    }

    void destroy() {
        if (pendingLoad != null) {
            pendingLoad.reject("Plugin is being destroyed");
            pendingLoad = null;
        }
        clearAd();
        loader = null;
    }

    private void ensureLoader() {
        if (loader == null) {
            loader = new InterstitialAdLoader(activity);
        }
    }

    private void clearAd() {
        if (interstitialAd != null) {
            interstitialAd.setAdEventListener(null);
            interstitialAd = null;
        }
    }

    private final InterstitialAdLoadListener loadListener = new InterstitialAdLoadListener() {
        @Override
        public void onAdLoaded(@NonNull InterstitialAd ad) {
            interstitialAd = ad;
            ad.setAdEventListener(eventListener);
            emitter.emit(PluginEvents.INTERSTITIAL_LOADED, EventPayload.empty());
            if (pendingLoad != null) {
                pendingLoad.resolve();
                pendingLoad = null;
            }
        }

        @Override
        public void onAdFailedToLoad(@NonNull AdRequestError error) {
            clearAd();
            emitter.emit(PluginEvents.INTERSTITIAL_FAILED_TO_LOAD, EventPayload.fromAdRequestError(error));
            if (pendingLoad != null) {
                pendingLoad.reject(error.getDescription());
                pendingLoad = null;
            }
        }
    };

    private final InterstitialAdEventListener eventListener = new InterstitialAdEventListener() {
        @Override
        public void onAdShown() {
            emitter.emit(PluginEvents.INTERSTITIAL_SHOWN, EventPayload.empty());
        }

        @Override
        public void onAdFailedToShow(@NonNull AdError error) {
            emitter.emit(PluginEvents.INTERSTITIAL_FAILED_TO_SHOW, EventPayload.error(error.getDescription(), null));
            clearAd();
        }

        @Override
        public void onAdDismissed() {
            emitter.emit(PluginEvents.INTERSTITIAL_DISMISSED, EventPayload.empty());
            clearAd();
        }

        @Override
        public void onAdClicked() {
            emitter.emit(PluginEvents.INTERSTITIAL_CLICKED, EventPayload.empty());
        }

        @Override
        public void onAdImpression(@Nullable ImpressionData impressionData) {
            emitter.emit(PluginEvents.INTERSTITIAL_IMPRESSION, EventPayload.impression(impressionData));
        }
    };
}
