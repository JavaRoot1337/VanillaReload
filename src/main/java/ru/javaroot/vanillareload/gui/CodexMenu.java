package ru.javaroot.vanillareload.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.model.PlayerPrefs;
import ru.javaroot.vanillareload.platform.ItemBuilder;
import ru.javaroot.vanillareload.service.CodexCatalog;
import ru.javaroot.vanillareload.service.FeedbackService;
import ru.javaroot.vanillareload.service.PrefsService;

import java.util.ArrayList;
import java.util.List;

public final class CodexMenu extends SafeMenu {

    private final Player viewer;
    private final FeedbackService feedback;
    private final PrefsService prefsService;
    private final CodexCatalog catalog;

    public CodexMenu(Player viewer, FeedbackService feedback, PrefsService prefsService, CodexCatalog catalog) {
        super(54, feedback.messages().codexTitle);
        this.viewer = viewer;
        this.feedback = feedback;
        this.prefsService = prefsService;
        this.catalog = catalog;
        render();
    }

    private void render() {
        fillBorder(Material.GRAY_STAINED_GLASS_PANE);
        PlayerPrefs prefs = prefsService.get(viewer.getUniqueId());
        for (ModuleId module : ModuleId.values()) {
            boolean globalOn = feedback.config().isModuleEnabled(module);
            boolean personalOn = prefs.isModuleEnabled(module);
            String state = !globalOn
                    ? "&#E06C75Выключен сервером"
                    : (personalOn ? "&#6DD17AАктивен" : "&7Скрыт у тебя");
            List<String> lore = new ArrayList<>();
            lore.add("&7Статус: " + state);
            lore.add("&7Механик: &f" + catalog.cardsFor(module).size());
            lore.add("");
            lore.add("&#E6B450ЛКМ &8- &7подробнее о модуле");
            if (globalOn) {
                lore.add("&#7CC7E8ПКМ &8- &7вкл/выкл лично для себя");
            }
            inventory.setItem(module.slot(), ItemBuilder.menuItem(
                    module.icon(),
                    module.title(),
                    lore,
                    globalOn && personalOn
            ));
        }
        inventory.setItem(48, ItemBuilder.menuItem(
                Material.COMPARATOR,
                "&#7CC7E8Личные настройки",
                List.of("&7Actionbar, звуки и 3D-пинги", "", "&#E6B450Нажми, чтобы открыть"),
                false
        ));
        inventory.setItem(49, ItemBuilder.menuItem(
                Material.BARRIER,
                "&#E06C75Закрыть",
                List.of("&7Закрыть кодекс"),
                false
        ));
        fillBackground(Material.BLACK_STAINED_GLASS_PANE);
    }

    @Override
    public void handleClick(InventoryClickEvent event, Player player) {
        int slot = event.getRawSlot();
        if (slot == 49) {
            player.closeInventory();
            feedback.sound(player, feedback.config().sounds().guiClick());
            return;
        }
        if (slot == 48) {
            player.openInventory(new SettingsMenu(player, feedback, prefsService, catalog).getInventory());
            feedback.sound(player, feedback.config().sounds().guiClick());
            return;
        }
        for (ModuleId module : ModuleId.values()) {
            if (module.slot() == slot) {
                if (event.isRightClick() && feedback.config().isModuleEnabled(module)) {
                    boolean nowOn = prefsService.get(player.getUniqueId()).toggleModule(module);
                    feedback.sound(player, nowOn ? feedback.config().sounds().toggleOn() : feedback.config().sounds().toggleOff());
                    render();
                    return;
                }
                player.openInventory(new ModuleDetailMenu(player, module, feedback, prefsService, catalog).getInventory());
                feedback.sound(player, feedback.config().sounds().guiClick());
                return;
            }
        }
    }
}
