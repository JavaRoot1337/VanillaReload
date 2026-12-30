package ru.javaroot.vanillareload.service;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

public final class CooldownService {

    private final ConcurrentHashMap<Key, Long> expiries = new ConcurrentHashMap<>();
    private final LongSupplier clock;

    public CooldownService(LongSupplier clock) {
        this.clock = clock;
    }

    public boolean tryAcquire(UUID playerId, String action, long cooldownMs) {
        if (cooldownMs <= 0L) {
            return true;
        }
        long now = clock.getAsLong();
        Key key = new Key(playerId, action);
        boolean[] acquired = {false};
        expiries.compute(key, (k, existing) -> {
            if (existing == null || existing <= now) {
                acquired[0] = true;
                return now + cooldownMs;
            }
            return existing;
        });
        return acquired[0];
    }

    public int remainingSeconds(UUID playerId, String action) {
        Long until = expiries.get(new Key(playerId, action));
        if (until == null) {
            return 0;
        }
        long diff = until - clock.getAsLong();
        if (diff <= 0L) {
            return 0;
        }
        return (int) Math.ceil(diff / 1000.0);
    }

    public void prune() {
        long now = clock.getAsLong();
        Iterator<Map.Entry<Key, Long>> it = expiries.entrySet().iterator();
        while (it.hasNext()) {
            if (it.next().getValue() <= now) {
                it.remove();
            }
        }
    }

    public void clearPlayer(UUID playerId) {
        expiries.keySet().removeIf(k -> k.playerId.equals(playerId));
    }

    public void clear() {
        expiries.clear();
    }

    private record Key(UUID playerId, String action) {
    }
}
