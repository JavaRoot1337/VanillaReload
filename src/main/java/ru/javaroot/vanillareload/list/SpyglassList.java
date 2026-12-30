package ru.javaroot.vanillareload.list;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import ru.javaroot.vanillareload.config.MainConfig;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.platform.DirectionMath;
import ru.javaroot.vanillareload.platform.TextFormatter;
import ru.javaroot.vanillareload.service.CooldownService;
import ru.javaroot.vanillareload.service.FeedbackService;
import ru.javaroot.vanillareload.service.PingService;

import java.util.Locale;

public final class SpyglassList implements Listener {

    private final FeedbackService feedback;
    private final CooldownService cooldowns;
    private final PingService pings;

    public SpyglassList(FeedbackService feedback, CooldownService cooldowns, PingService pings) {
        this.feedback = feedback;
        this.cooldowns = cooldowns;
        this.pings = pings;
    }

    public void tickScanner(Player player) {
        if (!feedback.canUse(player, ModuleId.SPYGLASS)) {
            return;
        }
        ItemStack main = player.getInventory().getItemInMainHand();
        ItemStack off = player.getInventory().getItemInOffHand();
        if (main.getType() != Material.SPYGLASS && off.getType() != Material.SPYGLASS) {
            return;
        }
        if (!player.isHandRaised()) {
            return;
        }
        int range = feedback.config().spyglass().scanRange();
        RayTraceResult trace = player.getWorld().rayTraceEntities(
                player.getEyeLocation(),
                player.getEyeLocation().getDirection(),
                range,
                0.7,
                entity -> !entity.equals(player) && entity instanceof LivingEntity
        );
        if (trace == null || !(trace.getHitEntity() instanceof LivingEntity target)) {
            return;
        }
        String bar = buildHealthBar(target);
        int dist = DirectionMath.distance(
                player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(),
                target.getLocation().getX(), target.getLocation().getY(), target.getLocation().getZ()
        );
        String name = prettyName(target);
        String extra = "";
        if (target instanceof AbstractHorse horse) {
            AttributeInstance speedAttr = horse.getAttribute(Attribute.MOVEMENT_SPEED);
            AttributeInstance jumpAttr = horse.getAttribute(Attribute.JUMP_STRENGTH);
            double speed = speedAttr != null ? speedAttr.getValue() * 43.17 : 0.0;
            double jump = jumpAttr != null ? jumpAttr.getValue() * 5.29 : 0.0;
            extra = String.format(Locale.ROOT, " &8| &#7CC7E8%.1fм/с %.1fбл", speed, jump);
        } else if (target instanceof Villager villager) {
            extra = " &8| &#E6B450" + villager.getProfession().key().value() + " ур." + villager.getVillagerLevel();
        }
        feedback.actionbar(player, "&f" + name + " &8| " + bar + " &8| &7" + dist + "м" + extra);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.LEFT_CLICK_AIR && action != Action.LEFT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.SPYGLASS)) {
            return;
        }
        if (player.getInventory().getItemInMainHand().getType() != Material.SPYGLASS) {
            return;
        }
        if (!player.isHandRaised() && !player.isSneaking()) {
            return;
        }
        MainConfig.SpyglassSettings settings = feedback.config().spyglass();
        ItemStack offhand = player.getInventory().getItemInOffHand();
        if (offhand.getType() == Material.ECHO_SHARD) {
            triggerEchoScan(player, offhand, settings);
            return;
        }
        if (!cooldowns.tryAcquire(player.getUniqueId(), "spyglass_ping", settings.pingCooldownSec() * 1000L)) {
            feedback.cooldown(player, cooldowns.remainingSeconds(player.getUniqueId(), "spyglass_ping"));
            return;
        }
        RayTraceResult entityHit = player.getWorld().rayTraceEntities(
                player.getEyeLocation(),
                player.getEyeLocation().getDirection(),
                settings.pingRange(),
                0.8,
                entity -> !entity.equals(player) && entity instanceof LivingEntity
        );
        if (entityHit != null && entityHit.getHitEntity() instanceof LivingEntity target) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, settings.pingDurationSec() * 20, 0, false, false));
            String label = prettyName(target);
            pings.spawnPing(player, target.getLocation(), label, settings.pingDurationSec());
            int dist = DirectionMath.distance(
                    player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(),
                    target.getLocation().getX(), target.getLocation().getY(), target.getLocation().getZ()
            );
            feedback.actionbar(player, feedback.messages().pingSent, "target", label, "dist", String.valueOf(dist));
            feedback.sound(player, feedback.config().sounds().ping());
            return;
        }
        RayTraceResult blockHit = player.rayTraceBlocks(settings.pingRange());
        if (blockHit != null && blockHit.getHitBlock() != null) {
            Block block = blockHit.getHitBlock();
            String label = block.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
            pings.spawnPing(player, block.getLocation().add(0.5, 0.2, 0.5), label, settings.pingDurationSec());
            int dist = DirectionMath.distance(
                    player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(),
                    block.getX(), block.getY(), block.getZ()
            );
            feedback.actionbar(player, feedback.messages().pingSent, "target", label, "dist", String.valueOf(dist));
            feedback.sound(player, feedback.config().sounds().ping());
        }
    }

    private void triggerEchoScan(Player player, ItemStack offhand, MainConfig.SpyglassSettings settings) {
        if (!cooldowns.tryAcquire(player.getUniqueId(), "spyglass_echo", settings.echoCooldownSec() * 1000L)) {
            feedback.cooldown(player, cooldowns.remainingSeconds(player.getUniqueId(), "spyglass_echo"));
            return;
        }
        if (settings.consumeEchoShard()) {
            offhand.setAmount(offhand.getAmount() - 1);
        }
        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        for (int i = 2; i <= settings.echoRange(); i += 2) {
            Location point = eye.clone().add(dir.clone().multiply(i));
            point.getWorld().spawnParticle(Particle.SCULK_SOUL, point, 2, 0.15, 0.15, 0.15, 0.01);
            point.getWorld().spawnParticle(
                    Particle.DUST, point, 1, 0.1, 0.1, 0.1, 0.0,
                    new Particle.DustOptions(Color.fromRGB(100, 210, 240), 1.0f)
            );
        }
        int mobs = 0;
        for (Entity entity : player.getWorld().getNearbyEntities(eye, settings.echoRange(), settings.echoRange(), settings.echoRange())) {
            if (entity instanceof Monster monster) {
                Vector toTarget = monster.getLocation().toVector().subtract(eye.toVector()).normalize();
                if (toTarget.dot(dir) > 0.72) {
                    monster.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 160, 0, false, false));
                    mobs++;
                }
            }
        }
        String blockFound = findSpecialAhead(eye, dir, settings.echoRange());
        if (mobs == 0 && blockFound == null) {
            feedback.actionbar(player, feedback.messages().echoEmpty);
        } else {
            String summary = (mobs > 0 ? "угроз: " + mobs : "") + (mobs > 0 && blockFound != null ? ", " : "") + (blockFound != null ? blockFound : "");
            feedback.actionbar(player, feedback.messages().echoFound, "info", summary);
        }
        feedback.sound(player, feedback.config().sounds().copperCharge());
    }

    private static String findSpecialAhead(Location eye, Vector dir, int range) {
        for (int i = 2; i <= range; i++) {
            Block block = eye.clone().add(dir.clone().multiply(i)).getBlock();
            if (block.getState() instanceof Container) {
                return "контейнер (" + i + "м)";
            }
            String name = block.getType().name();
            if (name.contains("DIAMOND_ORE") || name.equals("ANCIENT_DEBRIS") || name.equals("SPAWNER")) {
                return name.toLowerCase(Locale.ROOT).replace('_', ' ') + " (" + i + "м)";
            }
        }
        return null;
    }

    private String buildHealthBar(LivingEntity entity) {
        AttributeInstance maxAttr = entity.getAttribute(Attribute.MAX_HEALTH);
        double max = maxAttr != null ? maxAttr.getValue() : 20.0;
        double current = Math.max(0.0, entity.getHealth());
        String color = current / max > 0.5 ? "&#6DD17A" : (current / max > 0.25 ? "&#E6B450" : "&#E06C75");
        return TextFormatter.progressBar(current, max, 6, feedback.messages().barFill, feedback.messages().barEmpty, color, "&8")
                + " &f" + (int) Math.ceil(current) + "&7/" + (int) Math.ceil(max);
    }

    private static String prettyName(LivingEntity entity) {
        if (entity instanceof Player p) {
            return p.getName();
        }
        if (entity.customName() != null) {
            return TextFormatter.stripColors(entity.getName());
        }
        return entity.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }
}
