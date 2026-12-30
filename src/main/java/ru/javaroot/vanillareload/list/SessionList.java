package ru.javaroot.vanillareload.list;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.javaroot.vanillareload.model.PlayerPrefs;
import ru.javaroot.vanillareload.platform.TaskRunner;
import ru.javaroot.vanillareload.service.CooldownService;
import ru.javaroot.vanillareload.service.PrefsService;
import ru.javaroot.vanillareload.storage.DataStorage;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public final class SessionList implements Listener {

    private final TaskRunner tasks;
    private final DataStorage storage;
    private final PrefsService prefs;
    private final CooldownService cooldowns;
    private final DecorList decor;
    private final ConcurrentHashMap<UUID, CompletableFuture<Void>> pendingSaves = new ConcurrentHashMap<>();

    public SessionList(
            TaskRunner tasks,
            DataStorage storage,
            PrefsService prefs,
            CooldownService cooldowns,
            DecorList decor
    ) {
        this.tasks = tasks;
        this.storage = storage;
        this.prefs = prefs;
        this.cooldowns = cooldowns;
        this.decor = decor;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        CompletableFuture<Void> pending = pendingSaves.get(playerId);
        tasks.runAsync(() -> {
            if (pending != null) {
                pending.join();
            }
            PlayerPrefs.Snapshot loaded = storage.loadPrefs(playerId);
            prefs.load(playerId, loaded);
        });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        cooldowns.clearPlayer(playerId);
        decor.clearPlayer(playerId);
        PlayerPrefs current = prefs.get(playerId);
        if (!current.isDirty()) {
            prefs.evict(playerId);
            return;
        }
        PlayerPrefs.Snapshot snapshot = current.snapshot();
        CompletableFuture<Void> future = new CompletableFuture<>();
        pendingSaves.put(playerId, future);
        tasks.runAsync(() -> {
            try {
                storage.savePrefs(playerId, snapshot);
                prefs.evict(playerId);
            } finally {
                pendingSaves.remove(playerId, future);
                future.complete(null);
            }
        });
    }
}
