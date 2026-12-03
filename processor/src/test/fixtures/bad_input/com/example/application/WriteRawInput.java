package com.example.application;

import react4j.ReactElement;

final class WriteRawInput {
    static void write(ReactElement element) {
        element.input("onClick", "value");
    }
}
