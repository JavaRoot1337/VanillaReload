package ru.javaroot.vanillareload.list;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.MusicInstrument;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Statistic;
import org.bukkit.block.Block;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.javaroot.vanillareload.config.MainConfig;
import ru.javaroot.vanillareload.model.HornMelody;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.platform.DirectionMath;
import ru.javaroot.vanillareload.platform.TaskRunner;
import ru.javaroot.vanillareload.service.CooldownService;
import ru.javaroot.vanillareload.service.FeedbackService;

import java.util.Locale;

public final class GoatHornList implements Listener {

    private final FeedbackService feedback;
    private final CooldownService cooldowns;
    private final TaskRunner tasks;

    public GoatHornList(FeedbackService feedback, CooldownService cooldowns, TaskRunner tasks) {
        this.feedback = feedback;
        this.cooldowns = cooldowns;
        this.tasks = tasks;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHornUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.GOAT_HORN)) {
            return;
        }
        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.GOAT_HORN) {
            return;
        }
        MusicInstrument instrument = item.getData(DataComponentTypes.INSTRUMENT);
        if (instrument == null) {
            return;
        }
        NamespacedKey instrumentKey = RegistryAccess.registryAccess()
                .getRegistry(RegistryKey.INSTRUMENT)
                .getKey(instrument);
        if (instrumentKey == null) {
            return;
        }
        HornMelody melody = HornMelody.fromInstrumentKey(instrumentKey.value());
        if (melody == null) {
            return;
        }
        MainConfig.HornSettings settings = feedback.config().horns();
        String cdKey = "horn_" + melody.name();
        if (!cooldowns.tryAcquire(player.getUniqueId(), cdKey, settings.cooldownFor(melody) * 1000L)) {
            feedback.cooldown(player, cooldowns.remainingSeconds(player.getUniqueId(), cdKey));
            return;
        }
        spawnRing(player.getLocation().add(0.0, 1.0, 0.0), melody);
        feedback.actionbar(player, feedback.messages().hornActivated, "melody", melody.title());
        switch (melody) {
            case PONDER -> recallPets(player, settings.petRecallRadius());
            case SING -> buffAllies(player, settings.allyRadius());
            case SEEK -> highlightHostiles(player, settings.seekRadius());
            case FEEL -> calmWorld(player, settings.seekRadius());
            case ADMIRE -> raiseBeacon(player);
            case CALL -> boostMount(player);
            case YEARN -> whisperOres(player);
            case DREAM -> sootheSleep(player, settings.allyRadius());
        }
    }

    private void recallPets(Player player, int radius) {
        Location dest = player.getLocation();
        int recalled = 0;
        for (Entity entity : player.getWorld().getNearbyEntities(dest, radius, radius, radius)) {
            if (entity instanceof Tameable tame && tame.isTamed() && player.getUniqueId().equals(tame.getOwnerUniqueId())) {
                tame.teleportAsync(dest.clone().add(0.5, 0.2, 0.5));
                recalled++;
            } else if (entity instanceof AbstractHorse horse && horse.isTamed() && player.getUniqueId().equals(horse.getOwnerUniqueId())) {
                horse.teleportAsync(dest.clone().add(1.0, 0.2, 0.0));
                recalled++;
            }
        }
        feedback.actionbar(player, feedback.messages().hornPets, "count", String.valueOf(recalled));
    }

    private void buffAllies(Player player, int radius) {
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), radius, radius, radius)) {
            if (entity instanceof Player ally) {
                ally.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 400, 0, true, true));
                ally.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 400, 0, true, true));
            }
        }
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 400, 0, true, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 400, 0, true, true));
    }

    private void highlightHostiles(Player player, int radius) {
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), radius, radius, radius)) {
            if (entity instanceof Monster monster) {
                monster.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 120, 0, false, false));
            }
        }
    }

    private void calmWorld(Player player, int radius) {
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), radius, radius, radius)) {
            if (entity instanceof Bee bee) {
                bee.setAnger(0);
                bee.setTarget(null);
            } else if (entity instanceof Piglin piglin) {
                piglin.setTarget(null);
            } else if (entity instanceof Phantom phantom) {
                phantom.damage(4.0);
                phantom.setTarget(null);
            }
        }
        player.setStatistic(Statistic.TIME_SINCE_REST, 0);
    }

    private void raiseBeacon(Player player) {
        Location origin = player.getLocation();
        tasks.runAtLocation(origin, () -> {
            for (int y = 0; y < 38; y += 2) {
                origin.getWorld().spawnParticle(
                        Particle.END_ROD,
                        origin.getX(), origin.getY() + y, origin.getZ(),
                        4, 0.25, 0.4, 0.25, 0.02
                );
            }
        });
        for (Player other : player.getWorld().getPlayers()) {
            if (other.equals(player)) {
                continue;
            }
            int dist = DirectionMath.horizontalDistance(other.getLocation().getX(), other.getLocation().getZ(), origin.getX(), origin.getZ());
            if (dist <= 180) {
                String arrow = DirectionMath.arrow(other.getLocation().getYaw(), other.getLocation().getX(), other.getLocation().getZ(), origin.getX(), origin.getZ());
                feedback.actionbar(
                        other,
                        feedback.messages().hornBeacon,
                        "player", player.getName(),
                        "arrow", arrow,
                        "dist", String.valueOf(dist)
                );
            }
        }
    }

    private void boostMount(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 240, 1, true, true));
        if (player.getVehicle() instanceof LivingEntity mount) {
            mount.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 240, 1, true, true));
            mount.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 240, 0, true, true));
        }
    }

    private void whisperOres(Player player) {
        Location base = player.getLocation();
        int bx = base.getBlockX();
        int by = base.getBlockY();
        int bz = base.getBlockZ();
        Block best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (int dx = -12; dx <= 12; dx++) {
            for (int dy = -8; dy <= 8; dy++) {
                for (int dz = -12; dz <= 12; dz++) {
                    Block candidate = base.getWorld().getBlockAt(bx + dx, by + dy, bz + dz);
                    Material type = candidate.getType();
                    if (type == Material.DIAMOND_ORE || type == Material.DEEPSLATE_DIAMOND_ORE
                            || type == Material.ANCIENT_DEBRIS || type == Material.SPAWNER) {
                        double dSq = dx * dx + dy * dy + dz * dz;
                        if (dSq < bestDistSq) {
                            bestDistSq = dSq;
                            best = candidate;
                        }
                    }
                }
            }
        }
        if (best == null) {
            feedback.actionbar(player, feedback.messages().hornOreNone);
            return;
        }
        int dist = (int) Math.round(Math.sqrt(bestDistSq));
        String dir = DirectionMath.compassCardinal(base.getX(), base.getZ(), best.getX(), best.getZ());
        String name = best.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        feedback.actionbar(player, feedback.messages().hornOreNear, "ore", name, "dist", String.valueOf(dist), "dir", dir);
    }

    private void sootheSleep(Player player, int radius) {
        Location loc = player.getLocation();
        for (Entity entity : loc.getWorld().getNearbyEntities(loc, radius, radius, radius)) {
            if (entity instanceof Player other) {
                other.setStatistic(Statistic.TIME_SINCE_REST, 0);
                other.getWorld().spawnParticle(Particle.WAX_OFF, other.getLocation().add(0, 1.5, 0), 10, 0.4, 0.4, 0.4, 0.02);
            }
        }
        player.setStatistic(Statistic.TIME_SINCE_REST, 0);
    }

    private static void spawnRing(Location center, HornMelody melody) {
        Color color = switch (melody) {
            case SEEK, YEARN -> Color.fromRGB(124, 199, 232);
            case SING, DREAM -> Color.fromRGB(109, 209, 122);
            default -> Color.fromRGB(230, 180, 80);
        };
        Particle.DustOptions dust = new Particle.DustOptions(color, 1.3f);
        for (int i = 0; i < 20; i++) {
            double angle = (Math.PI * 2.0 * i) / 20.0;
            double x = Math.cos(angle) * 2.1;
            double z = Math.sin(angle) * 2.1;
            center.getWorld().spawnParticle(Particle.DUST, center.getX() + x, center.getY(), center.getZ() + z, 1, 0, 0, 0, 0, dust);
        }
    }
}
