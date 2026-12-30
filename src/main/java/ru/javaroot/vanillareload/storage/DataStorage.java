package ru.javaroot.vanillareload.storage;

import ru.javaroot.vanillareload.model.PlayerPrefs;

import java.util.Set;
import java.util.UUID;

public interface DataStorage extends AutoCloseable {

    void init();

    PlayerPrefs.Snapshot loadPrefs(UUID playerId);

    void savePrefs(UUID playerId, PlayerPrefs.Snapshot prefs);

    Set<Long> loadPlacedBlocks(String worldName, int chunkX, int chunkZ);

    void addPlacedBlock(String worldName, int chunkX, int chunkZ, long packedPos);

    void removePlacedBlock(String worldName, int chunkX, int chunkZ, long packedPos);

    @Override
    void close();
}
