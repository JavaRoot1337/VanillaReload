package ru.javaroot.vanillareload.model;

import org.bukkit.Material;

import java.util.Locale;

public enum ModuleId {
    SPYGLASS("spyglass", "&#7CC7E8Тактическая оптика", Material.SPYGLASS, 10),
    GOAT_HORN("goat_horn", "&#E6B450Симфония рогов", Material.GOAT_HORN, 12),
    BRUSH("brush", "&#E6B450Живая археология", Material.BRUSH, 14),
    SNIFFER("sniffer", "&#6DD17AНюхач-искатель", Material.SNIFFER_EGG, 16),
    COPPER_TECH("copper_tech", "&#7CC7E8Медь и молнии", Material.LIGHTNING_ROD, 19),
    CAMPFIRE("campfire", "&#E6B450Тёплый привал", Material.CAMPFIRE, 21),
    BELLS_AMETHYST("bells_amethyst", "&#7CC7E8Колокол и аметист", Material.BELL, 23),
    DECOR("decor", "&#6DD17AМагия декора", Material.GLOW_ITEM_FRAME, 25),
    COMPANIONS("companions", "&#6DD17AЗабота о питомцах", Material.LEAD, 28),
    FORGOTTEN_MOBS("forgotten_mobs", "&#7CC7E8Забытые мобы", Material.RABBIT_FOOT, 30),
    OCEAN("ocean", "&#7CC7E8Тайны океана", Material.NAUTILUS_SHELL, 32),
    CODEX("codex", "&#E6B450Кодекс и настройки", Material.BOOK, 34);

    private final String key;
    private final String title;
    private final Material icon;
    private final int slot;

    ModuleId(String key, String title, Material icon, int slot) {
        this.key = key;
        this.title = title;
        this.icon = icon;
        this.slot = slot;
    }

    public String key() {
        return key;
    }

    public String title() {
        return title;
    }

    public Material icon() {
        return icon;
    }

    public int slot() {
        return slot;
    }

    public static ModuleId byKey(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        for (ModuleId id : values()) {
            if (id.key.equals(lower) || id.name().equalsIgnoreCase(lower)) {
                return id;
            }
        }
        return null;
    }
}
