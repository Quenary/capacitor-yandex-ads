package com.quenary.plugins.yandexads;

import android.app.Activity;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import com.yandex.mobile.ads.common.AdRequest;
import com.yandex.mobile.ads.common.AdRequestError;
import com.yandex.mobile.ads.common.ImpressionData;
import com.yandex.mobile.ads.nativeads.MediaView;
import com.yandex.mobile.ads.nativeads.NativeAd;
import com.yandex.mobile.ads.nativeads.NativeAdEventListener;
import com.yandex.mobile.ads.nativeads.NativeAdException;
import com.yandex.mobile.ads.nativeads.NativeAdLoadListener;
import com.yandex.mobile.ads.nativeads.NativeAdLoader;
import com.yandex.mobile.ads.nativeads.NativeAdView;
import com.yandex.mobile.ads.nativeads.NativeAdViewBinder;

final class NativeController {

    private final PluginEventEmitter emitter;
    private final View webView;

    @Nullable
    private NativeAdLoader loader;

    @Nullable
    private NativeAd nativeAd;

    @Nullable
    private NativeAdView nativeAdView;

    @Nullable
    private PluginCall pendingLoad;

    @Nullable
    private AppearanceOptions appearance;

    private boolean loaded;
    private boolean shown;
    private boolean overlap;
    private boolean top;
    private int appliedMarginPx;

    NativeController(PluginEventEmitter emitter, View webView) {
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
            pendingLoad.reject("Native ad load already in progress");
            pendingLoad = null;
        }

        pendingLoad = call;
        loaded = false;
        overlap = Boolean.TRUE.equals(call.getBoolean("overlap", false));
        top = "top".equals(call.getString("position", "bottom"));
        appearance = AppearanceOptions.from(call);

        detach();
        clearAd();
        ensureLoader(activity);
        loader.loadAd(new AdRequest.Builder(adUnitId).build(), loadListener);
    }

    void show(Activity activity, PluginCall call) {
        if (!loaded || nativeAdView == null) {
            call.reject("Native ad is not loaded");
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

        if (nativeAdView.getParent() instanceof ViewGroup) {
            ((ViewGroup) nativeAdView.getParent()).removeView(nativeAdView);
        }

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = top ? Gravity.TOP : Gravity.BOTTOM;

        if (!(parent instanceof FrameLayout)) {
            FrameLayout overlay = new FrameLayout(activity);
            overlay.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            int index = parent.indexOfChild(webView);
            parent.addView(overlay, index + 1);
            overlay.addView(nativeAdView, params);
        } else {
            parent.addView(nativeAdView, params);
        }

        if (!overlap) {
            nativeAdView.post(() -> {
                appliedMarginPx = nativeAdView.getHeight();
                applyWebViewMargin(appliedMarginPx);
            });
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
        clearAd();
        loader = null;
    }

    private void ensureLoader(Activity activity) {
        if (loader == null) {
            loader = new NativeAdLoader(activity);
        }
    }

    private void bindAd(Activity activity, NativeAd ad) throws NativeAdException {
        NativeAdView view = (NativeAdView) LayoutInflater.from(activity).inflate(R.layout.yandex_native_ad, null, false);
        TextView title = view.findViewById(R.id.title);
        TextView body = view.findViewById(R.id.body);
        Button cta = view.findViewById(R.id.call_to_action);
        NativeAdViewBinder binder = new NativeAdViewBinder.Builder(view)
            .setAgeView(view.findViewById(R.id.age))
            .setBodyView(body)
            .setCallToActionView(cta)
            .setDomainView(view.findViewById(R.id.domain))
            .setFaviconView(view.findViewById(R.id.favicon))
            .setFeedbackView(view.findViewById(R.id.feedback))
            .setIconView(view.findViewById(R.id.icon))
            .setMediaView((MediaView) view.findViewById(R.id.media))
            .setPriceView(view.findViewById(R.id.price))
            .setReviewCountView(view.findViewById(R.id.review_count))
            .setSponsoredView(view.findViewById(R.id.sponsored))
            .setTitleView(title)
            .setWarningView(view.findViewById(R.id.warning))
            .build();
        ad.bindNativeAd(binder);
        ad.setNativeAdEventListener(eventListener);
        if (appearance != null) {
            appearance.apply(view, title, body, cta, cta);
        }
        nativeAdView = view;
        nativeAd = ad;
    }

    private void detach() {
        if (nativeAdView != null && nativeAdView.getParent() instanceof ViewGroup) {
            ((ViewGroup) nativeAdView.getParent()).removeView(nativeAdView);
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

    private void clearAd() {
        if (nativeAd != null) {
            nativeAd.setNativeAdEventListener(null);
            nativeAd = null;
        }
        nativeAdView = null;
        loaded = false;
        shown = false;
    }

    private final NativeAdLoadListener loadListener = new NativeAdLoadListener() {
        @Override
        public void onAdLoaded(@NonNull NativeAd ad) {
            Activity activity = webView.getContext() instanceof Activity ? (Activity) webView.getContext() : null;
            if (activity == null) {
                emitter.emit(PluginEvents.NATIVE_FAILED_TO_LOAD, EventPayload.error("Activity is not available", null));
                if (pendingLoad != null) {
                    pendingLoad.reject("Activity is not available");
                    pendingLoad = null;
                }
                return;
            }
            try {
                bindAd(activity, ad);
                loaded = true;
                emitter.emit(PluginEvents.NATIVE_LOADED, EventPayload.empty());
                if (pendingLoad != null) {
                    pendingLoad.resolve();
                    pendingLoad = null;
                }
            } catch (NativeAdException error) {
                clearAd();
                String message = error.getMessage() != null ? error.getMessage() : "Failed to bind native ad";
                emitter.emit(PluginEvents.NATIVE_FAILED_TO_LOAD, EventPayload.error(message, null));
                if (pendingLoad != null) {
                    pendingLoad.reject(message);
                    pendingLoad = null;
                }
            }
        }

        @Override
        public void onAdFailedToLoad(@NonNull AdRequestError error) {
            clearAd();
            emitter.emit(PluginEvents.NATIVE_FAILED_TO_LOAD, EventPayload.fromAdRequestError(error));
            if (pendingLoad != null) {
                pendingLoad.reject(error.getDescription());
                pendingLoad = null;
            }
        }
    };

    private final NativeAdEventListener eventListener = new NativeAdEventListener() {
        @Override
        public void onAdClicked() {
            emitter.emit(PluginEvents.NATIVE_CLICKED, EventPayload.empty());
        }

        @Override
        public void onImpression(@Nullable ImpressionData impressionData) {
            emitter.emit(PluginEvents.NATIVE_IMPRESSION, EventPayload.impression(impressionData));
        }
    };
}
