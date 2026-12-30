package ru.javaroot.vanillareload.list;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Campfire;
import org.bukkit.block.data.Lightable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.platform.TaskRunner;
import ru.javaroot.vanillareload.service.CampfireService;
import ru.javaroot.vanillareload.service.CooldownService;
import ru.javaroot.vanillareload.service.FeedbackService;

import java.util.Map;

public final class CampfireList implements Listener {

    private final CampfireService campfires;
    private final FeedbackService feedback;
    private final CooldownService cooldowns;
    private final TaskRunner tasks;

    public CampfireList(CampfireService campfires, FeedbackService feedback, CooldownService cooldowns, TaskRunner tasks) {
        this.campfires = campfires;
        this.feedback = feedback;
        this.cooldowns = cooldowns;
        this.tasks = tasks;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.CAMPFIRE)) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null || (block.getType() != Material.CAMPFIRE && block.getType() != Material.SOUL_CAMPFIRE)) {
            return;
        }
        ItemStack hand = event.getItem();
        if (hand == null || hand.getType().isAir()) {
            return;
        }
        if (feedback.config().campfire().coloredSmoke() && hand.getType().name().endsWith("_DYE")) {
            Color color = campfires.setSmokeColor(block.getWorld().getName(), block.getX(), block.getY(), block.getZ(), hand.getType());
            if (color != null) {
                event.setCancelled(true);
                hand.setAmount(hand.getAmount() - 1);
                block.getWorld().spawnParticle(
                        Particle.DUST, block.getLocation().add(0.5, 1.2, 0.5), 14, 0.3, 0.4, 0.3, 0.0,
                        new Particle.DustOptions(color, 1.8f)
                );
                feedback.actionbar(player, feedback.messages().campfireSmoke);
                feedback.sound(player, feedback.config().sounds().toggleOn());
            }
            return;
        }
        if (player.isSneaking() && isRawCampfireFood(hand.getType()) && block.getState() instanceof Campfire state) {
            boolean placed = false;
            for (int slot = 0; slot < 4; slot++) {
                if (hand.getAmount() <= 0) {
                    break;
                }
                ItemStack existing = state.getItem(slot);
                if (existing == null || existing.getType().isAir()) {
                    ItemStack single = hand.clone();
                    single.setAmount(1);
                    state.setItem(slot, single);
                    hand.setAmount(hand.getAmount() - 1);
                    placed = true;
                }
            }
            if (placed) {
                state.update(true);
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() == Material.CAMPFIRE || block.getType() == Material.SOUL_CAMPFIRE) {
            campfires.remove(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
        }
    }

    public void tickRest(Player player) {
        if (!feedback.canUse(player, ModuleId.CAMPFIRE)) {
            return;
        }
        int radius = feedback.config().campfire().restRadius();
        Block fire = findLitCampfire(player.getLocation(), radius);
        if (fire == null) {
            return;
        }
        if (!cooldowns.tryAcquire(player.getUniqueId(), "campfire_rest", 5000L)) {
            return;
        }
        boolean soul = fire.getType() == Material.SOUL_CAMPFIRE;
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 140, 0, true, false));
        String label = "реген у огня";
        if (soul && feedback.config().campfire().cleanseOnSoul()) {
            player.removePotionEffect(PotionEffectType.POISON);
            player.removePotionEffect(PotionEffectType.SLOWNESS);
            player.removePotionEffect(PotionEffectType.WEAKNESS);
            player.removePotionEffect(PotionEffectType.WITHER);
            label = "реген и очищение";
        }
        feedback.actionbar(player, feedback.messages().campfireRest, "effect", label);
    }

    public void tickSmoke() {
        if (!feedback.config().isModuleEnabled(ModuleId.CAMPFIRE)) {
            return;
        }
        for (Map.Entry<CampfireService.FireKey, Color> entry : campfires.snapshot().entrySet()) {
            CampfireService.FireKey key = entry.getKey();
            World world = Bukkit.getWorld(key.world());
            if (world == null) {
                continue;
            }
            Location loc = new Location(world, key.x() + 0.5, key.y() + 1.0, key.z() + 0.5);
            Color color = entry.getValue();
            tasks.runAtLocation(loc, () -> {
                if (!world.isChunkLoaded(key.x() >> 4, key.z() >> 4)) {
                    return;
                }
                Block block = world.getBlockAt(key.x(), key.y(), key.z());
                if (block.getType() != Material.CAMPFIRE && block.getType() != Material.SOUL_CAMPFIRE) {
                    campfires.remove(key.world(), key.x(), key.y(), key.z());
                    return;
                }
                if (block.getBlockData() instanceof Lightable light && !light.isLit()) {
                    return;
                }
                Particle.DustOptions dust = new Particle.DustOptions(color, 2.4f);
                for (int y = 1; y <= 14; y += 3) {
                    world.spawnParticle(Particle.DUST, key.x() + 0.5, key.y() + y, key.z() + 0.5, 2, 0.25, 0.4, 0.25, 0.0, dust);
                }
            });
        }
    }

    private static Block findLitCampfire(Location loc, int radius) {
        int bx = loc.getBlockX();
        int by = loc.getBlockY();
        int bz = loc.getBlockZ();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    Block block = loc.getWorld().getBlockAt(bx + dx, by + dy, bz + dz);
                    if ((block.getType() == Material.CAMPFIRE || block.getType() == Material.SOUL_CAMPFIRE)
                            && block.getBlockData() instanceof Lightable light && light.isLit()) {
                        return block;
                    }
                }
            }
        }
        return null;
    }

    private static boolean isRawCampfireFood(Material mat) {
        return switch (mat) {
            case BEEF, PORKCHOP, CHICKEN, MUTTON, RABBIT, COD, SALMON, POTATO, KELP -> true;
            default -> false;
        };
    }
}
