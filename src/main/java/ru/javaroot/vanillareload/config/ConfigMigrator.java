package ru.javaroot.vanillareload.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ConfigMigrator {

    private final Logger logger;

    public ConfigMigrator(Logger logger) {
        this.logger = logger;
    }

    public YamlConfiguration loadAndMigrate(JavaPlugin plug, String resourceName) {
        File file = new File(plug.getDataFolder(), resourceName);
        if (!file.exists()) {
            plug.saveResource(resourceName, false);
        }
        YamlConfiguration current = YamlConfiguration.loadConfiguration(file);
        try (InputStream stream = plug.getResource(resourceName)) {
            if (stream == null) {
                return current;
            }
            YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(stream, StandardCharsets.UTF_8)
            );
            if (mergeMissing(defaults, current)) {
                saveSafely(current, file, resourceName);
            }
        } catch (IOException ex) {
            logger.log(Level.WARNING, "Не удалось обновить файл " + resourceName, ex);
        }
        return current;
    }

    public static boolean mergeMissing(ConfigurationSection defaults, ConfigurationSection target) {
        boolean changed = false;
        for (String key : defaults.getKeys(false)) {
            Object defValue = defaults.get(key);
            if (defValue instanceof ConfigurationSection defSection) {
                ConfigurationSection targetSection = target.getConfigurationSection(key);
                if (targetSection == null) {
                    if (!target.contains(key)) {
                        target.createSection(key);
                        targetSection = target.getConfigurationSection(key);
                        changed = true;
                        mergeMissing(defSection, targetSection);
                    }
                } else if (mergeMissing(defSection, targetSection)) {
                    changed = true;
                }
            } else if (!target.contains(key)) {
                target.set(key, defValue);
                changed = true;
            }
        }
        return changed;
    }

    private void saveSafely(YamlConfiguration config, File file, String name) {
        try {
            config.save(file);
        } catch (IOException ex) {
            logger.log(Level.WARNING, "Не удалось сохранить обновлённый файл " + name, ex);
        }
    }
}
