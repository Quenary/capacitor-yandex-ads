package com.quenary.plugins.yandexads;

import android.app.Activity;
import android.graphics.Color;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.getcapacitor.PluginCall;
import com.yandex.mobile.ads.common.AdRequest;
import com.yandex.mobile.ads.common.AdRequestError;
import com.yandex.mobile.ads.common.ImpressionData;
import com.yandex.mobile.ads.feed.FeedAd;
import com.yandex.mobile.ads.feed.FeedAdAdapter;
import com.yandex.mobile.ads.feed.FeedAdAppearance;
import com.yandex.mobile.ads.feed.FeedAdEventListener;
import com.yandex.mobile.ads.feed.FeedAdLoadListener;

final class FeedController {

    private static final double DEFAULT_CORNER_RADIUS = 16.0;
    private static final int FEED_MARGIN_DP = 24;

    private final PluginEventEmitter emitter;
    private final View webView;

    @Nullable
    private FeedAd feedAd;

    @Nullable
    private FeedAdAdapter feedAdAdapter;

    @Nullable
    private LinearLayout container;

    @Nullable
    private PluginCall pendingLoad;

    private boolean loaded;
    private boolean shown;
    private boolean overlap = true;
    private int appliedMarginPx;

    FeedController(PluginEventEmitter emitter, View webView) {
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
            pendingLoad.reject("Feed load already in progress");
            pendingLoad = null;
        }

        pendingLoad = call;
        loaded = false;
        overlap = Boolean.TRUE.equals(call.getBoolean("overlap", true));
        Double cornerRadius = call.getDouble("cardCornerRadius");
        double radius = cornerRadius != null ? cornerRadius : DEFAULT_CORNER_RADIUS;

        detach();
        clearFeed();

        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        int widthPixels = webView.getWidth() > 0 ? webView.getWidth() : metrics.widthPixels;
        int screenWidthDp = Math.round(widthPixels / metrics.density);
        int cardWidthDp = Math.max(screenWidthDp - 2 * FEED_MARGIN_DP, 1);

        FeedAdAppearance appearance = new FeedAdAppearance.Builder(cardWidthDp).setCardCornerRadius(radius).build();
        AdRequest adRequest = new AdRequest.Builder(adUnitId).build();
        feedAd = new FeedAd.Builder(activity, adRequest, appearance).build();
        feedAd.setLoadListener(loadListener);
        feedAd.preloadAd();
    }

    void show(Activity activity, PluginCall call) {
        if (!loaded || feedAd == null) {
            call.reject("Feed is not loaded");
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

        feedAdAdapter = new FeedAdAdapter(feedAd);
        feedAdAdapter.setEventListener(eventListener);

        RecyclerView recyclerView = new RecyclerView(activity);
        recyclerView.setLayoutManager(new LinearLayoutManager(activity));
        recyclerView.setAdapter(feedAdAdapter);
        recyclerView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Button closeButton = new Button(activity);
        closeButton.setText("Close");
        closeButton.setOnClickListener((view) -> detach());

        container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(Color.WHITE);
        container.addView(closeButton);
        container.addView(recyclerView);

        FrameLayout.LayoutParams params;
        if (overlap) {
            params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        } else {
            int heightPx = Math.round(parent.getHeight() * 0.55f);
            params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heightPx);
            params.gravity = Gravity.BOTTOM;
        }

        if (!(parent instanceof FrameLayout)) {
            FrameLayout overlay = new FrameLayout(activity);
            overlay.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            int index = parent.indexOfChild(webView);
            parent.addView(overlay, index + 1);
            overlay.addView(container, params);
        } else {
            parent.addView(container, params);
        }

        if (!overlap) {
            appliedMarginPx = params.height;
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
        clearFeed();
    }

    private void detach() {
        if (container != null && container.getParent() instanceof ViewGroup) {
            ((ViewGroup) container.getParent()).removeView(container);
        }
        container = null;
        if (feedAdAdapter != null) {
            feedAdAdapter.setEventListener(null);
            feedAdAdapter = null;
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
            marginParams.bottomMargin = marginPx;
            marginParams.topMargin = 0;
            webView.setLayoutParams(marginParams);
        } else {
            webView.setPadding(webView.getPaddingLeft(), webView.getPaddingTop(), webView.getPaddingRight(), marginPx);
        }
    }

    private void clearFeed() {
        if (feedAd != null) {
            feedAd.setLoadListener(null);
            feedAd = null;
        }
        loaded = false;
        shown = false;
    }

    private final FeedAdLoadListener loadListener = new FeedAdLoadListener() {
        @Override
        public void onAdLoaded() {
            loaded = true;
            emitter.emit(PluginEvents.FEED_LOADED, EventPayload.empty());
            if (pendingLoad != null) {
                pendingLoad.resolve();
                pendingLoad = null;
            }
            if (feedAdAdapter != null) {
                feedAdAdapter.notifyDataSetChanged();
            }
        }

        @Override
        public void onAdFailedToLoad(@NonNull AdRequestError error) {
            if (!loaded) {
                emitter.emit(PluginEvents.FEED_FAILED_TO_LOAD, EventPayload.fromAdRequestError(error));
                if (pendingLoad != null) {
                    pendingLoad.reject(error.getDescription());
                    pendingLoad = null;
                }
            }
        }
    };

    private final FeedAdEventListener eventListener = new FeedAdEventListener() {
        @Override
        public void onAdClicked() {
            emitter.emit(PluginEvents.FEED_CLICKED, EventPayload.empty());
        }

        @Override
        public void onImpression(@Nullable ImpressionData impressionData) {
            emitter.emit(PluginEvents.FEED_IMPRESSION, EventPayload.impression(impressionData));
        }
    };
}
