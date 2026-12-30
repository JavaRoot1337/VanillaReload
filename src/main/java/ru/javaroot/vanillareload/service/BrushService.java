package ru.javaroot.vanillareload.service;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public final class BrushService {

    private static final Map<Material, Material> CLEAN_MAP = new EnumMap<>(Material.class);

    static {
        CLEAN_MAP.put(Material.CRACKED_STONE_BRICKS, Material.STONE_BRICKS);
        CLEAN_MAP.put(Material.CRACKED_DEEPSLATE_BRICKS, Material.DEEPSLATE_BRICKS);
        CLEAN_MAP.put(Material.CRACKED_DEEPSLATE_TILES, Material.DEEPSLATE_TILES);
        CLEAN_MAP.put(Material.CRACKED_NETHER_BRICKS, Material.NETHER_BRICKS);
        CLEAN_MAP.put(Material.CRACKED_POLISHED_BLACKSTONE_BRICKS, Material.POLISHED_BLACKSTONE_BRICKS);
        CLEAN_MAP.put(Material.MOSSY_COBBLESTONE, Material.COBBLESTONE);
        CLEAN_MAP.put(Material.MOSSY_STONE_BRICKS, Material.STONE_BRICKS);
        CLEAN_MAP.put(Material.MUD_BRICKS, Material.PACKED_MUD);
    }

    public Material cleanResult(Material source) {
        return CLEAN_MAP.get(source);
    }

    public boolean isBrushableBlock(Material material) {
        return CLEAN_MAP.containsKey(material);
    }

    public ItemStack rollRelic(Material source, double bonusChance) {
        double roll = ThreadLocalRandom.current().nextDouble();
        if (source == Material.CRACKED_NETHER_BRICKS || source == Material.CRACKED_POLISHED_BLACKSTONE_BRICKS) {
            if (roll < 0.04 + bonusChance * 0.05) {
                return new ItemStack(Material.ANCIENT_DEBRIS, 1);
            }
            if (roll < 0.25) {
                return new ItemStack(Material.GOLD_INGOT, 1 + ThreadLocalRandom.current().nextInt(2));
            }
            if (roll < 0.55) {
                return new ItemStack(Material.QUARTZ, 2 + ThreadLocalRandom.current().nextInt(3));
            }
            return new ItemStack(Material.GOLD_NUGGET, 3 + ThreadLocalRandom.current().nextInt(5));
        }
        if (source == Material.CRACKED_DEEPSLATE_BRICKS || source == Material.CRACKED_DEEPSLATE_TILES) {
            if (roll < 0.06 + bonusChance * 0.05) {
                return new ItemStack(Material.ECHO_SHARD, 1);
            }
            if (roll < 0.22) {
                return new ItemStack(Material.DIAMOND, 1);
            }
            if (roll < 0.50) {
                return new ItemStack(Material.AMETHYST_SHARD, 1 + ThreadLocalRandom.current().nextInt(2));
            }
            return new ItemStack(Material.IRON_NUGGET, 4 + ThreadLocalRandom.current().nextInt(5));
        }
        if (roll < 0.04 + bonusChance * 0.05) {
            return new ItemStack(Material.EMERALD, 1 + ThreadLocalRandom.current().nextInt(2));
        }
        if (roll < 0.20) {
            return new ItemStack(Material.AMETHYST_SHARD, 1);
        }
        if (roll < 0.45) {
            return new ItemStack(Material.BRICK, 2);
        }
        if (roll < 0.72) {
            return new ItemStack(Material.COPPER_INGOT, 1 + ThreadLocalRandom.current().nextInt(2));
        }
        return new ItemStack(Material.CLAY_BALL, 2 + ThreadLocalRandom.current().nextInt(2));
    }
}
