package ru.javaroot.vanillareload.service;

import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Material;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CampfireService {

    private final ConcurrentHashMap<FireKey, Color> smokeColors = new ConcurrentHashMap<>();

    public Color setSmokeColor(String world, int x, int y, int z, Material dye) {
        DyeColor dyeColor = dyeFromMaterial(dye);
        if (dyeColor == null) {
            return null;
        }
        Color color = dyeColor.getColor();
        smokeColors.put(new FireKey(world, x, y, z), color);
        return color;
    }

    public void remove(String world, int x, int y, int z) {
        smokeColors.remove(new FireKey(world, x, y, z));
    }

    public Map<FireKey, Color> snapshot() {
        return Map.copyOf(smokeColors);
    }

    public void retainLoaded(java.util.function.Predicate<FireKey> predicate) {
        Iterator<Map.Entry<FireKey, Color>> it = smokeColors.entrySet().iterator();
        while (it.hasNext()) {
            if (!predicate.test(it.next().getKey())) {
                it.remove();
            }
        }
    }

    public void clear() {
        smokeColors.clear();
    }

    private static DyeColor dyeFromMaterial(Material mat) {
        if (mat == null || !mat.name().endsWith("_DYE")) {
            return null;
        }
        String name = mat.name().substring(0, mat.name().length() - 4);
        try {
            return DyeColor.valueOf(name);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public record FireKey(String world, int x, int y, int z) {
    }
}
