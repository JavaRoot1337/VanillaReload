package ru.javaroot.vanillareload.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigMigratorTest {

    @Test
    void preservesCustomValuesWhenMerging() {
        YamlConfiguration defaults = new YamlConfiguration();
        defaults.set("modules.spyglass", true);
        defaults.set("modules.brush", true);
        defaults.set("spyglass.scan-range", 48);

        YamlConfiguration current = new YamlConfiguration();
        current.set("modules.spyglass", false);

        assertTrue(ConfigMigrator.mergeMissing(defaults, current));
        assertFalse(current.getBoolean("modules.spyglass"));
        assertTrue(current.getBoolean("modules.brush"));
        assertEquals(48, current.getInt("spyglass.scan-range"));
        assertFalse(ConfigMigrator.mergeMissing(defaults, current));
    }
}
