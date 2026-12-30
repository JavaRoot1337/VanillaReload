package ru.javaroot.vanillareload.list;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import ru.javaroot.vanillareload.config.MainConfig;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.platform.DirectionMath;
import ru.javaroot.vanillareload.service.CooldownService;
import ru.javaroot.vanillareload.service.FeedbackService;

import java.util.Locale;

public final class ForgottenMobList implements Listener {

    private final FeedbackService feedback;
    private final CooldownService cooldowns;

    public ForgottenMobList(FeedbackService feedback, CooldownService cooldowns) {
        this.feedback = feedback;
        this.cooldowns = cooldowns;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFallDamage(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (!feedback.canUse(player, ModuleId.FORGOTTEN_MOBS)) {
            return;
        }
        if (player.getInventory().getItemInOffHand().getType() == Material.RABBIT_FOOT) {
            double reduction = feedback.config().forgottenMobs().rabbitFootFallReduction();
            event.setDamage(event.getDamage() * (1.0 - reduction));
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onMembraneParachute(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.FORGOTTEN_MOBS)) {
            return;
        }
        ItemStack hand = event.getItem();
        if (hand == null || hand.getType() != Material.PHANTOM_MEMBRANE) {
            return;
        }
        if (player.getFallDistance() < 6.0f) {
            return;
        }
        if (!cooldowns.tryAcquire(player.getUniqueId(), "membrane_parachute", 4000L)) {
            return;
        }
        int sec = feedback.config().forgottenMobs().membraneSlowFallSec();
        hand.setAmount(hand.getAmount() - 1);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, sec * 20, 0, true, true));
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 14, 0.4, 0.2, 0.4, 0.04);
        feedback.actionbar(player, feedback.messages().parachute);
        feedback.sound(player, feedback.config().sounds().membraneParachute());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBatScout(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (!(event.getRightClicked() instanceof Bat bat)) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.FORGOTTEN_MOBS)) {
            return;
        }
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getType() != Material.GLOW_BERRIES) {
            return;
        }
        if (!cooldowns.tryAcquire(player.getUniqueId(), "bat_scout", 10_000L)) {
            feedback.cooldown(player, cooldowns.remainingSeconds(player.getUniqueId(), "bat_scout"));
            return;
        }
        hand.setAmount(hand.getAmount() - 1);
        Location start = bat.getLocation();
        int radius = feedback.config().forgottenMobs().batScoutRadius();
        Block target = findInterestingBlock(start, radius);
        if (target == null) {
            feedback.actionbar(player, feedback.messages().batScoutEmpty);
            return;
        }
        Location end = target.getLocation().add(0.5, 0.5, 0.5);
        Vector step = end.toVector().subtract(start.toVector()).normalize().multiply(0.8);
        int points = Math.min(20, Math.max(4, (int) Math.round(start.distance(end))));
        Location cursor = start.clone();
        for (int i = 0; i < points; i++) {
            cursor.add(step);
            cursor.getWorld().spawnParticle(Particle.GLOW, cursor, 2, 0.08, 0.08, 0.08, 0.0);
        }
        int dist = DirectionMath.distance(start.getX(), start.getY(), start.getZ(), end.getX(), end.getY(), end.getZ());
        String label = target.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        feedback.actionbar(player, feedback.messages().batScoutFound, "target", label, "dist", String.valueOf(dist));
        feedback.sound(player, feedback.config().sounds().ping());
    }

    public void tickTurtleHelmet(Player player) {
        if (!feedback.canUse(player, ModuleId.FORGOTTEN_MOBS)) {
            return;
        }
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet != null && helmet.getType() == Material.TURTLE_HELMET && player.isInWater()) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, 100, 0, true, false));
        }
    }

    private static Block findInterestingBlock(Location loc, int radius) {
        int bx = loc.getBlockX();
        int by = loc.getBlockY();
        int bz = loc.getBlockZ();
        Block best = null;
        double bestDistSq = Double.MAX_VALUE;
        int capped = Math.min(18, radius);
        for (int dx = -capped; dx <= capped; dx += 2) {
            for (int dy = -8; dy <= 8; dy += 2) {
                for (int dz = -capped; dz <= capped; dz += 2) {
                    Block block = loc.getWorld().getBlockAt(bx + dx, by + dy, bz + dz);
                    Material type = block.getType();
                    if (block.getState() instanceof Container
                            || type == Material.DIAMOND_ORE
                            || type == Material.DEEPSLATE_DIAMOND_ORE
                            || type == Material.SPAWNER
                            || type == Material.ANCIENT_DEBRIS) {
                        double dSq = dx * dx + dy * dy + dz * dz;
                        if (dSq < bestDistSq) {
                            bestDistSq = dSq;
                            best = block;
                        }
                    }
                }
            }
        }
        return best;
    }
}
