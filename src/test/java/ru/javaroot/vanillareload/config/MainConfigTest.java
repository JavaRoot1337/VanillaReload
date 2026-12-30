package ru.javaroot.vanillareload.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import ru.javaroot.vanillareload.model.HornMelody;
import ru.javaroot.vanillareload.model.ModuleId;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainConfigTest {

    @Test
    void loadsDefaultConfigResourceCleanly() {
        InputStream stream = MainConfigTest.class.getClassLoader().getResourceAsStream("config.yml");
        assertNotNull(stream);
        YamlConfiguration raw = YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
        MainConfig config = new MainConfig(raw);

        for (ModuleId id : ModuleId.values()) {
            assertTrue(config.isModuleEnabled(id));
        }
        assertEquals(48, config.spyglass().scanRange());
        assertEquals(25, config.horns().cooldownFor(HornMelody.PONDER));
        assertTrue(config.companions().villagerLeash());
        assertEquals(3, config.brush().strokesRequired());
    }
}
