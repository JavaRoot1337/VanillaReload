package ru.javaroot.vanillareload.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class PlacedBlockServiceTest {

    @Test
    void packsCoordinatesUniquely() {
        long a = PlacedBlockService.pack(10, 64, -25);
        long b = PlacedBlockService.pack(10, 65, -25);
        long c = PlacedBlockService.pack(10, 64, -25);
        assertEquals(a, c);
        assertNotEquals(a, b);
    }
}
