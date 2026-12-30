package ru.javaroot.vanillareload.list;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import ru.javaroot.vanillareload.config.MainConfig;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.platform.DirectionMath;
import ru.javaroot.vanillareload.platform.TextFormatter;
import ru.javaroot.vanillareload.service.CooldownService;
import ru.javaroot.vanillareload.service.FeedbackService;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class OceanList implements Listener {

    private static final List<String> BOTTLES = List.of(
            "Если читаешь это - ищи высокий утёс на закате. Говорят, под мхом всё ещё блестит медь старых строителей.",
            "Шторм унёс нашу лодку мимо рифа. Кто найдёт тёплый костёр душ - передай привет путникам.",
            "Помни: аметистовый звон всегда ведёт домой. Забери этот свиток как знак доброго моря."
    );

    private final FeedbackService feedback;
    private final CooldownService cooldowns;

    public OceanList(FeedbackService feedback, CooldownService cooldowns) {
        this.feedback = feedback;
        this.cooldowns = cooldowns;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.OCEAN)) {
            return;
        }
        MainConfig.OceanSettings settings = feedback.config().ocean();
        double chance = settings.bottleChance();
        if (player.getWorld().isThundering()) {
            chance *= settings.stormBonusMultiplier();
        }
        if (player.getInventory().getItemInOffHand().getType() == Material.RABBIT_FOOT) {
            chance += feedback.config().forgottenMobs().rabbitFootLootBonus() * 0.25;
        }
        if (ThreadLocalRandom.current().nextDouble() > chance) {
            return;
        }
        ItemStack scroll = createBottleBook(player.getLocation());
        player.getInventory().addItem(scroll).values().forEach(extra ->
                player.getWorld().dropItemNaturally(player.getLocation(), extra));
        feedback.actionbar(player, feedback.messages().oceanBottle);
        feedback.sound(player, feedback.config().sounds().relicFound());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onNautilus(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.OCEAN)) {
            return;
        }
        ItemStack hand = event.getItem();
        if (hand == null || hand.getType() != Material.NAUTILUS_SHELL) {
            return;
        }
        int cdSec = feedback.config().ocean().nautilusCooldownSec();
        if (!cooldowns.tryAcquire(player.getUniqueId(), "nautilus", cdSec * 1000L)) {
            feedback.cooldown(player, cooldowns.remainingSeconds(player.getUniqueId(), "nautilus"));
            return;
        }
        Location base = player.getLocation();
        Location ocean = findNearestOcean(base);
        if (ocean == null) {
            feedback.actionbar(player, feedback.messages().nautilusNone);
            return;
        }
        int dist = DirectionMath.horizontalDistance(base.getX(), base.getZ(), ocean.getX(), ocean.getZ());
        String arrow = DirectionMath.arrow(base.getYaw(), base.getX(), base.getZ(), ocean.getX(), ocean.getZ());
        String dir = DirectionMath.compassCardinal(base.getX(), base.getZ(), ocean.getX(), ocean.getZ());
        feedback.actionbar(player, feedback.messages().nautilusHint, "arrow", arrow, "dist", String.valueOf(dist), "dir", dir);
        feedback.sound(player, feedback.config().sounds().bellAlert());
    }

    private static Location findNearestOcean(Location base) {
        int bx = base.getBlockX();
        int bz = base.getBlockZ();
        for (int radius = 32; radius <= 512; radius += 48) {
            for (int angle = 0; angle < 8; angle++) {
                double rad = (Math.PI * 2.0 * angle) / 8.0;
                int x = bx + (int) Math.round(Math.cos(rad) * radius);
                int z = bz + (int) Math.round(Math.sin(rad) * radius);
                Biome biome = base.getWorld().getBiome(x, 63, z);
                if (biome.key().value().contains("ocean")) {
                    return new Location(base.getWorld(), x, 63, z);
                }
            }
        }
        return null;
    }

    private static ItemStack createBottleBook(Location loc) {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK, 1);
        if (book.getItemMeta() instanceof BookMeta meta) {
            meta.setTitle("Послание в бутылке");
            meta.setAuthor("Море");
            meta.displayName(TextFormatter.itemText("&#7CC7E8Послание в бутылке"));
            String story = BOTTLES.get(ThreadLocalRandom.current().nextInt(BOTTLES.size()));
            int hintX = loc.getBlockX() + ThreadLocalRandom.current().nextInt(-180, 181);
            int hintZ = loc.getBlockZ() + ThreadLocalRandom.current().nextInt(-180, 181);
            meta.addPages(TextFormatter.format(story + "\n\n&7Ориентир: &f" + hintX + ", " + hintZ));
            book.setItemMeta(meta);
        }
        return book;
    }
}
