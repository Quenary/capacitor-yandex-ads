package com.quenary.plugins.yandexads;

import android.app.Activity;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSObject;
import com.getcapacitor.PluginCall;
import com.yandex.mobile.ads.banner.BannerAdEventListener;
import com.yandex.mobile.ads.banner.BannerAdSize;
import com.yandex.mobile.ads.banner.BannerAdView;
import com.yandex.mobile.ads.common.AdRequest;
import com.yandex.mobile.ads.common.AdRequestError;
import com.yandex.mobile.ads.common.ImpressionData;

final class BannerController {

    private final PluginEventEmitter emitter;
    private final View webView;

    @Nullable
    private BannerAdView bannerAdView;

    @Nullable
    private PluginCall pendingLoad;

    @Nullable
    private BannerAdSize adSize;

    private boolean loaded;
    private boolean shown;
    private boolean overlap;
    private boolean top;
    private int appliedMarginPx;

    BannerController(PluginEventEmitter emitter, View webView) {
        this.emitter = emitter;
        this.webView = webView;
    }

    void load(Activity activity, PluginCall call) {
        String adUnitId = call.getString("adUnitId");
        if (adUnitId == null || adUnitId.isEmpty()) {
            call.reject("adUnitId is required");
            return;
        }

        if (pendingLoad != null) {
            pendingLoad.reject("Banner load already in progress");
            pendingLoad = null;
        }

        pendingLoad = call;
        loaded = false;
        overlap = Boolean.TRUE.equals(call.getBoolean("overlap", false));
        top = "top".equals(call.getString("position", "bottom"));

        detach();
        destroyBanner();

        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        int widthPixels = webView.getWidth();
        if (widthPixels <= 0) {
            widthPixels = metrics.widthPixels;
        }
        int adWidth = Math.round(widthPixels / metrics.density);
        adSize = BannerAdSize.sticky(activity, adWidth);

        bannerAdView = new BannerAdView(activity);
        bannerAdView.setAdSize(adSize);
        bannerAdView.setBannerAdEventListener(
            new BannerAdEventListener() {
                @Override
                public void onAdLoaded() {
                    loaded = true;
                    emitter.emit(PluginEvents.BANNER_LOADED, EventPayload.empty());
                    resolvePending();
                }

                @Override
                public void onAdFailedToLoad(@NonNull AdRequestError error) {
                    loaded = false;
                    JSObject payload = EventPayload.fromAdRequestError(error);
                    emitter.emit(PluginEvents.BANNER_FAILED_TO_LOAD, payload);
                    rejectPending(error.getDescription());
                    destroyBanner();
                }

                @Override
                public void onAdClicked() {
                    emitter.emit(PluginEvents.BANNER_CLICKED, EventPayload.empty());
                }

                @Override
                public void onImpression(@Nullable ImpressionData impressionData) {
                    emitter.emit(PluginEvents.BANNER_IMPRESSION, EventPayload.impression(impressionData));
                }
            }
        );
        bannerAdView.loadAd(new AdRequest.Builder(adUnitId).build());
    }

    void show(Activity activity, PluginCall call) {
        if (!loaded || bannerAdView == null || adSize == null) {
            call.reject("Banner is not loaded");
            return;
        }
        if (shown) {
            call.resolve();
            return;
        }

        ViewGroup parent = (ViewGroup) webView.getParent();
        if (parent == null) {
            call.reject("WebView parent is not available");
            return;
        }

        if (bannerAdView.getParent() instanceof ViewGroup) {
            ((ViewGroup) bannerAdView.getParent()).removeView(bannerAdView);
        }

        FrameLayout.LayoutParams bannerParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        bannerParams.gravity = top ? Gravity.TOP : Gravity.BOTTOM;

        if (!(parent instanceof FrameLayout)) {
            FrameLayout overlay = new FrameLayout(activity);
            overlay.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            int index = parent.indexOfChild(webView);
            parent.addView(overlay, index + 1);
            overlay.addView(bannerAdView, bannerParams);
        } else {
            parent.addView(bannerAdView, bannerParams);
        }

        if (!overlap) {
            appliedMarginPx = Math.round(adSize.getHeight() * activity.getResources().getDisplayMetrics().density);
            applyWebViewMargin(appliedMarginPx);
        }

        shown = true;
        call.resolve();
    }

    void hide(PluginCall call) {
        detach();
        call.resolve();
    }

    void destroy() {
        if (pendingLoad != null) {
            pendingLoad.reject("Plugin is being destroyed");
            pendingLoad = null;
        }
        detach();
        destroyBanner();
    }

    private void detach() {
        if (bannerAdView != null && bannerAdView.getParent() instanceof ViewGroup) {
            ((ViewGroup) bannerAdView.getParent()).removeView(bannerAdView);
        }
        if (appliedMarginPx != 0) {
            applyWebViewMargin(0);
            appliedMarginPx = 0;
        }
        shown = false;
    }

    private void applyWebViewMargin(int marginPx) {
        ViewGroup.LayoutParams layoutParams = webView.getLayoutParams();
        if (layoutParams instanceof ViewGroup.MarginLayoutParams marginParams) {
            marginParams.topMargin = top ? marginPx : 0;
            marginParams.bottomMargin = top ? 0 : marginPx;
            webView.setLayoutParams(marginParams);
        } else {
            webView.setPadding(webView.getPaddingLeft(), top ? marginPx : 0, webView.getPaddingRight(), top ? 0 : marginPx);
        }
    }

    private void destroyBanner() {
        if (bannerAdView != null) {
            bannerAdView.setBannerAdEventListener(null);
            bannerAdView.destroy();
            bannerAdView = null;
        }
        adSize = null;
        loaded = false;
        shown = false;
    }

    private void resolvePending() {
        if (pendingLoad != null) {
            pendingLoad.resolve();
            pendingLoad = null;
        }
    }

    private void rejectPending(String message) {
        if (pendingLoad != null) {
            pendingLoad.reject(message);
            pendingLoad = null;
        }
    }
}
