package ru.javaroot.vanillareload.service;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CopperServiceTest {

    @Test
    void chargesConsumesAndExpires() {
        AtomicLong now = new AtomicLong(1000L);
        CopperService copper = new CopperService(now::get);
        copper.charge("world", 1, 70, 2, 10);
        assertTrue(copper.isCharged("world", 1, 70, 2));
        assertTrue(copper.consumeCharge("world", 1, 70, 2));
        assertFalse(copper.consumeCharge("world", 1, 70, 2));

        copper.charge("world", 1, 70, 2, 5);
        now.addAndGet(6000L);
        assertFalse(copper.isCharged("world", 1, 70, 2));
    }
}
