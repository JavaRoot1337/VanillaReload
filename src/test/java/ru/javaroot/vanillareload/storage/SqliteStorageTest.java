package ru.javaroot.vanillareload.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.model.PlayerPrefs;

import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void persistsPrefsAndPlacedBlocksAcrossRestart() {
        Path db = tempDir.resolve("vanillareload.db");
        UUID player = UUID.randomUUID();
        Logger logger = Logger.getLogger("VanillaReloadTest");

        try (SqliteStorage first = new SqliteStorage(db.toFile(), logger)) {
            first.init();
            first.savePrefs(player, new PlayerPrefs.Snapshot(false, true, false, Set.of(ModuleId.BRUSH, ModuleId.OCEAN)));
            first.addPlacedBlock("world", 3, -2, 123456L);
        }

        try (SqliteStorage second = new SqliteStorage(db.toFile(), logger)) {
            second.init();
            PlayerPrefs.Snapshot loaded = second.loadPrefs(player);
            assertFalse(loaded.actionbar());
            assertTrue(loaded.sounds());
            assertFalse(loaded.pings());
            assertEquals(Set.of(ModuleId.BRUSH, ModuleId.OCEAN), loaded.disabledModules());
            assertTrue(second.loadPlacedBlocks("world", 3, -2).contains(123456L));

            second.removePlacedBlock("world", 3, -2, 123456L);
            assertTrue(second.loadPlacedBlocks("world", 3, -2).isEmpty());
        }
    }
}
