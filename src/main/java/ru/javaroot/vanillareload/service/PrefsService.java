package ru.javaroot.vanillareload.service;

import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.model.PlayerPrefs;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PrefsService {

    private final ConcurrentHashMap<UUID, PlayerPrefs> cache = new ConcurrentHashMap<>();

    public PlayerPrefs get(UUID playerId) {
        return cache.computeIfAbsent(playerId, id -> new PlayerPrefs());
    }

    public void load(UUID playerId, PlayerPrefs.Snapshot snapshot) {
        cache.put(playerId, new PlayerPrefs(
                snapshot.actionbar(),
                snapshot.sounds(),
                snapshot.pings(),
                snapshot.disabledModules()
        ));
    }

    public boolean isModuleEnabledFor(UUID playerId, ModuleId module) {
        PlayerPrefs prefs = cache.get(playerId);
        return prefs == null || prefs.isModuleEnabled(module);
    }

    public List<UUID> loadedIds() {
        return new ArrayList<>(cache.keySet());
    }

    public void evict(UUID playerId) {
        cache.remove(playerId);
    }

    public void clear() {
        cache.clear();
    }
}
