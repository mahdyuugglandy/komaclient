package com.koma.client.hud;

import com.koma.client.core.Module;
import com.koma.client.core.ModuleManager;

public final class HudLayoutPreset {

    private HudLayoutPreset() {
    }

    public static void applyPreset(String presetName, ModuleManager manager) {
        if ("KOMA Minimal".equalsIgnoreCase(presetName)) {
            setPos(manager, "fps", 8, 8, 0.95F, true);
            setPos(manager, "cps", 8, 28, 0.95F, true);
            setPos(manager, "ping", 8, 48, 0.95F, true);
            setPos(manager, "keystrokes", 320, 8, 0.9F, false);
            setPos(manager, "coords", 8, 70, 0.9F, false);
            setPos(manager, "armor", 360, 180, 0.95F, false);
            setPos(manager, "potions", 8, 120, 0.9F, false);
            setPos(manager, "bw_status", 8, 100, 0.9F, false);
            setPos(manager, "bw_resources", 8, 160, 0.9F, false);
            setPos(manager, "bw_teams", 360, 80, 0.9F, false);
            return;
        }
        if ("KOMA BedWars".equalsIgnoreCase(presetName)) {
            setPos(manager, "fps", 8, 8, 0.95F, true);
            setPos(manager, "ping", 68, 8, 0.95F, true);
            setPos(manager, "bw_status", 8, 30, 1.0F, true);
            setPos(manager, "bw_resources", 8, 88, 1.0F, true);
            setPos(manager, "bw_teams", 365, 8, 0.95F, true);
            setPos(manager, "cps", 8, 146, 0.95F, true);
            setPos(manager, "combo", 8, 168, 0.95F, true);
            setPos(manager, "keystrokes", 370, 120, 0.9F, true);
            setPos(manager, "armor", 385, 195, 0.95F, true);
            setPos(manager, "potions", 8, 192, 0.9F, true);
            return;
        }
        // Default: KOMA PvP
        setPos(manager, "fps", 8, 8, 1.0F, true);
        setPos(manager, "ping", 8, 28, 1.0F, true);
        setPos(manager, "cps", 8, 48, 1.0F, true);
        setPos(manager, "combo", 8, 68, 1.0F, true);
        setPos(manager, "coords", 8, 90, 0.95F, true);
        setPos(manager, "keystrokes", 375, 8, 0.95F, true);
        setPos(manager, "target_hud", 180, 175, 1.0F, true);
        setPos(manager, "armor", 380, 160, 1.0F, true);
        setPos(manager, "potions", 8, 140, 0.95F, true);
    }

    private static void setPos(ModuleManager manager, String id, float x, float y, float scale, boolean enabled) {
        Module module = manager.getById(id);
        if (module != null) {
            module.getPosition().x = x;
            module.getPosition().y = y;
            module.getPosition().scale = scale;
            module.setEnabled(enabled, false);
        }
    }
}
