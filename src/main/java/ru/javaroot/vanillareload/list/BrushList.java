package ru.javaroot.vanillareload.list;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.Armadillo;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Cat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Rabbit;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Turtle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import ru.javaroot.vanillareload.config.MainConfig;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.platform.TextFormatter;
import ru.javaroot.vanillareload.service.BrushService;
import ru.javaroot.vanillareload.service.CooldownService;
import ru.javaroot.vanillareload.service.FeedbackService;
import ru.javaroot.vanillareload.service.PlacedBlockService;

import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class BrushList implements Listener {

    private final ConcurrentHashMap<BlockKey, Integer> progress = new ConcurrentHashMap<>();
    private final BrushService brushService;
    private final PlacedBlockService placedBlocks;
    private final FeedbackService feedback;
    private final CooldownService cooldowns;

    public BrushList(
            BrushService brushService,
            PlacedBlockService placedBlocks,
            FeedbackService feedback,
            CooldownService cooldowns
    ) {
        this.brushService = brushService;
        this.placedBlocks = placedBlocks;
        this.feedback = feedback;
        this.cooldowns = cooldowns;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChunkLoad(ChunkLoadEvent event) {
        if (!feedback.config().brush().trackPlacedBlocks()) {
            return;
        }
        placedBlocks.preloadChunk(event.getWorld().getName(), event.getChunk().getX(), event.getChunk().getZ());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!feedback.config().brush().trackPlacedBlocks()) {
            return;
        }
        Block block = event.getBlockPlaced();
        if (brushService.isBrushableBlock(block.getType())) {
            placedBlocks.markPlaced(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        progress.remove(new BlockKey(block.getWorld().getName(), block.getX(), block.getY(), block.getZ()));
        if (feedback.config().brush().trackPlacedBlocks() && brushService.isBrushableBlock(block.getType())) {
            placedBlocks.unmark(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBrushBlock(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.BRUSH)) {
            return;
        }
        ItemStack tool = event.getItem();
        if (tool == null || tool.getType() != Material.BRUSH) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null || !brushService.isBrushableBlock(block.getType())) {
            return;
        }
        if (!cooldowns.tryAcquire(player.getUniqueId(), "brush_stroke", 400L)) {
            return;
        }
        MainConfig.BrushSettings settings = feedback.config().brush();
        String world = block.getWorld().getName();
        BlockKey key = new BlockKey(world, block.getX(), block.getY(), block.getZ());
        int step = progress.merge(key, 1, Integer::sum);
        Location effectLoc = block.getLocation().add(0.5, 0.7, 0.5);
        block.getWorld().spawnParticle(Particle.BLOCK, effectLoc, 10, 0.3, 0.3, 0.3, 0.05, block.getBlockData());
        feedback.sound(player, feedback.config().sounds().brushDone());

        if (step < settings.strokesRequired()) {
            String bar = TextFormatter.progressBar(step, settings.strokesRequired(), 6, feedback.messages().barFill, feedback.messages().barEmpty, "&#E6B450", "&8");
            feedback.actionbar(player, feedback.messages().brushProgress, "bar", bar, "step", String.valueOf(step), "total", String.valueOf(settings.strokesRequired()));
            return;
        }
        progress.remove(key);
        Material original = block.getType();
        Material cleaned = brushService.cleanResult(original);
        if (cleaned != null) {
            block.setType(cleaned);
        }
        boolean playerPlaced = settings.trackPlacedBlocks() && placedBlocks.isPlaced(world, block.getX(), block.getY(), block.getZ());
        if (playerPlaced) {
            placedBlocks.unmark(world, block.getX(), block.getY(), block.getZ());
            feedback.actionbar(player, feedback.messages().brushDone);
            return;
        }
        double bonus = player.getInventory().getItemInOffHand().getType() == Material.RABBIT_FOOT
                ? feedback.config().forgottenMobs().rabbitFootLootBonus()
                : 0.0;
        if (ThreadLocalRandom.current().nextDouble() < settings.lootChance() + bonus) {
            ItemStack relic = brushService.rollRelic(original, bonus);
            block.getWorld().dropItemNaturally(effectLoc, relic);
            block.getWorld().spawnParticle(Particle.END_ROD, effectLoc, 12, 0.3, 0.4, 0.3, 0.03);
            feedback.actionbar(player, feedback.messages().brushLoot, "item", relic.getType().name().toLowerCase(Locale.ROOT).replace('_', ' '));
            feedback.sound(player, feedback.config().sounds().relicFound());
        } else {
            feedback.actionbar(player, feedback.messages().brushDone);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBrushEntity(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.BRUSH)) {
            return;
        }
        if (player.getInventory().getItemInMainHand().getType() != Material.BRUSH) {
            return;
        }
        Entity entity = event.getRightClicked();
        if (!(entity instanceof Bee || entity instanceof Cat || entity instanceof Sheep
                || entity instanceof Rabbit || entity instanceof Turtle || entity instanceof Armadillo)) {
            return;
        }
        if (!cooldowns.tryAcquire(player.getUniqueId(), "brush_entity", 2000L)) {
            return;
        }
        Location loc = entity.getLocation().add(0.0, 0.7, 0.0);
        loc.getWorld().spawnParticle(Particle.HEART, loc, 6, 0.3, 0.3, 0.3, 0.02);
        feedback.sound(player, feedback.config().sounds().petCare());
        if (entity instanceof Bee bee) {
            bee.setAnger(0);
            bee.setTarget(null);
        } else if (entity instanceof Turtle && ThreadLocalRandom.current().nextDouble() < 0.08) {
            loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.TURTLE_SCUTE, 1));
        } else if (entity instanceof Armadillo && ThreadLocalRandom.current().nextDouble() < 0.15) {
            loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.ARMADILLO_SCUTE, 1));
        }
    }

    private record BlockKey(String world, int x, int y, int z) {
    }
}
