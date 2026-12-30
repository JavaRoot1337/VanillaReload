package ru.javaroot.vanillareload.hook;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.service.FeedbackService;

public final class PapiHook extends PlaceholderExpansion {

    private final String version;
    private final FeedbackService feedback;

    public PapiHook(String version, FeedbackService feedback) {
        this.version = version;
        this.feedback = feedback;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "vanillareload";
    }

    @Override
    public @NotNull String getAuthor() {
        return "JavaRoot";
    }

    @Override
    public @NotNull String getVersion() {
        return version;
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        if (params.equalsIgnoreCase("modules_enabled")) {
            int count = 0;
            for (ModuleId id : ModuleId.values()) {
                if (feedback.config().isModuleEnabled(id)) {
                    count++;
                }
            }
            return String.valueOf(count);
        }
        if (params.toLowerCase().startsWith("module_")) {
            ModuleId id = ModuleId.byKey(params.substring(7));
            if (id != null) {
                return feedback.config().isModuleEnabled(id) ? "on" : "off";
            }
        }
        return null;
    }
}
