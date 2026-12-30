package ru.javaroot.vanillareload.service;

import org.bukkit.entity.Player;
import ru.javaroot.vanillareload.config.MainConfig;
import ru.javaroot.vanillareload.config.Messages;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.platform.SoundPlayer;
import ru.javaroot.vanillareload.platform.TextFormatter;

public final class FeedbackService {

    private final PrefsService prefs;
    private volatile MainConfig config;
    private volatile Messages messages;

    public FeedbackService(PrefsService prefs, MainConfig config, Messages messages) {
        this.prefs = prefs;
        this.config = config;
        this.messages = messages;
    }

    public void update(MainConfig config, Messages messages) {
        this.config = config;
        this.messages = messages;
    }

    public boolean canUse(Player player, ModuleId module) {
        if (!config.isModuleEnabled(module)) {
            return false;
        }
        if (!config.isWorldEnabled(player.getWorld().getName())) {
            return false;
        }
        return prefs.isModuleEnabledFor(player.getUniqueId(), module);
    }

    public void actionbar(Player player, String template, String... pairs) {
        if (player == null || !player.isOnline()) {
            return;
        }
        if (!prefs.get(player.getUniqueId()).actionbar()) {
            return;
        }
        player.sendActionBar(TextFormatter.format(template, pairs));
    }

    public void sound(Player player, String spec) {
        if (player == null || !player.isOnline() || spec == null || spec.isBlank()) {
            return;
        }
        if (!prefs.get(player.getUniqueId()).sounds()) {
            return;
        }
        SoundPlayer.play(player, spec);
    }

    public void cooldown(Player player, int seconds) {
        actionbar(player, messages.cooldown, "seconds", String.valueOf(seconds));
        sound(player, config.sounds().error());
    }

    public MainConfig config() {
        return config;
    }

    public Messages messages() {
        return messages;
    }
}
