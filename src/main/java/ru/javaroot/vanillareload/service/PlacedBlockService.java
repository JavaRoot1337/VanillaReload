package ru.javaroot.vanillareload.service;

import ru.javaroot.vanillareload.platform.TaskRunner;
import ru.javaroot.vanillareload.storage.DataStorage;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class PlacedBlockService {

    private final ConcurrentHashMap<ChunkKey, Set<Long>> chunks = new ConcurrentHashMap<>();
    private final DataStorage storage;
    private final TaskRunner tasks;

    public PlacedBlockService(DataStorage storage, TaskRunner tasks) {
        this.storage = storage;
        this.tasks = tasks;
    }

    public boolean isPlaced(String world, int x, int y, int z) {
        ChunkKey key = new ChunkKey(world, x >> 4, z >> 4);
        Set<Long> set = chunks.get(key);
        if (set == null) {
            return false;
        }
        return set.contains(pack(x, y, z));
    }

    public void preloadChunk(String world, int chunkX, int chunkZ) {
        ChunkKey key = new ChunkKey(world, chunkX, chunkZ);
        if (chunks.containsKey(key)) {
            return;
        }
        Set<Long> loaded = storage.loadPlacedBlocks(world, chunkX, chunkZ);
        if (!loaded.isEmpty()) {
            Set<Long> concurrent = ConcurrentHashMap.newKeySet();
            concurrent.addAll(loaded);
            chunks.put(key, concurrent);
        }
    }

    public void markPlaced(String world, int x, int y, int z) {
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        long packed = pack(x, y, z);
        ChunkKey key = new ChunkKey(world, chunkX, chunkZ);
        chunks.computeIfAbsent(key, k -> ConcurrentHashMap.newKeySet()).add(packed);
        tasks.runAsync(() -> storage.addPlacedBlock(world, chunkX, chunkZ, packed));
    }

    public void unmark(String world, int x, int y, int z) {
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        long packed = pack(x, y, z);
        ChunkKey key = new ChunkKey(world, chunkX, chunkZ);
        Set<Long> set = chunks.get(key);
        if (set != null && set.remove(packed)) {
            tasks.runAsync(() -> storage.removePlacedBlock(world, chunkX, chunkZ, packed));
        }
    }

    public void clear() {
        chunks.clear();
    }

    public static long pack(int x, int y, int z) {
        long lx = (x & 0x3FFFFFFL) << 38;
        long lz = (z & 0x3FFFFFFL) << 12;
        long ly = y & 0xFFFL;
        return lx | lz | ly;
    }

    private record ChunkKey(String world, int x, int z) {
    }
}
