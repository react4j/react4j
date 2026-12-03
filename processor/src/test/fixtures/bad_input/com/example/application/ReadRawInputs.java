package com.example.application;

import react4j.ReactElement;

final class ReadRawInputs {
    static void write(ReactElement element) {
        element.inputs().set("onClick", "value");
    }
}
