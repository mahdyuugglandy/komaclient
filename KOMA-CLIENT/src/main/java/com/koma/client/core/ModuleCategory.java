package com.koma.client.core;

public enum ModuleCategory {
    COMBAT_HUD("Combat HUD", "FPS, CPS, Keystrokes, Ping & Combat overlays"),
    BEDWARS("BedWars", "Status, Resources, Teams, Quick Buy & Alerts"),
    PVP_VISUALS("PvP Visuals", "Crosshair, Animations, Hit Feedback & Names"),
    MOVEMENT_HUD("Movement HUD", "Coordinates, Direction, Biome & Key display"),
    PERFORMANCE("Performance", "Graphics presets, particles & memory stats"),
    COSMETICS("Cosmetics", "KOMA themes, accent colors & logo options"),
    HUD_EDITOR("HUD Editor", "Drag, resize and arrange in-game modules"),
    PROFILES("Profiles", "Switch, clone, import and export configs"),
    SETTINGS("Settings", "Keybinds, notifications and config storage");

    private final String displayName;
    private final String description;

    ModuleCategory(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
