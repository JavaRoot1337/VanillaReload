package ru.javaroot.vanillareload.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import ru.javaroot.vanillareload.model.HornMelody;
import ru.javaroot.vanillareload.model.ModuleId;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class MainConfig {

    private final StorageSettings storage;
    private final int autosaveSeconds;
    private final Set<String> allowedWorlds;
    private final Set<String> disabledWorlds;
    private final Map<ModuleId, Boolean> modules;
    private final SpyglassSettings spyglass;
    private final HornSettings horns;
    private final BrushSettings brush;
    private final SnifferSettings sniffer;
    private final CopperSettings copper;
    private final CampfireSettings campfire;
    private final BellSettings bells;
    private final CompanionSettings companions;
    private final ForgottenMobSettings forgottenMobs;
    private final OceanSettings ocean;
    private final SoundSettings sounds;

    public MainConfig(FileConfiguration raw) {
        this.storage = StorageSettings.load(raw.getConfigurationSection("storage"));
        this.autosaveSeconds = clampInt(raw.getInt("autosave-seconds", 60), 10, 3600);
        this.allowedWorlds = normalizeSet(raw.getStringList("worlds.allowed"));
        this.disabledWorlds = normalizeSet(raw.getStringList("worlds.disabled"));
        this.modules = loadModules(raw.getConfigurationSection("modules"));
        this.spyglass = SpyglassSettings.load(raw.getConfigurationSection("spyglass"));
        this.horns = HornSettings.load(raw.getConfigurationSection("goat-horn"));
        this.brush = BrushSettings.load(raw.getConfigurationSection("brush"));
        this.sniffer = SnifferSettings.load(raw.getConfigurationSection("sniffer"));
        this.copper = CopperSettings.load(raw.getConfigurationSection("copper-tech"));
        this.campfire = CampfireSettings.load(raw.getConfigurationSection("campfire"));
        this.bells = BellSettings.load(raw.getConfigurationSection("bells-amethyst"));
        this.companions = CompanionSettings.load(raw.getConfigurationSection("companions"));
        this.forgottenMobs = ForgottenMobSettings.load(raw.getConfigurationSection("forgotten-mobs"));
        this.ocean = OceanSettings.load(raw.getConfigurationSection("ocean"));
        this.sounds = SoundSettings.load(raw.getConfigurationSection("sounds"));
    }

    public boolean isModuleEnabled(ModuleId id) {
        return modules.getOrDefault(id, true);
    }

    public void setModuleRuntime(ModuleId id, boolean enabled) {
        modules.put(id, enabled);
    }

    public boolean isWorldEnabled(String worldName) {
        if (worldName == null || worldName.isBlank()) {
            return true;
        }
        String key = worldName.toLowerCase(Locale.ROOT);
        if (disabledWorlds.contains(key)) {
            return false;
        }
        return allowedWorlds.isEmpty() || allowedWorlds.contains(key);
    }

    public StorageSettings storage() {
        return storage;
    }

    public int autosaveSeconds() {
        return autosaveSeconds;
    }

    public SpyglassSettings spyglass() {
        return spyglass;
    }

    public HornSettings horns() {
        return horns;
    }

    public BrushSettings brush() {
        return brush;
    }

    public SnifferSettings sniffer() {
        return sniffer;
    }

    public CopperSettings copper() {
        return copper;
    }

    public CampfireSettings campfire() {
        return campfire;
    }

    public BellSettings bells() {
        return bells;
    }

    public CompanionSettings companions() {
        return companions;
    }

    public ForgottenMobSettings forgottenMobs() {
        return forgottenMobs;
    }

    public OceanSettings ocean() {
        return ocean;
    }

    public SoundSettings sounds() {
        return sounds;
    }

    private static Map<ModuleId, Boolean> loadModules(ConfigurationSection section) {
        Map<ModuleId, Boolean> map = new EnumMap<>(ModuleId.class);
        for (ModuleId id : ModuleId.values()) {
            boolean enabled = section == null || section.getBoolean(id.key(), true);
            map.put(id, enabled);
        }
        return map;
    }

    private static Set<String> normalizeSet(List<String> list) {
        Set<String> set = new HashSet<>();
        for (String item : list) {
            if (item != null && !item.isBlank()) {
                set.add(item.trim().toLowerCase(Locale.ROOT));
            }
        }
        return Collections.unmodifiableSet(set);
    }

    static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    static double clampDouble(double value, double min, double max) {
        if (!Double.isFinite(value)) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }

    public record StorageSettings(
            String type,
            String sqliteFile,
            String host,
            int port,
            String database,
            String username,
            String password,
            String params,
            int poolSize,
            long maxLifetimeMs
    ) {
        static StorageSettings load(ConfigurationSection s) {
            if (s == null) {
                return new StorageSettings("sqlite", "vanillareload.db", "127.0.0.1", 3306, "vanillareload", "root", "", "useSSL=false&characterEncoding=utf8", 6, 1_800_000L);
            }
            ConfigurationSection mysql = s.getConfigurationSection("mysql");
            return new StorageSettings(
                    s.getString("type", "sqlite").trim().toLowerCase(Locale.ROOT),
                    s.getString("sqlite-file", "vanillareload.db"),
                    mysql != null ? mysql.getString("host", "127.0.0.1") : "127.0.0.1",
                    mysql != null ? clampInt(mysql.getInt("port", 3306), 1, 65535) : 3306,
                    mysql != null ? mysql.getString("database", "vanillareload") : "vanillareload",
                    mysql != null ? mysql.getString("username", "root") : "root",
                    mysql != null ? mysql.getString("password", "") : "",
                    mysql != null ? mysql.getString("params", "useSSL=false&characterEncoding=utf8") : "useSSL=false&characterEncoding=utf8",
                    mysql != null ? clampInt(mysql.getInt("pool-size", 6), 1, 32) : 6,
                    mysql != null ? Math.max(60_000L, mysql.getLong("max-lifetime-ms", 1_800_000L)) : 1_800_000L
            );
        }
    }

    public record SpyglassSettings(
            int scanRange,
            int pingRange,
            int pingDurationSec,
            int pingCooldownSec,
            int echoRange,
            int echoCooldownSec,
            boolean consumeEchoShard
    ) {
        static SpyglassSettings load(ConfigurationSection s) {
            if (s == null) {
                return new SpyglassSettings(48, 64, 8, 5, 28, 20, true);
            }
            return new SpyglassSettings(
                    clampInt(s.getInt("scan-range", 48), 8, 128),
                    clampInt(s.getInt("ping-range", 64), 16, 160),
                    clampInt(s.getInt("ping-duration-sec", 8), 2, 30),
                    clampInt(s.getInt("ping-cooldown-sec", 5), 1, 60),
                    clampInt(s.getInt("echo-range", 28), 8, 64),
                    clampInt(s.getInt("echo-cooldown-sec", 20), 5, 120),
                    s.getBoolean("consume-echo-shard", true)
            );
        }
    }

    public record HornSettings(int petRecallRadius, int allyRadius, int seekRadius, Map<HornMelody, Integer> cooldowns) {
        static HornSettings load(ConfigurationSection s) {
            Map<HornMelody, Integer> map = new EnumMap<>(HornMelody.class);
            ConfigurationSection cds = s != null ? s.getConfigurationSection("cooldowns") : null;
            for (HornMelody melody : HornMelody.values()) {
                int def = melody.defaultCooldownSec();
                int value = cds != null ? cds.getInt(melody.name().toLowerCase(Locale.ROOT), def) : def;
                map.put(melody, clampInt(value, 3, 600));
            }
            if (s == null) {
                return new HornSettings(48, 18, 40, Collections.unmodifiableMap(map));
            }
            return new HornSettings(
                    clampInt(s.getInt("pet-recall-radius", 48), 8, 128),
                    clampInt(s.getInt("ally-radius", 18), 4, 64),
                    clampInt(s.getInt("seek-radius", 40), 8, 96),
                    Collections.unmodifiableMap(map)
            );
        }

        public int cooldownFor(HornMelody melody) {
            return cooldowns.getOrDefault(melody, melody.defaultCooldownSec());
        }
    }

    public record BrushSettings(int strokesRequired, double lootChance, boolean trackPlacedBlocks) {
        static BrushSettings load(ConfigurationSection s) {
            if (s == null) {
                return new BrushSettings(3, 0.35, true);
            }
            return new BrushSettings(
                    clampInt(s.getInt("strokes-required", 3), 1, 10),
                    clampDouble(s.getDouble("loot-chance", 0.35), 0.0, 1.0),
                    s.getBoolean("track-placed-blocks", true)
            );
        }
    }

    public record SnifferSettings(double biomeBonusChance, double deepRareChance) {
        static SnifferSettings load(ConfigurationSection s) {
            if (s == null) {
                return new SnifferSettings(0.65, 0.20);
            }
            return new SnifferSettings(
                    clampDouble(s.getDouble("biome-bonus-chance", 0.65), 0.0, 1.0),
                    clampDouble(s.getDouble("deep-rare-chance", 0.20), 0.0, 1.0)
            );
        }
    }

    public record CopperSettings(int chargeDurationSec, int resonanceRadius, int antiPhantomRadius) {
        static CopperSettings load(ConfigurationSection s) {
            if (s == null) {
                return new CopperSettings(180, 8, 20);
            }
            return new CopperSettings(
                    clampInt(s.getInt("charge-duration-sec", 180), 15, 1800),
                    clampInt(s.getInt("resonance-radius", 8), 2, 24),
                    clampInt(s.getInt("anti-phantom-radius", 20), 6, 48)
            );
        }
    }

    public record CampfireSettings(int restRadius, int restDelayTicks, boolean cleanseOnSoul, boolean coloredSmoke) {
        static CampfireSettings load(ConfigurationSection s) {
            if (s == null) {
                return new CampfireSettings(6, 80, true, true);
            }
            return new CampfireSettings(
                    clampInt(s.getInt("rest-radius", 6), 2, 16),
                    clampInt(s.getInt("rest-delay-ticks", 80), 20, 400),
                    s.getBoolean("cleanse-on-soul", true),
                    s.getBoolean("colored-smoke", true)
            );
        }
    }

    public record BellSettings(int alertRadius, int glowSeconds, int cooldownSec) {
        static BellSettings load(ConfigurationSection s) {
            if (s == null) {
                return new BellSettings(40, 6, 12);
            }
            return new BellSettings(
                    clampInt(s.getInt("alert-radius", 40), 10, 96),
                    clampInt(s.getInt("glow-seconds", 6), 2, 30),
                    clampInt(s.getInt("cooldown-sec", 12), 2, 120)
            );
        }
    }

    public record CompanionSettings(boolean protectOwnPets, boolean villagerLeash, int villagerLeashCooldownSec) {
        static CompanionSettings load(ConfigurationSection s) {
            if (s == null) {
                return new CompanionSettings(true, true, 2);
            }
            return new CompanionSettings(
                    s.getBoolean("protect-own-pets", true),
                    s.getBoolean("villager-leash", true),
                    clampInt(s.getInt("villager-leash-cooldown-sec", 2), 0, 30)
            );
        }
    }

    public record ForgottenMobSettings(
            double rabbitFootLootBonus,
            double rabbitFootFallReduction,
            int membraneSlowFallSec,
            int batScoutRadius
    ) {
        static ForgottenMobSettings load(ConfigurationSection s) {
            if (s == null) {
                return new ForgottenMobSettings(0.15, 0.25, 5, 22);
            }
            return new ForgottenMobSettings(
                    clampDouble(s.getDouble("rabbit-foot-loot-bonus", 0.15), 0.0, 0.75),
                    clampDouble(s.getDouble("rabbit-foot-fall-reduction", 0.25), 0.0, 0.8),
                    clampInt(s.getInt("membrane-slow-fall-sec", 5), 2, 20),
                    clampInt(s.getInt("bat-scout-radius", 22), 8, 48)
            );
        }
    }

    public record OceanSettings(double bottleChance, double stormBonusMultiplier, int nautilusCooldownSec) {
        static OceanSettings load(ConfigurationSection s) {
            if (s == null) {
                return new OceanSettings(0.08, 1.5, 15);
            }
            return new OceanSettings(
                    clampDouble(s.getDouble("bottle-chance", 0.08), 0.0, 0.5),
                    clampDouble(s.getDouble("storm-bonus-multiplier", 1.5), 1.0, 4.0),
                    clampInt(s.getInt("nautilus-cooldown-sec", 15), 3, 120)
            );
        }
    }

    public record SoundSettings(
            String ping,
            String hornCast,
            String brushDone,
            String relicFound,
            String copperCharge,
            String bellAlert,
            String compassBind,
            String petCare,
            String membraneParachute,
            String guiClick,
            String toggleOn,
            String toggleOff,
            String error
    ) {
        static SoundSettings load(ConfigurationSection s) {
            if (s == null) {
                return new SoundSettings(
                        "BLOCK_NOTE_BLOCK_CHIME;0.8;1.6",
                        "ITEM_GOAT_HORN_SOUND_0;0.5;1.1",
                        "ITEM_BRUSH_BRUSHING_GENERIC;0.9;1.15",
                        "UI_TOAST_CHALLENGE_COMPLETE;0.65;1.25",
                        "BLOCK_TRIAL_SPAWNER_DETECT_PLAYER;0.75;1.4",
                        "BLOCK_BELL_RESONATE;0.9;1.0",
                        "BLOCK_AMETHYST_BLOCK_CHIME;0.9;1.35",
                        "ENTITY_CAT_PURREOW;0.6;1.2",
                        "ENTITY_PHANTOM_FLAP;0.7;1.3",
                        "UI_BUTTON_CLICK;0.55;1.2",
                        "ENTITY_EXPERIENCE_ORB_PICKUP;0.55;1.4",
                        "ENTITY_EXPERIENCE_ORB_PICKUP;0.45;0.75",
                        "ENTITY_VILLAGER_NO;0.7;1.0"
                );
            }
            return new SoundSettings(
                    s.getString("ping", "BLOCK_NOTE_BLOCK_CHIME;0.8;1.6"),
                    s.getString("horn-cast", "ITEM_GOAT_HORN_SOUND_0;0.5;1.1"),
                    s.getString("brush-done", "ITEM_BRUSH_BRUSHING_GENERIC;0.9;1.15"),
                    s.getString("relic-found", "UI_TOAST_CHALLENGE_COMPLETE;0.65;1.25"),
                    s.getString("copper-charge", "BLOCK_TRIAL_SPAWNER_DETECT_PLAYER;0.75;1.4"),
                    s.getString("bell-alert", "BLOCK_BELL_RESONATE;0.9;1.0"),
                    s.getString("compass-bind", "BLOCK_AMETHYST_BLOCK_CHIME;0.9;1.35"),
                    s.getString("pet-care", "ENTITY_CAT_PURREOW;0.6;1.2"),
                    s.getString("membrane-parachute", "ENTITY_PHANTOM_FLAP;0.7;1.3"),
                    s.getString("gui-click", "UI_BUTTON_CLICK;0.55;1.2"),
                    s.getString("toggle-on", "ENTITY_EXPERIENCE_ORB_PICKUP;0.55;1.4"),
                    s.getString("toggle-off", "ENTITY_EXPERIENCE_ORB_PICKUP;0.45;0.75"),
                    s.getString("error", "ENTITY_VILLAGER_NO;0.7;1.0")
            );
        }
    }
}
