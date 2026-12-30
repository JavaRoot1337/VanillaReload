package ru.javaroot.vanillareload.model;

import org.bukkit.Material;

import java.util.List;

public record MechanicCard(
        Material icon,
        String title,
        String howTo,
        String effect,
        List<String> details
) {
}
