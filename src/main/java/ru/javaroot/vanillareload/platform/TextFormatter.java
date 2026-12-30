package ru.javaroot.vanillareload.platform;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TextFormatter {

    private static final Pattern HEX_PATTERN = Pattern.compile("&?#([A-Fa-f0-9]{6})");
    private static final Pattern BARE_HEX_PATTERN = Pattern.compile("&([A-Fa-f0-9]{6})(?![A-Fa-f0-9])");
    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private TextFormatter() {
    }

    public static String normalizeHex(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String withHash = HEX_PATTERN.matcher(raw).replaceAll("&#$1");
        Matcher matcher = BARE_HEX_PATTERN.matcher(withHash);
        StringBuilder out = new StringBuilder(withHash.length());
        while (matcher.find()) {
            matcher.appendReplacement(out, "&#" + matcher.group(1));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    public static String applyPlaceholders(String raw, Map<String, String> placeholders) {
        if (raw == null || raw.isEmpty() || placeholders == null || placeholders.isEmpty()) {
            return raw == null ? "" : raw;
        }
        String result = raw;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            String key = "%" + entry.getKey() + "%";
            String value = entry.getValue() == null ? "" : entry.getValue();
            if (result.contains(key)) {
                result = result.replace(key, value);
            }
        }
        return result;
    }

    public static Component format(String raw) {
        if (raw == null || raw.isEmpty()) {
            return Component.empty();
        }
        return SERIALIZER.deserialize(normalizeHex(raw));
    }

    public static Component format(String raw, Map<String, String> placeholders) {
        return format(applyPlaceholders(raw, placeholders));
    }

    public static Component format(String raw, String... pairs) {
        if (raw == null || raw.isEmpty()) {
            return Component.empty();
        }
        String result = raw;
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            String value = pairs[i + 1] == null ? "" : pairs[i + 1];
            result = result.replace("%" + pairs[i] + "%", value);
        }
        return format(result);
    }

    public static Component itemText(String raw) {
        return format(raw).decoration(TextDecoration.ITALIC, false);
    }

    public static Component itemText(String raw, Map<String, String> placeholders) {
        return format(raw, placeholders).decoration(TextDecoration.ITALIC, false);
    }

    public static List<Component> itemLore(List<String> lines, Map<String, String> placeholders) {
        List<Component> result = new ArrayList<>(lines.size());
        for (String line : lines) {
            result.add(itemText(line, placeholders));
        }
        return result;
    }

    public static List<Component> itemLore(List<String> lines) {
        List<Component> result = new ArrayList<>(lines.size());
        for (String line : lines) {
            result.add(itemText(line));
        }
        return result;
    }

    public static String progressBar(double current, double target, int width,
                                     String fillChar, String emptyChar,
                                     String fillColor, String emptyColor) {
        if (width <= 0) {
            return "";
        }
        double ratio = target <= 0.0 ? 1.0 : Math.min(1.0, Math.max(0.0, current / target));
        int filled = (int) Math.round(ratio * width);
        StringBuilder builder = new StringBuilder(width * 8);
        if (filled > 0) {
            builder.append(fillColor);
            for (int i = 0; i < filled; i++) {
                builder.append(fillChar);
            }
        }
        if (filled < width) {
            builder.append(emptyColor);
            for (int i = filled; i < width; i++) {
                builder.append(emptyChar);
            }
        }
        return builder.toString();
    }

    public static String stripColors(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        return normalizeHex(raw).replaceAll("&#[A-Fa-f0-9]{6}", "").replaceAll("&[0-9A-FK-ORa-fk-or]", "");
    }
}
