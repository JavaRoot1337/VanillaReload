package ru.javaroot.vanillareload.list;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Biome;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sniffer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.inventory.ItemStack;
import ru.javaroot.vanillareload.config.MainConfig;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.service.FeedbackService;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class SnifferList implements Listener {

    private final FeedbackService feedback;

    public SnifferList(FeedbackService feedback) {
        this.feedback = feedback;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSnifferDig(EntityDropItemEvent event) {
        if (!(event.getEntity() instanceof Sniffer sniffer)) {
            return;
        }
        MainConfig cfg = feedback.config();
        if (!cfg.isModuleEnabled(ModuleId.SNIFFER) || !cfg.isWorldEnabled(sniffer.getWorld().getName())) {
            return;
        }
        Material dropped = event.getItemDrop().getItemStack().getType();
        if (dropped != Material.TORCHFLOWER_SEEDS && dropped != Material.PITCHER_POD) {
            return;
        }
        MainConfig.SnifferSettings settings = cfg.sniffer();
        if (ThreadLocalRandom.current().nextDouble() > settings.biomeBonusChance()) {
            return;
        }
        Location loc = sniffer.getLocation();
        ItemStack relic = rollBiomeRelic(loc, settings.deepRareChance());
        event.getItemDrop().setItemStack(relic);
        loc.getWorld().spawnParticle(Particle.END_ROD, loc.clone().add(0, 1.0, 0), 14, 0.4, 0.4, 0.4, 0.04);
        String name = relic.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        for (Entity near : loc.getWorld().getNearbyEntities(loc, 16.0, 10.0, 16.0)) {
            if (near instanceof Player player && feedback.canUse(player, ModuleId.SNIFFER)) {
                feedback.actionbar(player, feedback.messages().snifferRelic, "item", name);
                feedback.sound(player, cfg.sounds().relicFound());
            }
        }
    }

    private static ItemStack rollBiomeRelic(Location loc, double deepRareChance) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        if (loc.getBlockY() < 0 && rng.nextDouble() < deepRareChance) {
            return rng.nextBoolean() ? new ItemStack(Material.ECHO_SHARD, 1) : new ItemStack(Material.DIAMOND, 1);
        }
        Biome biome = loc.getWorld().getBiome(loc);
        String key = biome.key().value();
        if (key.contains("desert") || key.contains("badlands")) {
            return switch (rng.nextInt(3)) {
                case 0 -> new ItemStack(Material.GOLD_INGOT, 1 + rng.nextInt(2));
                case 1 -> new ItemStack(Material.PRIZE_POTTERY_SHERD, 1);
                default -> new ItemStack(Material.RAW_GOLD, 2);
            };
        }
        if (key.contains("jungle") || key.contains("swamp") || key.contains("mangrove")) {
            return switch (rng.nextInt(3)) {
                case 0 -> new ItemStack(Material.EMERALD, 1 + rng.nextInt(2));
                case 1 -> new ItemStack(Material.SLIME_BALL, 2 + rng.nextInt(2));
                default -> new ItemStack(Material.SPORE_BLOSSOM, 1);
            };
        }
        if (key.contains("taiga") || key.contains("snow") || key.contains("ice") || key.contains("grove")) {
            return switch (rng.nextInt(3)) {
                case 0 -> new ItemStack(Material.AMETHYST_SHARD, 2 + rng.nextInt(2));
                case 1 -> new ItemStack(Material.BLUE_ICE, 1);
                default -> new ItemStack(Material.SWEET_BERRIES, 3);
            };
        }
        return switch (rng.nextInt(3)) {
            case 0 -> new ItemStack(Material.HONEYCOMB, 2);
            case 1 -> new ItemStack(Material.GLOW_BERRIES, 2 + rng.nextInt(2));
            default -> new ItemStack(Material.EMERALD, 1);
        };
    }
}
