package ru.javaroot.vanillareload.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import ru.javaroot.vanillareload.model.MechanicCard;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.platform.ItemBuilder;
import ru.javaroot.vanillareload.service.CodexCatalog;
import ru.javaroot.vanillareload.service.FeedbackService;
import ru.javaroot.vanillareload.service.PrefsService;

import java.util.ArrayList;
import java.util.List;

public final class ModuleDetailMenu extends SafeMenu {

    private final Player viewer;
    private final ModuleId module;
    private final FeedbackService feedback;
    private final PrefsService prefsService;
    private final CodexCatalog catalog;

    public ModuleDetailMenu(
            Player viewer,
            ModuleId module,
            FeedbackService feedback,
            PrefsService prefsService,
            CodexCatalog catalog
    ) {
        super(45, module.title() + " &8| &7Механики");
        this.viewer = viewer;
        this.module = module;
        this.feedback = feedback;
        this.prefsService = prefsService;
        this.catalog = catalog;
        render();
    }

    private void render() {
        fillBorder(Material.GRAY_STAINED_GLASS_PANE);
        List<MechanicCard> cards = catalog.cardsFor(module);
        int[] slots = {11, 13, 15, 22, 29, 31, 33};
        for (int i = 0; i < Math.min(cards.size(), slots.length); i++) {
            MechanicCard card = cards.get(i);
            List<String> lore = new ArrayList<>();
            lore.add("&#E6B450Как использовать:");
            lore.add("&f" + card.howTo());
            lore.add("");
            lore.add("&#6DD17AЭффект:");
            lore.add("&f" + card.effect());
            if (!card.details().isEmpty()) {
                lore.add("");
                lore.addAll(card.details());
            }
            inventory.setItem(slots[i], ItemBuilder.menuItem(card.icon(), card.title(), lore, true));
        }

        boolean personalOn = prefsService.get(viewer.getUniqueId()).isModuleEnabled(module);
        inventory.setItem(36, ItemBuilder.menuItem(
                Material.ARROW,
                "&#E6B450← Назад",
                List.of("&7Вернуться в кодекс"),
                false
        ));
        inventory.setItem(40, ItemBuilder.menuItem(
                personalOn ? Material.LIME_DYE : Material.GRAY_DYE,
                personalOn ? "&#6DD17AВключён лично" : "&7Выключен лично",
                List.of("&7Нажми, чтобы переключить для себя"),
                personalOn
        ));
        if (viewer.hasPermission("vanillareload.admin")) {
            boolean globalOn = feedback.config().isModuleEnabled(module);
            inventory.setItem(44, ItemBuilder.menuItem(
                    globalOn ? Material.REDSTONE_TORCH : Material.LEVER,
                    globalOn ? "&#6DD17AСервер: ВКЛ" : "&#E06C75Сервер: ВЫКЛ",
                    List.of("&7Админ-переключатель модуля"),
                    globalOn
            ));
        }
        fillBackground(Material.BLACK_STAINED_GLASS_PANE);
    }

    @Override
    public void handleClick(InventoryClickEvent event, Player player) {
        int slot = event.getRawSlot();
        if (slot == 36) {
            player.openInventory(new CodexMenu(player, feedback, prefsService, catalog).getInventory());
            feedback.sound(player, feedback.config().sounds().guiClick());
            return;
        }
        if (slot == 40) {
            boolean nowOn = prefsService.get(player.getUniqueId()).toggleModule(module);
            feedback.sound(player, nowOn ? feedback.config().sounds().toggleOn() : feedback.config().sounds().toggleOff());
            render();
            return;
        }
        if (slot == 44 && player.hasPermission("vanillareload.admin")) {
            boolean next = !feedback.config().isModuleEnabled(module);
            feedback.config().setModuleRuntime(module, next);
            feedback.sound(player, next ? feedback.config().sounds().toggleOn() : feedback.config().sounds().toggleOff());
            render();
        }
    }
}
