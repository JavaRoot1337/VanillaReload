package ru.javaroot.vanillareload.list;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BellRingEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.javaroot.vanillareload.config.MainConfig;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.platform.DirectionMath;
import ru.javaroot.vanillareload.platform.TextFormatter;
import ru.javaroot.vanillareload.service.CooldownService;
import ru.javaroot.vanillareload.service.FeedbackService;

import java.util.List;

public final class BellAmethystList implements Listener {

    private final NamespacedKey bellWorldKey;
    private final NamespacedKey bellPosKey;
    private final FeedbackService feedback;
    private final CooldownService cooldowns;

    public BellAmethystList(JavaPlugin plug, FeedbackService feedback, CooldownService cooldowns) {
        this.bellWorldKey = new NamespacedKey(plug, "bell_world");
        this.bellPosKey = new NamespacedKey(plug, "bell_pos");
        this.feedback = feedback;
        this.cooldowns = cooldowns;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBellRing(BellRingEvent event) {
        MainConfig cfg = feedback.config();
        if (!cfg.isModuleEnabled(ModuleId.BELLS_AMETHYST)) {
            return;
        }
        Block block = event.getBlock();
        if (!cfg.isWorldEnabled(block.getWorld().getName())) {
            return;
        }
        MainConfig.BellSettings settings = cfg.bells();
        if (event.getEntity() instanceof Player ringer) {
            if (!cooldowns.tryAcquire(ringer.getUniqueId(), "bell_alert", settings.cooldownSec() * 1000L)) {
                return;
            }
        }
        Location loc = block.getLocation().add(0.5, 0.5, 0.5);
        int found = 0;
        for (Entity entity : loc.getWorld().getNearbyEntities(loc, settings.alertRadius(), settings.alertRadius(), settings.alertRadius())) {
            if (entity instanceof Monster monster) {
                monster.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, settings.glowSeconds() * 20, 0, false, false));
                found++;
            }
        }
        loc.getWorld().spawnParticle(Particle.SONIC_BOOM, loc, 1);
        for (Entity entity : loc.getWorld().getNearbyEntities(loc, settings.alertRadius(), settings.alertRadius(), settings.alertRadius())) {
            if (entity instanceof Player player && feedback.canUse(player, ModuleId.BELLS_AMETHYST)) {
                feedback.actionbar(player, feedback.messages().bellAlert, "count", String.valueOf(found));
                feedback.sound(player, cfg.sounds().bellAlert());
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAmethystInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.BELLS_AMETHYST)) {
            return;
        }
        ItemStack hand = event.getItem();
        if (hand == null || hand.getType() != Material.AMETHYST_SHARD) {
            return;
        }
        Action action = event.getAction();
        Block clicked = event.getClickedBlock();
        if (action == Action.RIGHT_CLICK_BLOCK && clicked != null && clicked.getType() == Material.BELL) {
            event.setCancelled(true);
            ItemStack single = hand.clone();
            single.setAmount(1);
            ItemMeta meta = single.getItemMeta();
            if (meta == null) {
                return;
            }
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(bellWorldKey, PersistentDataType.STRING, clicked.getWorld().getName());
            pdc.set(bellPosKey, PersistentDataType.STRING, clicked.getX() + "," + clicked.getY() + "," + clicked.getZ());
            meta.displayName(TextFormatter.itemText("&#7CC7E8Аметистовый компас"));
            meta.lore(TextFormatter.itemLore(List.of(
                    "&7Привязан к колоколу: &f" + clicked.getX() + ", " + clicked.getY() + ", " + clicked.getZ(),
                    "&7ПКМ в руке покажет направление"
            )));
            meta.setEnchantmentGlintOverride(true);
            single.setItemMeta(meta);
            if (hand.getAmount() > 1) {
                hand.setAmount(hand.getAmount() - 1);
                player.getInventory().addItem(single).values().forEach(extra ->
                        player.getWorld().dropItemNaturally(player.getLocation(), extra));
            } else {
                player.getInventory().setItemInMainHand(single);
            }
            feedback.actionbar(player, feedback.messages().bellBound,
                    "x", String.valueOf(clicked.getX()),
                    "y", String.valueOf(clicked.getY()),
                    "z", String.valueOf(clicked.getZ()));
            feedback.sound(player, feedback.config().sounds().compassBind());
            return;
        }
        if ((action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) && hand.hasItemMeta()) {
            ItemMeta meta = hand.getItemMeta();
            if (meta == null) {
                return;
            }
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            String worldName = pdc.get(bellWorldKey, PersistentDataType.STRING);
            String posRaw = pdc.get(bellPosKey, PersistentDataType.STRING);
            if (worldName == null || posRaw == null || !worldName.equals(player.getWorld().getName())) {
                return;
            }
            String[] parts = posRaw.split(",");
            if (parts.length != 3) {
                return;
            }
            int x = Integer.parseInt(parts[0]);
            int z = Integer.parseInt(parts[2]);
            int dist = DirectionMath.horizontalDistance(player.getLocation().getX(), player.getLocation().getZ(), x, z);
            String arrow = DirectionMath.arrow(player.getLocation().getYaw(), player.getLocation().getX(), player.getLocation().getZ(), x, z);
            String dir = DirectionMath.compassCardinal(player.getLocation().getX(), player.getLocation().getZ(), x, z);
            feedback.actionbar(player, feedback.messages().bellCompass, "arrow", arrow, "dist", String.valueOf(dist), "dir", dir);
            feedback.sound(player, feedback.config().sounds().compassBind());
        }
    }
}
