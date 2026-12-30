package ru.javaroot.vanillareload;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import ru.javaroot.vanillareload.command.ReloadCommand;
import ru.javaroot.vanillareload.config.ConfigMigrator;
import ru.javaroot.vanillareload.config.MainConfig;
import ru.javaroot.vanillareload.config.Messages;
import ru.javaroot.vanillareload.hook.PapiHook;
import ru.javaroot.vanillareload.list.BellAmethystList;
import ru.javaroot.vanillareload.list.BrushList;
import ru.javaroot.vanillareload.list.CampfireList;
import ru.javaroot.vanillareload.list.CompanionList;
import ru.javaroot.vanillareload.list.CopperList;
import ru.javaroot.vanillareload.list.DecorList;
import ru.javaroot.vanillareload.list.ForgottenMobList;
import ru.javaroot.vanillareload.list.GoatHornList;
import ru.javaroot.vanillareload.list.MenuList;
import ru.javaroot.vanillareload.list.OceanList;
import ru.javaroot.vanillareload.list.SessionList;
import ru.javaroot.vanillareload.list.SnifferList;
import ru.javaroot.vanillareload.list.SpyglassList;
import ru.javaroot.vanillareload.model.PlayerPrefs;
import ru.javaroot.vanillareload.platform.TaskRunner;
import ru.javaroot.vanillareload.service.BrushService;
import ru.javaroot.vanillareload.service.CampfireService;
import ru.javaroot.vanillareload.service.CodexCatalog;
import ru.javaroot.vanillareload.service.CooldownService;
import ru.javaroot.vanillareload.service.CopperService;
import ru.javaroot.vanillareload.service.FeedbackService;
import ru.javaroot.vanillareload.service.PingService;
import ru.javaroot.vanillareload.service.PlacedBlockService;
import ru.javaroot.vanillareload.service.PrefsService;
import ru.javaroot.vanillareload.storage.DataStorage;
import ru.javaroot.vanillareload.storage.StorageBootstrap;

import java.util.List;
import java.util.UUID;

public final class VanillaReload extends JavaPlugin {

    private TaskRunner tasks;
    private ConfigMigrator migrator;
    private DataStorage storage;
    private PrefsService prefs;
    private CooldownService cooldowns;
    private FeedbackService feedback;
    private PlacedBlockService placedBlocks;
    private PingService pings;
    private CopperService copper;
    private CampfireService campfires;
    private SpyglassList spyglassList;
    private CopperList copperList;
    private CampfireList campfireList;
    private ForgottenMobList forgottenMobList;
    private PapiHook papiHook;

    @Override
    public void onEnable() {
        this.tasks = new TaskRunner(this);
        this.migrator = new ConfigMigrator(getLogger());
        YamlConfiguration rawConfig = migrator.loadAndMigrate(this, "config.yml");
        YamlConfiguration rawMessages = migrator.loadAndMigrate(this, "message.yml");
        MainConfig config = new MainConfig(rawConfig);
        Messages messages = new Messages(rawMessages);

        this.storage = StorageBootstrap.create(getDataFolder(), config.storage(), getLogger());
        this.prefs = new PrefsService();
        this.cooldowns = new CooldownService(System::currentTimeMillis);
        this.feedback = new FeedbackService(prefs, config, messages);
        this.placedBlocks = new PlacedBlockService(storage, tasks);
        this.pings = new PingService(tasks, prefs, feedback);
        BrushService brushService = new BrushService();
        this.copper = new CopperService(System::currentTimeMillis);
        this.campfires = new CampfireService();
        CodexCatalog catalog = new CodexCatalog();

        this.spyglassList = new SpyglassList(feedback, cooldowns, pings);
        this.copperList = new CopperList(copper, feedback);
        this.campfireList = new CampfireList(campfires, feedback, cooldowns, tasks);
        this.forgottenMobList = new ForgottenMobList(feedback, cooldowns);
        DecorList decorList = new DecorList(feedback);

        PluginManager manager = getServer().getPluginManager();
        manager.registerEvents(spyglassList, this);
        manager.registerEvents(new GoatHornList(feedback, cooldowns, tasks), this);
        manager.registerEvents(new BrushList(brushService, placedBlocks, feedback, cooldowns), this);
        manager.registerEvents(new SnifferList(feedback), this);
        manager.registerEvents(copperList, this);
        manager.registerEvents(campfireList, this);
        manager.registerEvents(new BellAmethystList(this, feedback, cooldowns), this);
        manager.registerEvents(decorList, this);
        manager.registerEvents(new CompanionList(feedback, cooldowns), this);
        manager.registerEvents(forgottenMobList, this);
        manager.registerEvents(new OceanList(feedback, cooldowns), this);
        manager.registerEvents(new SessionList(tasks, storage, prefs, cooldowns, decorList), this);
        manager.registerEvents(new MenuList(), this);

        ReloadCommand command = new ReloadCommand(feedback, prefs, catalog, this::reloadConfigs);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event ->
                event.registrar().register(command.build("vr").build(), "Кодекс и управление VanillaReload", List.of("vanillareload"))
        );

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            this.papiHook = new PapiHook(getPluginMeta().getVersion(), feedback);
            this.papiHook.register();
        }

        tasks.runAsyncTimer(this::tickPlayers, 1L, 1L);
        tasks.runAsyncTimer(campfireList::tickSmoke, 3L, 3L);
        tasks.runAsyncTimer(this::flushAndPrune, config.autosaveSeconds(), config.autosaveSeconds());
    }

    @Override
    public void onDisable() {
        if (papiHook != null) {
            papiHook.unregister();
        }
        if (pings != null) {
            pings.cleanupAll();
        }
        if (tasks != null) {
            tasks.cancelAll();
        }
        if (prefs != null && storage != null) {
            flushDirtyPrefs();
            storage.close();
        }
        if (placedBlocks != null) {
            placedBlocks.clear();
        }
        if (copper != null) {
            copper.clear();
        }
        if (campfires != null) {
            campfires.clear();
        }
        if (cooldowns != null) {
            cooldowns.clear();
        }
    }

    private void reloadConfigs() {
        YamlConfiguration rawConfig = migrator.loadAndMigrate(this, "config.yml");
        YamlConfiguration rawMessages = migrator.loadAndMigrate(this, "message.yml");
        feedback.update(new MainConfig(rawConfig), new Messages(rawMessages));
    }

    private void tickPlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            tasks.runAtEntity(player, () -> {
                if (!player.isOnline()) {
                    return;
                }
                spyglassList.tickScanner(player);
                campfireList.tickRest(player);
                copperList.tickAntiPhantom(player);
                forgottenMobList.tickTurtleHelmet(player);
            });
        }
    }

    private void flushAndPrune() {
        flushDirtyPrefs();
        cooldowns.prune();
        copper.prune();
    }

    private void flushDirtyPrefs() {
        for (UUID id : prefs.loadedIds()) {
            PlayerPrefs entry = prefs.get(id);
            if (entry.isDirty()) {
                storage.savePrefs(id, entry.snapshot());
                entry.markClean();
            }
        }
    }
}
