package ru.javaroot.vanillareload.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class HornMelodyTest {

    @Test
    void resolvesAllEightMelodies() {
        assertEquals(8, HornMelody.values().length);
        assertEquals(HornMelody.PONDER, HornMelody.fromInstrumentKey("minecraft:ponder_goat_horn"));
        assertEquals(HornMelody.DREAM, HornMelody.fromInstrumentKey("dream_goat_horn"));
        assertNotNull(HornMelody.fromInstrumentKey("yearn_goat_horn"));
        assertNull(HornMelody.fromInstrumentKey("unknown"));
    }
}
