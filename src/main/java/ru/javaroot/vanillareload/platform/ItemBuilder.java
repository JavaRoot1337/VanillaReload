package ru.javaroot.vanillareload.platform;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ItemBuilder {

    private ItemBuilder() {
    }

    public static ItemStack menuItem(Material material, String name, List<String> lore,
                                     Map<String, String> placeholders, boolean glow) {
        Material safe = (material == null || !material.isItem()) ? Material.PAPER : material;
        ItemStack stack = new ItemStack(safe, 1);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            if (name != null) {
                meta.displayName(TextFormatter.itemText(name, placeholders));
            }
            if (lore != null && !lore.isEmpty()) {
                meta.lore(TextFormatter.itemLore(lore, placeholders));
            }
            if (glow) {
                meta.setEnchantmentGlintOverride(true);
            }
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    public static ItemStack menuItem(Material material, String name, List<String> lore, boolean glow) {
        return menuItem(material, name, lore, Map.of(), glow);
    }

    public static ItemStack filler(Material material) {
        Material safe = (material == null || !material.isItem()) ? Material.GRAY_STAINED_GLASS_PANE : material;
        ItemStack stack = new ItemStack(safe, 1);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.empty());
            meta.setHideTooltip(true);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    public static ItemStack named(Material material, Component name, List<Component> lore, boolean glow) {
        Material safe = (material == null || !material.isItem()) ? Material.PAPER : material;
        ItemStack stack = new ItemStack(safe, 1);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            if (name != null) {
                meta.displayName(name.decoration(TextDecoration.ITALIC, false));
            }
            if (lore != null && !lore.isEmpty()) {
                List<Component> cleaned = new ArrayList<>(lore.size());
                for (Component line : lore) {
                    cleaned.add(line.decoration(TextDecoration.ITALIC, false));
                }
                meta.lore(cleaned);
            }
            if (glow) {
                meta.setEnchantmentGlintOverride(true);
            }
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
