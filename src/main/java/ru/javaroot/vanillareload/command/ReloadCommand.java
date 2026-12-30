package ru.javaroot.vanillareload.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.javaroot.vanillareload.gui.CodexMenu;
import ru.javaroot.vanillareload.gui.SettingsMenu;
import ru.javaroot.vanillareload.model.ModuleId;
import ru.javaroot.vanillareload.platform.TextFormatter;
import ru.javaroot.vanillareload.service.CodexCatalog;
import ru.javaroot.vanillareload.service.FeedbackService;
import ru.javaroot.vanillareload.service.PrefsService;

import java.util.Locale;

public final class ReloadCommand {

    private final FeedbackService feedback;
    private final PrefsService prefs;
    private final CodexCatalog catalog;
    private final Runnable reloadAction;

    public ReloadCommand(
            FeedbackService feedback,
            PrefsService prefs,
            CodexCatalog catalog,
            Runnable reloadAction
    ) {
        this.feedback = feedback;
        this.prefs = prefs;
        this.catalog = catalog;
        this.reloadAction = reloadAction;
    }

    public LiteralArgumentBuilder<CommandSourceStack> build(String name) {
        return Commands.literal(name)
                .requires(source -> source.getSender().hasPermission("vanillareload.use"))
                .executes(ctx -> openCodex(ctx.getSource().getSender()))
                .then(Commands.literal("settings")
                        .executes(ctx -> openSettings(ctx.getSource().getSender())))
                .then(Commands.literal("toggle")
                        .then(Commands.argument("setting", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    for (String option : new String[]{"actionbar", "sounds", "pings"}) {
                                        if (option.startsWith(builder.getRemaining().toLowerCase(Locale.ROOT))) {
                                            builder.suggest(option);
                                        }
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> toggleSetting(
                                        ctx.getSource().getSender(),
                                        StringArgumentType.getString(ctx, "setting")
                                ))))
                .then(Commands.literal("reload")
                        .requires(source -> source.getSender().hasPermission("vanillareload.admin"))
                        .executes(ctx -> reload(ctx.getSource().getSender())))
                .then(Commands.literal("module")
                        .requires(source -> source.getSender().hasPermission("vanillareload.admin"))
                        .then(Commands.argument("id", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    String rem = builder.getRemaining().toLowerCase(Locale.ROOT);
                                    for (ModuleId id : ModuleId.values()) {
                                        if (id.key().startsWith(rem)) {
                                            builder.suggest(id.key());
                                        }
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> toggleModule(
                                        ctx.getSource().getSender(),
                                        StringArgumentType.getString(ctx, "id")
                                ))));
    }

    private int openCodex(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(TextFormatter.format(feedback.messages().onlyPlayers));
            return Command.SINGLE_SUCCESS;
        }
        player.openInventory(new CodexMenu(player, feedback, prefs, catalog).getInventory());
        feedback.sound(player, feedback.config().sounds().guiClick());
        return Command.SINGLE_SUCCESS;
    }

    private int openSettings(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(TextFormatter.format(feedback.messages().onlyPlayers));
            return Command.SINGLE_SUCCESS;
        }
        player.openInventory(new SettingsMenu(player, feedback, prefs, catalog).getInventory());
        feedback.sound(player, feedback.config().sounds().guiClick());
        return Command.SINGLE_SUCCESS;
    }

    private int toggleSetting(CommandSender sender, String key) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(TextFormatter.format(feedback.messages().onlyPlayers));
            return Command.SINGLE_SUCCESS;
        }
        var current = prefs.get(player.getUniqueId());
        boolean next = switch (key.toLowerCase(Locale.ROOT)) {
            case "actionbar" -> current.toggleActionbar();
            case "sounds" -> current.toggleSounds();
            case "pings" -> current.togglePings();
            default -> false;
        };
        String state = next ? "&#6DD17AВКЛ" : "&7ВЫКЛ";
        sender.sendMessage(TextFormatter.format(feedback.messages().prefToggled, "setting", key, "state", state));
        feedback.sound(player, next ? feedback.config().sounds().toggleOn() : feedback.config().sounds().toggleOff());
        return Command.SINGLE_SUCCESS;
    }

    private int toggleModule(CommandSender sender, String rawId) {
        ModuleId id = ModuleId.byKey(rawId);
        if (id == null) {
            sender.sendMessage(TextFormatter.format(feedback.messages().moduleNotFound, "module", rawId));
            return Command.SINGLE_SUCCESS;
        }
        boolean next = !feedback.config().isModuleEnabled(id);
        feedback.config().setModuleRuntime(id, next);
        String state = next ? "&#6DD17AВКЛ" : "&#E06C75ВЫКЛ";
        sender.sendMessage(TextFormatter.format(feedback.messages().moduleToggled, "module", id.key(), "state", state));
        return Command.SINGLE_SUCCESS;
    }

    private int reload(CommandSender sender) {
        long start = System.currentTimeMillis();
        reloadAction.run();
        long elapsed = System.currentTimeMillis() - start;
        sender.sendMessage(TextFormatter.format(feedback.messages().reloaded, "ms", String.valueOf(elapsed)));
        return Command.SINGLE_SUCCESS;
    }
}
