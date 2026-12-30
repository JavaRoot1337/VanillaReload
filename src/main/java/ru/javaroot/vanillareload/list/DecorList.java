package ru.javaroot.vanillareload.list;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.service.FeedbackService;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DecorList implements Listener {

    private final ConcurrentHashMap<UUID, List<Component>> copiedSigns = new ConcurrentHashMap<>();
    private final FeedbackService feedback;

    public DecorList(FeedbackService feedback) {
        this.feedback = feedback;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onToggleFrame(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player player = event.getPlayer();
        if (!player.isSneaking() || !feedback.canUse(player, ModuleId.DECOR)) {
            return;
        }
        if (player.getInventory().getItemInMainHand().getType() != Material.SHEARS) {
            return;
        }
        Entity entity = event.getRightClicked();
        if (!(entity instanceof ItemFrame frame)) {
            return;
        }
        if (frame.getItem().getType().isAir()) {
            return;
        }
        event.setCancelled(true);
        boolean nextVisible = !frame.isVisible();
        frame.setVisible(nextVisible);
        frame.getWorld().spawnParticle(Particle.WAX_OFF, frame.getLocation(), 8, 0.2, 0.2, 0.2, 0.02);
        feedback.actionbar(player, nextVisible ? feedback.messages().decorVisible : feedback.messages().decorInvisible);
        feedback.sound(player, nextVisible ? feedback.config().sounds().toggleOff() : feedback.config().sounds().toggleOn());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFramePop(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof ItemFrame frame && !frame.isVisible()) {
            frame.setVisible(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSignCopyPaste(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.DECOR)) {
            return;
        }
        ItemStack hand = event.getItem();
        if (hand == null || hand.getType() != Material.FEATHER) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null || !(block.getState() instanceof Sign sign)) {
            return;
        }
        event.setCancelled(true);
        SignSide front = sign.getSide(Side.FRONT);
        if (!player.isSneaking()) {
            copiedSigns.put(player.getUniqueId(), List.copyOf(front.lines()));
            feedback.actionbar(player, feedback.messages().signCopied);
            feedback.sound(player, feedback.config().sounds().guiClick());
            return;
        }
        List<Component> saved = copiedSigns.get(player.getUniqueId());
        if (saved == null) {
            return;
        }
        for (int i = 0; i < Math.min(4, saved.size()); i++) {
            front.line(i, saved.get(i));
        }
        sign.update(true);
        block.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, block.getLocation().add(0.5, 0.5, 0.5), 6, 0.3, 0.3, 0.3, 0.01);
        feedback.actionbar(player, feedback.messages().signPasted);
        feedback.sound(player, feedback.config().sounds().toggleOn());
    }

    public void clearPlayer(UUID playerId) {
        copiedSigns.remove(playerId);
    }
}
