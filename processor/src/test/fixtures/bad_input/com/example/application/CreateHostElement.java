package com.example.application;

import jsinterop.base.JsPropertyMap;
import react4j.ReactElement;

final class CreateHostElement {
    static ReactElement create() {
        return ReactElement.createHostElement("button", null, null, JsPropertyMap.of());
    }
}
