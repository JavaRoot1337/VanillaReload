package ru.javaroot.vanillareload.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class PlayerPrefs {

    private boolean actionbar;
    private boolean sounds;
    private boolean pings;
    private final Set<ModuleId> disabledModules;
    private boolean dirty;

    public PlayerPrefs() {
        this(true, true, true, Set.of());
    }

    public PlayerPrefs(boolean actionbar, boolean sounds, boolean pings, Set<ModuleId> disabledModules) {
        this.actionbar = actionbar;
        this.sounds = sounds;
        this.pings = pings;
        this.disabledModules = new HashSet<>(disabledModules);
        this.dirty = false;
    }

    public synchronized boolean actionbar() {
        return actionbar;
    }

    public synchronized boolean toggleActionbar() {
        this.actionbar = !this.actionbar;
        this.dirty = true;
        return this.actionbar;
    }

    public synchronized boolean sounds() {
        return sounds;
    }

    public synchronized boolean toggleSounds() {
        this.sounds = !this.sounds;
        this.dirty = true;
        return this.sounds;
    }

    public synchronized boolean pings() {
        return pings;
    }

    public synchronized boolean togglePings() {
        this.pings = !this.pings;
        this.dirty = true;
        return this.pings;
    }

    public synchronized boolean isModuleEnabled(ModuleId module) {
        return !disabledModules.contains(module);
    }

    public synchronized boolean toggleModule(ModuleId module) {
        boolean nowEnabled;
        if (disabledModules.contains(module)) {
            disabledModules.remove(module);
            nowEnabled = true;
        } else {
            disabledModules.add(module);
            nowEnabled = false;
        }
        this.dirty = true;
        return nowEnabled;
    }

    public synchronized boolean isDirty() {
        return dirty;
    }

    public synchronized void markClean() {
        this.dirty = false;
    }

    public synchronized Snapshot snapshot() {
        return new Snapshot(actionbar, sounds, pings, Collections.unmodifiableSet(new HashSet<>(disabledModules)));
    }

    public record Snapshot(boolean actionbar, boolean sounds, boolean pings, Set<ModuleId> disabledModules) {
    }
}
