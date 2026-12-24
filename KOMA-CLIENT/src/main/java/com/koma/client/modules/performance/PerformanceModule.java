package com.koma.client.modules.performance;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;

public class PerformanceModule extends Module {

    public final Setting preset = addSetting(Setting.mode("preset", "Graphics Preset", "Applies real vanilla Minecraft video settings", "BALANCED", "LOW END", "BALANCED", "HIGH PERFORMANCE"));
    public final Setting showMemoryHud = addSetting(Setting.bool("showMemoryHud", "Memory HUD", "Display live JVM heap usage overlay", false));

    public PerformanceModule() {
        super("performance", "Performance Center", "Real Minecraft particle, render distance & JVM heap stats", ModuleCategory.PERFORMANCE, true, new HudPosition(8, 250));
    }

    public void applyPreset(String presetName) {
        preset.setMode(presetName);
        if (mc.gameSettings == null) return;
        if ("LOW END".equals(presetName)) {
            mc.gameSettings.particleSetting = 2; // Minimal
            mc.gameSettings.fancyGraphics = false;
            mc.gameSettings.clouds = 0;
            if (mc.gameSettings.renderDistanceChunks > 6) mc.gameSettings.renderDistanceChunks = 6;
        } else if ("BALANCED".equals(presetName)) {
            mc.gameSettings.particleSetting = 1; // Decreased
            mc.gameSettings.fancyGraphics = true;
            mc.gameSettings.clouds = 1;
            if (mc.gameSettings.renderDistanceChunks > 10) mc.gameSettings.renderDistanceChunks = 10;
        } else {
            mc.gameSettings.particleSetting = 0; // All
            mc.gameSettings.fancyGraphics = true;
            mc.gameSettings.clouds = 2;
        }
        mc.gameSettings.saveOptions();
    }

    @Override
    public int getWidth() {
        return 104;
    }

    @Override
    public int getHeight() {
        return 16;
    }

    @Override
    public boolean isHudElement() {
        return showMemoryHud.getBool();
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        if (!showMemoryHud.getBool() && !preview) return;
        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
        long maxMb = rt.maxMemory() / (1024L * 1024L);
        HudPosition pos = getPosition();
        RenderUtils.drawHudCard(0, 0, getWidth(), getHeight(), pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);
        RenderUtils.drawString("MEM " + usedMb + "/" + maxMb + "MB", 6, 4, pos.textColor, pos.drawShadow);
    }
}
