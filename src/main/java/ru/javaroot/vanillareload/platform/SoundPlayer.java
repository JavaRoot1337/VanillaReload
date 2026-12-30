package ru.javaroot.vanillareload.platform;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Locale;

public final class SoundPlayer {

    private SoundPlayer() {
    }

    public static ParsedSound parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String[] parts = raw.trim().split(";");
        String keyRaw = parts[0].trim().toLowerCase(Locale.ROOT);
        if (keyRaw.startsWith("minecraft:")) {
            keyRaw = keyRaw.substring("minecraft:".length());
        }
        NamespacedKey primary = NamespacedKey.minecraft(keyRaw.replace('_', '.'));
        NamespacedKey fallback = NamespacedKey.minecraft(keyRaw);
        float volume = parts.length >= 2 ? parseFloat(parts[1], 1.0f) : 1.0f;
        float pitch = parts.length >= 3 ? parseFloat(parts[2], 1.0f) : 1.0f;
        return new ParsedSound(primary, fallback, Math.max(0.0f, volume), Math.min(2.0f, Math.max(0.1f, pitch)));
    }

    public static void play(Player player, ParsedSound parsed) {
        if (player == null || !player.isOnline() || parsed == null || Bukkit.getServer() == null) {
            return;
        }
        Sound sound = Registry.SOUNDS.get(parsed.primaryKey());
        if (sound == null) {
            sound = Registry.SOUNDS.get(parsed.fallbackKey());
        }
        if (sound == null) {
            return;
        }
        player.playSound(player.getLocation(), sound, parsed.volume(), parsed.pitch());
    }

    public static void play(Player player, String spec) {
        play(player, parse(spec));
    }

    private static float parseFloat(String raw, float fallback) {
        try {
            float value = Float.parseFloat(raw.trim());
            return Float.isFinite(value) ? value : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public record ParsedSound(NamespacedKey primaryKey, NamespacedKey fallbackKey, float volume, float pitch) {
    }
}
