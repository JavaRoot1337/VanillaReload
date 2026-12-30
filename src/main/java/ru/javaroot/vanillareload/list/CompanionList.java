package ru.javaroot.vanillareload.list;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.javaroot.vanillareload.config.MainConfig;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.service.CooldownService;
import ru.javaroot.vanillareload.service.FeedbackService;

import java.util.Locale;

public final class CompanionList implements Listener {

    private final FeedbackService feedback;
    private final CooldownService cooldowns;

    public CompanionList(FeedbackService feedback, CooldownService cooldowns) {
        this.feedback = feedback;
        this.cooldowns = cooldowns;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPetOrLeash(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player player = event.getPlayer();
        if (!feedback.canUse(player, ModuleId.COMPANIONS)) {
            return;
        }
        Entity entity = event.getRightClicked();
        ItemStack hand = player.getInventory().getItemInMainHand();
        MainConfig.CompanionSettings settings = feedback.config().companions();

        if (entity instanceof Villager villager && hand.getType() == Material.LEAD && settings.villagerLeash()) {
            if (!cooldowns.tryAcquire(player.getUniqueId(), "villager_leash", settings.villagerLeashCooldownSec() * 1000L)) {
                return;
            }
            if (!villager.isLeashed()) {
                event.setCancelled(true);
                if (villager.setLeashHolder(player)) {
                    hand.setAmount(hand.getAmount() - 1);
                    feedback.sound(player, feedback.config().sounds().petCare());
                }
            }
            return;
        }

        if (!player.isSneaking() || !hand.getType().isAir()) {
            return;
        }
        if (!(entity instanceof Tameable tame) || !tame.isTamed() || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (!cooldowns.tryAcquire(player.getUniqueId(), "pet_care", 2500L)) {
            return;
        }
        event.setCancelled(true);
        living.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 100, 0, true, false));
        living.getWorld().spawnParticle(Particle.HEART, living.getLocation().add(0.0, 0.9, 0.0), 6, 0.3, 0.3, 0.3, 0.02);
        AttributeInstance maxAttr = living.getAttribute(Attribute.MAX_HEALTH);
        int maxHp = (int) Math.ceil(maxAttr != null ? maxAttr.getValue() : 20.0);
        int hp = (int) Math.ceil(living.getHealth());
        String owner = tame.getOwner() != null && tame.getOwner().getName() != null ? tame.getOwner().getName() : "неизвестно";
        String petName = living.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        feedback.actionbar(player, feedback.messages().petCare,
                "pet", petName,
                "hp", String.valueOf(hp),
                "max", String.valueOf(maxHp),
                "owner", owner);
        feedback.sound(player, feedback.config().sounds().petCare());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFriendlyFire(EntityDamageByEntityEvent event) {
        if (!feedback.config().companions().protectOwnPets()) {
            return;
        }
        if (!(event.getDamager() instanceof Player player)) {
            return;
        }
        if (!feedback.canUse(player, ModuleId.COMPANIONS)) {
            return;
        }
        Entity victim = event.getEntity();
        boolean isOwn = (victim instanceof Tameable tame && tame.isTamed() && player.getUniqueId().equals(tame.getOwnerUniqueId()))
                || (victim instanceof AbstractHorse horse && horse.isTamed() && player.getUniqueId().equals(horse.getOwnerUniqueId()));
        if (isOwn) {
            event.setCancelled(true);
            feedback.actionbar(player, feedback.messages().petProtected);
        }
    }
}
