package ru.javaroot.vanillareload.list;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.Lightable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.weather.LightningStrikeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.javaroot.vanillareload.config.MainConfig;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.service.CopperService;
import ru.javaroot.vanillareload.service.FeedbackService;

public final class CopperList implements Listener {

    private final CopperService copper;
    private final FeedbackService feedback;

    public CopperList(CopperService copper, FeedbackService feedback) {
        this.copper = copper;
        this.feedback = feedback;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLightning(LightningStrikeEvent event) {
        MainConfig cfg = feedback.config();
        if (!cfg.isModuleEnabled(ModuleId.COPPER_TECH)) {
            return;
        }
        Location hit = event.getLightning().getLocation();
        if (!cfg.isWorldEnabled(hit.getWorld().getName())) {
            return;
        }
        Block rod = findNearbyRod(hit, 2);
        if (rod == null) {
            return;
        }
        copper.charge(rod.getWorld().getName(), rod.getX(), rod.getY(), rod.getZ(), cfg.copper().chargeDurationSec());
        rod.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, rod.getLocation().add(0.5, 0.9, 0.5), 24, 0.5, 0.6, 0.5, 0.08);
        if (hasNearbyAmethyst(rod.getLocation(), 4)) {
            boostCrops(rod.getLocation(), cfg.copper().resonanceRadius());
        }
        for (Entity entity : rod.getWorld().getNearbyEntities(rod.getLocation(), 16.0, 12.0, 16.0)) {
            if (entity instanceof Player player && feedback.canUse(player, ModuleId.COPPER_TECH)) {
                feedback.actionbar(player, feedback.messages().copperCharged);
                feedback.sound(player, cfg.sounds().copperCharge());
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDischarge(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.COPPER_TECH)) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.LIGHTNING_ROD) {
            return;
        }
        ItemStack hand = event.getItem();
        if (hand == null || hand.getType() != Material.COPPER_INGOT) {
            return;
        }
        if (!copper.consumeCharge(block.getWorld().getName(), block.getX(), block.getY(), block.getZ())) {
            return;
        }
        hand.setAmount(hand.getAmount() - 1);
        Location drop = block.getLocation().add(0.5, 1.0, 0.5);
        drop.getWorld().dropItemNaturally(drop, new ItemStack(Material.EXPERIENCE_BOTTLE, 2));
        drop.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, drop, 20, 0.4, 0.4, 0.4, 0.06);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 300, 0, true, true));
        feedback.actionbar(player, feedback.messages().copperDischarge);
        feedback.sound(player, feedback.config().sounds().copperCharge());
    }

    public void tickAntiPhantom(Player player) {
        if (!feedback.canUse(player, ModuleId.COPPER_TECH)) {
            return;
        }
        Location loc = player.getLocation();
        int radius = feedback.config().copper().antiPhantomRadius();
        for (Entity entity : loc.getWorld().getNearbyEntities(loc, radius, radius, radius)) {
            if (entity instanceof Phantom phantom && hasLitBulbWithAmethyst(phantom.getLocation(), 8)) {
                phantom.setTarget(null);
                phantom.getWorld().spawnParticle(Particle.PORTAL, phantom.getLocation(), 6, 0.3, 0.3, 0.3, 0.05);
            }
        }
    }

    private static Block findNearbyRod(Location loc, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    Block block = loc.getWorld().getBlockAt(loc.getBlockX() + dx, loc.getBlockY() + dy, loc.getBlockZ() + dz);
                    if (block.getType() == Material.LIGHTNING_ROD) {
                        return block;
                    }
                }
            }
        }
        return null;
    }

    private static boolean hasNearbyAmethyst(Location loc, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    String name = loc.getWorld().getBlockAt(loc.getBlockX() + dx, loc.getBlockY() + dy, loc.getBlockZ() + dz).getType().name();
                    if (name.contains("AMETHYST")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean hasLitBulbWithAmethyst(Location loc, int radius) {
        for (int dx = -radius; dx <= radius; dx += 2) {
            for (int dy = -6; dy <= 6; dy += 2) {
                for (int dz = -radius; dz <= radius; dz += 2) {
                    Block b = loc.getWorld().getBlockAt(loc.getBlockX() + dx, loc.getBlockY() + dy, loc.getBlockZ() + dz);
                    if (b.getType().name().contains("COPPER_BULB")
                            && b.getBlockData() instanceof Lightable light && light.isLit()
                            && hasNearbyAmethyst(b.getLocation(), 3)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static void boostCrops(Location loc, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    Block b = loc.getWorld().getBlockAt(loc.getBlockX() + dx, loc.getBlockY() + dy, loc.getBlockZ() + dz);
                    if (b.getBlockData() instanceof Ageable age && age.getAge() < age.getMaximumAge()) {
                        age.setAge(Math.min(age.getMaximumAge(), age.getAge() + 1));
                        b.setBlockData(age);
                        b.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, b.getLocation().add(0.5, 0.4, 0.5), 2, 0.2, 0.2, 0.2, 0.01);
                    }
                }
            }
        }
    }
}
