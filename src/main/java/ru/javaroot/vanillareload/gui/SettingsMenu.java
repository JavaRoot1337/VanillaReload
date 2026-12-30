package ru.javaroot.vanillareload.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import ru.javaroot.vanillareload.model.PlayerPrefs;
import ru.javaroot.vanillareload.platform.ItemBuilder;
import ru.javaroot.vanillareload.service.CodexCatalog;
import ru.javaroot.vanillareload.service.FeedbackService;
import ru.javaroot.vanillareload.service.PrefsService;

import java.util.List;

public final class SettingsMenu extends SafeMenu {

    private final Player viewer;
    private final FeedbackService feedback;
    private final PrefsService prefsService;
    private final CodexCatalog catalog;

    public SettingsMenu(Player viewer, FeedbackService feedback, PrefsService prefsService, CodexCatalog catalog) {
        super(27, feedback.messages().settingsTitle);
        this.viewer = viewer;
        this.feedback = feedback;
        this.prefsService = prefsService;
        this.catalog = catalog;
        render();
    }

    private void render() {
        fillBorder(Material.GRAY_STAINED_GLASS_PANE);
        PlayerPrefs prefs = prefsService.get(viewer.getUniqueId());
        inventory.setItem(11, ItemBuilder.menuItem(
                prefs.actionbar() ? Material.LIME_DYE : Material.GRAY_DYE,
                "&#E6B450ActionBar",
                List.of("&7Состояние: " + (prefs.actionbar() ? "&#6DD17AВключён" : "&7Выключен"), "", "&7Нажми для переключения"),
                prefs.actionbar()
        ));
        inventory.setItem(13, ItemBuilder.menuItem(
                prefs.sounds() ? Material.NOTE_BLOCK : Material.GRAY_DYE,
                "&#7CC7E8Звуки",
                List.of("&7Состояние: " + (prefs.sounds() ? "&#6DD17AВключены" : "&7Выключены"), "", "&7Нажми для переключения"),
                prefs.sounds()
        ));
        inventory.setItem(15, ItemBuilder.menuItem(
                prefs.pings() ? Material.END_ROD : Material.GRAY_DYE,
                "&#6DD17A3D-пинги союзников",
                List.of("&7Состояние: " + (prefs.pings() ? "&#6DD17AВключены" : "&7Выключены"), "", "&7Нажми для переключения"),
                prefs.pings()
        ));
        inventory.setItem(18, ItemBuilder.menuItem(
                Material.ARROW,
                "&#E6B450← Назад",
                List.of("&7Вернуться в кодекс"),
                false
        ));
        fillBackground(Material.BLACK_STAINED_GLASS_PANE);
    }

    @Override
    public void handleClick(InventoryClickEvent event, Player player) {
        int slot = event.getRawSlot();
        PlayerPrefs prefs = prefsService.get(player.getUniqueId());
        if (slot == 11) {
            boolean next = prefs.toggleActionbar();
            feedback.sound(player, next ? feedback.config().sounds().toggleOn() : feedback.config().sounds().toggleOff());
            render();
        } else if (slot == 13) {
            boolean next = prefs.toggleSounds();
            feedback.sound(player, next ? feedback.config().sounds().toggleOn() : feedback.config().sounds().toggleOff());
            render();
        } else if (slot == 15) {
            boolean next = prefs.togglePings();
            feedback.sound(player, next ? feedback.config().sounds().toggleOn() : feedback.config().sounds().toggleOff());
            render();
        } else if (slot == 18) {
            player.openInventory(new CodexMenu(player, feedback, prefsService, catalog).getInventory());
            feedback.sound(player, feedback.config().sounds().guiClick());
        }
    }
}
