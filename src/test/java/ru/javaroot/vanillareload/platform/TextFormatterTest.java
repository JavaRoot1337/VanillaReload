package ru.javaroot.vanillareload.platform;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextFormatterTest {

    @Test
    void normalizesHexAndStripsColors() {
        assertEquals("&#E6B450Привет", TextFormatter.normalizeHex("&E6B450Привет"));
        assertEquals("Привет", TextFormatter.stripColors("&#E6B450При&7вет"));
        assertEquals("&#6DD17A██&8░░", TextFormatter.progressBar(2, 4, 4, "█", "░", "&#6DD17A", "&8"));
    }
}
