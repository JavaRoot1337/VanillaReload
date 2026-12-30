package ru.javaroot.vanillareload.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ModuleIdTest {

    @Test
    void containsAllTwelveModules() {
        assertEquals(12, ModuleId.values().length);
        assertEquals(ModuleId.SPYGLASS, ModuleId.byKey("spyglass"));
        assertEquals(ModuleId.COPPER_TECH, ModuleId.byKey("COPPER_TECH"));
        assertNull(ModuleId.byKey("missing"));
    }
}
