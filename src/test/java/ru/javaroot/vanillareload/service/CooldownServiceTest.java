package ru.javaroot.vanillareload.service;

import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CooldownServiceTest {

    @Test
    void enforcesAndExpiresCooldowns() {
        AtomicLong now = new AtomicLong(10_000L);
        CooldownService service = new CooldownService(now::get);
        UUID id = UUID.randomUUID();

        assertTrue(service.tryAcquire(id, "ping", 5000L));
        assertFalse(service.tryAcquire(id, "ping", 5000L));
        assertEquals(5, service.remainingSeconds(id, "ping"));

        now.addAndGet(5000L);
        assertTrue(service.tryAcquire(id, "ping", 5000L));
        now.addAndGet(6000L);
        service.prune();
        assertEquals(0, service.remainingSeconds(id, "ping"));
    }
}
