package ru.javaroot.vanillareload.platform;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DirectionMathTest {

    @Test
    void computesCardinalAndArrows() {
        assertEquals("юг", DirectionMath.compassCardinal(0, 0, 0, 50));
        assertEquals("север", DirectionMath.compassCardinal(0, 0, 0, -50));
        assertEquals("восток", DirectionMath.compassCardinal(0, 0, 50, 0));
        assertEquals("запад", DirectionMath.compassCardinal(0, 0, -50, 0));
        assertEquals("●", DirectionMath.arrow(0f, 10, 10, 10, 10));
        assertEquals("↑", DirectionMath.arrow(0f, 0, 0, 0, 20));
        assertEquals(5, DirectionMath.horizontalDistance(0, 0, 3, 4));
    }
}
