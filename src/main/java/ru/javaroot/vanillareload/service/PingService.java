package ru.javaroot.vanillareload.service;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Player;
import ru.javaroot.vanillareload.platform.DirectionMath;
import ru.javaroot.vanillareload.platform.TaskRunner;
import ru.javaroot.vanillareload.platform.TextFormatter;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class PingService {

    private final Set<TextDisplay> activeDisplays = ConcurrentHashMap.newKeySet();
    private final TaskRunner tasks;
    private final PrefsService prefs;
    private final FeedbackService feedback;

    public PingService(TaskRunner tasks, PrefsService prefs, FeedbackService feedback) {
        this.tasks = tasks;
        this.prefs = prefs;
        this.feedback = feedback;
    }

    public void spawnPing(Player sender, Location target, String label, int durationSeconds) {
        Location displayLoc = target.clone().add(0.0, 1.4, 0.0);
        tasks.runAtLocation(displayLoc, () -> {
            if (displayLoc.getWorld() == null) {
                return;
            }
            TextDisplay display = displayLoc.getWorld().spawn(displayLoc, TextDisplay.class, entity -> {
                entity.setBillboard(Display.Billboard.CENTER);
                entity.setBackgroundColor(Color.fromARGB(130, 16, 22, 32));
                entity.setShadowed(true);
                entity.setSeeThrough(true);
                entity.setPersistent(false);
                int dist = DirectionMath.distance(
                        sender.getLocation().getX(), sender.getLocation().getY(), sender.getLocation().getZ(),
                        target.getX(), target.getY(), target.getZ()
                );
                entity.text(TextFormatter.format(
                        feedback.messages().pingTag,
                        "target", label,
                        "dist", String.valueOf(dist)
                ));
            });
            activeDisplays.add(display);
            displayLoc.getWorld().spawnParticle(Particle.END_ROD, displayLoc, 16, 0.25, 0.35, 0.25, 0.03);
            for (Entity nearby : displayLoc.getWorld().getNearbyEntities(displayLoc, 64.0, 64.0, 64.0)) {
                if (nearby instanceof Player viewer && !viewer.equals(sender) && prefs.get(viewer.getUniqueId()).pings()) {
                    int dist = DirectionMath.distance(
                            viewer.getLocation().getX(), viewer.getLocation().getY(), viewer.getLocation().getZ(),
                            target.getX(), target.getY(), target.getZ()
                    );
                    feedback.actionbar(
                            viewer,
                            feedback.messages().pingSent,
                            "target", label,
                            "dist", String.valueOf(dist)
                    );
                    feedback.sound(viewer, feedback.config().sounds().ping());
                }
            }
            tasks.runAtLocationLater(displayLoc, () -> removeDisplay(display), durationSeconds * 20L);
        });
    }

    public void cleanupAll() {
        for (TextDisplay display : activeDisplays) {
            if (display.isValid()) {
                tasks.runAtEntity(display, display::remove);
            }
        }
        activeDisplays.clear();
    }

    private void removeDisplay(TextDisplay display) {
        activeDisplays.remove(display);
        if (display.isValid()) {
            display.remove();
        }
    }
}
