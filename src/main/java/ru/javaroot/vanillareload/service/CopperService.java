package ru.javaroot.vanillareload.service;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

public final class CopperService {

    private final ConcurrentHashMap<RodKey, Long> chargedRods = new ConcurrentHashMap<>();
    private final LongSupplier clock;

    public CopperService(LongSupplier clock) {
        this.clock = clock;
    }

    public void charge(String world, int x, int y, int z, int durationSeconds) {
        chargedRods.put(new RodKey(world, x, y, z), clock.getAsLong() + durationSeconds * 1000L);
    }

    public boolean consumeCharge(String world, int x, int y, int z) {
        RodKey key = new RodKey(world, x, y, z);
        Long expiry = chargedRods.remove(key);
        return expiry != null && expiry > clock.getAsLong();
    }

    public boolean isCharged(String world, int x, int y, int z) {
        Long expiry = chargedRods.get(new RodKey(world, x, y, z));
        return expiry != null && expiry > clock.getAsLong();
    }

    public void prune() {
        long now = clock.getAsLong();
        Iterator<Map.Entry<RodKey, Long>> it = chargedRods.entrySet().iterator();
        while (it.hasNext()) {
            if (it.next().getValue() <= now) {
                it.remove();
            }
        }
    }

    public void clear() {
        chargedRods.clear();
    }

    private record RodKey(String world, int x, int y, int z) {
    }
}
