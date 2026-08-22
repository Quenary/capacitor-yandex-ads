package com.quenary.plugins.yandexads;

import android.app.Activity;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSObject;
import com.getcapacitor.PluginCall;
import com.yandex.mobile.ads.common.AdError;
import com.yandex.mobile.ads.common.AdRequest;
import com.yandex.mobile.ads.common.AdRequestError;
import com.yandex.mobile.ads.common.ImpressionData;
import com.yandex.mobile.ads.rewarded.Reward;
import com.yandex.mobile.ads.rewarded.RewardedAd;
import com.yandex.mobile.ads.rewarded.RewardedAdEventListener;
import com.yandex.mobile.ads.rewarded.RewardedAdLoadListener;
import com.yandex.mobile.ads.rewarded.RewardedAdLoader;

final class RewardedController {

    private final PluginEventEmitter emitter;
    private final Activity activity;

    @Nullable
    private RewardedAdLoader loader;

    @Nullable
    private RewardedAd rewardedAd;

    @Nullable
    private PluginCall pendingLoad;

    RewardedController(PluginEventEmitter emitter, Activity activity) {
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
            pendingLoad.reject("Rewarded video load already in progress");
            pendingLoad = null;
        }

        pendingLoad = call;
        clearAd();
        ensureLoader();
        loader.loadAd(new AdRequest.Builder(adUnitId).build(), loadListener);
    }

    void show(PluginCall call) {
        if (rewardedAd == null) {
            call.reject("Rewarded video is not loaded");
            return;
        }
        rewardedAd.show(activity);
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
            loader = new RewardedAdLoader(activity);
        }
    }

    private void clearAd() {
        if (rewardedAd != null) {
            rewardedAd.setAdEventListener(null);
            rewardedAd = null;
        }
    }

    private final RewardedAdLoadListener loadListener = new RewardedAdLoadListener() {
        @Override
        public void onAdLoaded(@NonNull RewardedAd ad) {
            rewardedAd = ad;
            ad.setAdEventListener(eventListener);
            emitter.emit(PluginEvents.REWARDED_LOADED, EventPayload.empty());
            if (pendingLoad != null) {
                pendingLoad.resolve();
                pendingLoad = null;
            }
        }

        @Override
        public void onAdFailedToLoad(@NonNull AdRequestError error) {
            clearAd();
            emitter.emit(PluginEvents.REWARDED_FAILED_TO_LOAD, EventPayload.fromAdRequestError(error));
            if (pendingLoad != null) {
                pendingLoad.reject(error.getDescription());
                pendingLoad = null;
            }
        }
    };

    private final RewardedAdEventListener eventListener = new RewardedAdEventListener() {
        @Override
        public void onAdShown() {
            emitter.emit(PluginEvents.REWARDED_SHOWN, EventPayload.empty());
        }

        @Override
        public void onAdFailedToShow(@NonNull AdError error) {
            emitter.emit(PluginEvents.REWARDED_FAILED_TO_SHOW, EventPayload.error(error.getDescription(), null));
            clearAd();
        }

        @Override
        public void onAdDismissed() {
            emitter.emit(PluginEvents.REWARDED_DISMISSED, EventPayload.empty());
            clearAd();
        }

        @Override
        public void onAdClicked() {
            emitter.emit(PluginEvents.REWARDED_CLICKED, EventPayload.empty());
        }

        @Override
        public void onAdImpression(@Nullable ImpressionData impressionData) {
            emitter.emit(PluginEvents.REWARDED_IMPRESSION, EventPayload.impression(impressionData));
        }

        @Override
        public void onRewarded(@NonNull Reward reward) {
            JSObject data = new JSObject();
            data.put("type", reward.getType());
            data.put("amount", reward.getAmount());
            emitter.emit(PluginEvents.REWARDED_REWARDED, data);
        }
    };
}
