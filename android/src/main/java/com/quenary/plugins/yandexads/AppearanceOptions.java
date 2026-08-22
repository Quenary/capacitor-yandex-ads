package com.quenary.plugins.yandexads;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;

final class AppearanceOptions {

    @Nullable
    final Integer backgroundColor;

    @Nullable
    final Integer titleColor;

    @Nullable
    final Integer bodyColor;

    @Nullable
    final Integer ctaBackgroundColor;

    @Nullable
    final Integer ctaTextColor;

    @Nullable
    final Float cornerRadiusDp;

    private AppearanceOptions(
        @Nullable Integer backgroundColor,
        @Nullable Integer titleColor,
        @Nullable Integer bodyColor,
        @Nullable Integer ctaBackgroundColor,
        @Nullable Integer ctaTextColor,
        @Nullable Float cornerRadiusDp
    ) {
        this.backgroundColor = backgroundColor;
        this.titleColor = titleColor;
        this.bodyColor = bodyColor;
        this.ctaBackgroundColor = ctaBackgroundColor;
        this.ctaTextColor = ctaTextColor;
        this.cornerRadiusDp = cornerRadiusDp;
    }

    static AppearanceOptions from(PluginCall call) {
        return new AppearanceOptions(
            parseColor(call.getString("backgroundColor")),
            parseColor(call.getString("titleColor")),
            parseColor(call.getString("bodyColor")),
            parseColor(call.getString("ctaBackgroundColor")),
            parseColor(call.getString("ctaTextColor")),
            call.getDouble("cornerRadius") != null ? call.getDouble("cornerRadius").floatValue() : null
        );
    }

    void apply(View container, @Nullable TextView title, @Nullable TextView body, @Nullable View cta, @Nullable TextView ctaText) {
        if (backgroundColor != null || cornerRadiusDp != null) {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setColor(backgroundColor != null ? backgroundColor : Color.WHITE);
            if (cornerRadiusDp != null) {
                float radiusPx = cornerRadiusDp * container.getResources().getDisplayMetrics().density;
                drawable.setCornerRadius(radiusPx);
            }
            container.setBackground(drawable);
        }
        if (title != null && titleColor != null) {
            title.setTextColor(titleColor);
        }
        if (body != null && bodyColor != null) {
            body.setTextColor(bodyColor);
        }
        if (cta != null && ctaBackgroundColor != null) {
            cta.setBackgroundColor(ctaBackgroundColor);
        }
        if (ctaText != null && ctaTextColor != null) {
            ctaText.setTextColor(ctaTextColor);
        }
    }

    @Nullable
    static Integer parseColor(@Nullable String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Color.parseColor(value);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
