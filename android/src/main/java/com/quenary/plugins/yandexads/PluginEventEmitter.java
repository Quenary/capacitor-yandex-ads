package com.quenary.plugins.yandexads;

import com.getcapacitor.JSObject;

interface PluginEventEmitter {
    void emit(String eventName, JSObject data);
}
