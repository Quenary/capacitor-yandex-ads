package com.quenary.plugins.yandexads;

import androidx.annotation.Nullable;
import com.getcapacitor.JSObject;
import com.yandex.mobile.ads.common.AdRequestError;
import com.yandex.mobile.ads.common.ImpressionData;

final class EventPayload {

    private EventPayload() {}

    static JSObject empty() {
        return new JSObject();
    }

    static JSObject error(String message, @Nullable String code) {
        JSObject data = new JSObject();
        data.put("message", message != null ? message : "");
        if (code != null && !code.isEmpty()) {
            data.put("code", code);
        }
        return data;
    }

    static JSObject fromAdRequestError(AdRequestError error) {
        return error(error.getDescription(), String.valueOf(error.getCode()));
    }

    static JSObject impression(@Nullable ImpressionData impressionData) {
        JSObject data = new JSObject();
        if (impressionData != null && impressionData.getRawData() != null) {
            data.put("raw", impressionData.getRawData());
        }
        return data;
    }
}
