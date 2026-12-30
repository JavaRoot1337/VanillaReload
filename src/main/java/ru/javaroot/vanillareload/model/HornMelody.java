package ru.javaroot.vanillareload.model;

import java.util.Locale;

public enum HornMelody {
    PONDER("ponder_goat_horn", "Зов стаи", 25),
    SING("sing_goat_horn", "Гимн бодрости", 35),
    SEEK("seek_goat_horn", "Эхо охотника", 20),
    FEEL("feel_goat_horn", "Дыхание покоя", 40),
    ADMIRE("admire_goat_horn", "Маяк сбора", 30),
    CALL("call_goat_horn", "Штормовой рывок", 30),
    YEARN("yearn_goat_horn", "Шёпот рудника", 22),
    DREAM("dream_goat_horn", "Песнь колыбели", 45);

    private final String instrumentKey;
    private final String title;
    private final int defaultCooldownSec;

    HornMelody(String instrumentKey, String title, int defaultCooldownSec) {
        this.instrumentKey = instrumentKey;
        this.title = title;
        this.defaultCooldownSec = defaultCooldownSec;
    }

    public String instrumentKey() {
        return instrumentKey;
    }

    public String title() {
        return title;
    }

    public int defaultCooldownSec() {
        return defaultCooldownSec;
    }

    public static HornMelody fromInstrumentKey(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String key = raw.trim().toLowerCase(Locale.ROOT);
        if (key.startsWith("minecraft:")) {
            key = key.substring("minecraft:".length());
        }
        for (HornMelody melody : values()) {
            if (melody.instrumentKey.equals(key)) {
                return melody;
            }
        }
        return null;
    }
}
