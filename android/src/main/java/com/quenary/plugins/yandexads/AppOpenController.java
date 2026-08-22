package com.quenary.plugins.yandexads;

import android.app.Activity;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import com.yandex.mobile.ads.appopenad.AppOpenAd;
import com.yandex.mobile.ads.appopenad.AppOpenAdEventListener;
import com.yandex.mobile.ads.appopenad.AppOpenAdLoadListener;
import com.yandex.mobile.ads.appopenad.AppOpenAdLoader;
import com.yandex.mobile.ads.common.AdError;
import com.yandex.mobile.ads.common.AdRequest;
import com.yandex.mobile.ads.common.AdRequestError;
import com.yandex.mobile.ads.common.ImpressionData;

final class AppOpenController {

    private final PluginEventEmitter emitter;
    private final Activity activity;

    @Nullable
    private AppOpenAdLoader loader;

    @Nullable
    private AppOpenAd appOpenAd;

    @Nullable
    private PluginCall pendingLoad;

    AppOpenController(PluginEventEmitter emitter, Activity activity) {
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
            pendingLoad.reject("App open load already in progress");
            pendingLoad = null;
        }

        pendingLoad = call;
        clearAd();
        ensureLoader();
        loader.loadAd(new AdRequest.Builder(adUnitId).build(), loadListener);
    }

    void show(PluginCall call) {
        if (appOpenAd == null) {
            call.reject("App open ad is not loaded");
            return;
        }
        appOpenAd.show(activity);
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
            loader = new AppOpenAdLoader(activity.getApplication());
        }
    }

    private void clearAd() {
        if (appOpenAd != null) {
            appOpenAd.setAdEventListener(null);
            appOpenAd = null;
        }
    }

    private final AppOpenAdLoadListener loadListener = new AppOpenAdLoadListener() {
        @Override
        public void onAdLoaded(@NonNull AppOpenAd ad) {
            appOpenAd = ad;
            ad.setAdEventListener(eventListener);
            emitter.emit(PluginEvents.APP_OPEN_LOADED, EventPayload.empty());
            if (pendingLoad != null) {
                pendingLoad.resolve();
                pendingLoad = null;
            }
        }

        @Override
        public void onAdFailedToLoad(@NonNull AdRequestError error) {
            clearAd();
            emitter.emit(PluginEvents.APP_OPEN_FAILED_TO_LOAD, EventPayload.fromAdRequestError(error));
            if (pendingLoad != null) {
                pendingLoad.reject(error.getDescription());
                pendingLoad = null;
            }
        }
    };

    private final AppOpenAdEventListener eventListener = new AppOpenAdEventListener() {
        @Override
        public void onAdShown() {
            emitter.emit(PluginEvents.APP_OPEN_SHOWN, EventPayload.empty());
        }

        @Override
        public void onAdFailedToShow(@NonNull AdError error) {
            emitter.emit(PluginEvents.APP_OPEN_FAILED_TO_SHOW, EventPayload.error(error.getDescription(), null));
            clearAd();
        }

        @Override
        public void onAdDismissed() {
            emitter.emit(PluginEvents.APP_OPEN_DISMISSED, EventPayload.empty());
            clearAd();
        }

        @Override
        public void onAdClicked() {
            emitter.emit(PluginEvents.APP_OPEN_CLICKED, EventPayload.empty());
        }

        @Override
        public void onAdImpression(@Nullable ImpressionData impressionData) {
            emitter.emit(PluginEvents.APP_OPEN_IMPRESSION, EventPayload.impression(impressionData));
        }
    };
}
