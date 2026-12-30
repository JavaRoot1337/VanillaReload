package ru.javaroot.vanillareload.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import ru.javaroot.vanillareload.platform.ItemBuilder;
import ru.javaroot.vanillareload.platform.TextFormatter;

public abstract class SafeMenu implements InventoryHolder {

    protected final Inventory inventory;

    @SuppressWarnings("this-escape")
    protected SafeMenu(int size, String title) {
        this.inventory = Bukkit.createInventory(this, size, TextFormatter.format(title));
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    protected void fillBorder(Material fillerMaterial) {
        ItemStack filler = ItemBuilder.filler(fillerMaterial);
        int size = inventory.getSize();
        int rows = size / 9;
        for (int i = 0; i < size; i++) {
            int row = i / 9;
            int col = i % 9;
            if (row == 0 || row == rows - 1 || col == 0 || col == 8) {
                inventory.setItem(i, filler);
            }
        }
    }

    protected void fillBackground(Material fillerMaterial) {
        ItemStack filler = ItemBuilder.filler(fillerMaterial);
        for (int i = 0; i < inventory.getSize(); i++) {
            if (inventory.getItem(i) == null) {
                inventory.setItem(i, filler);
            }
        }
    }

    public abstract void handleClick(InventoryClickEvent event, Player player);

    public void handleClose(Player player) {
    }
}
