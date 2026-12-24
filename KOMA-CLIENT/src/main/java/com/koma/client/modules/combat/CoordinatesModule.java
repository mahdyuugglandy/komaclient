package com.koma.client.modules.combat;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;

public class CoordinatesModule extends Module {

    private final Setting showDirection = addSetting(Setting.bool("showDirection", "Show Direction", "Display cardinal facing direction", true));
    private final Setting showBiome = addSetting(Setting.bool("showBiome", "Show Biome", "Display current biome name", true));

    public CoordinatesModule() {
        super("coords", "Coordinates HUD", "X, Y, Z coordinates, facing direction & biome", ModuleCategory.MOVEMENT_HUD, true, new HudPosition(8, 90));
    }

    @Override
    public int getWidth() {
        return 104;
    }

    @Override
    public int getHeight() {
        int lines = 3;
        if (showDirection.getBool()) lines++;
        if (showBiome.getBool()) lines++;
        return lines * 10 + 6;
    }

    private String getDirection() {
        if (mc.thePlayer == null) return "N";
        int dir = MathHelper.floor_double((double) (mc.thePlayer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        switch (dir) {
            case 0: return "South (+Z)";
            case 1: return "West (-X)";
            case 2: return "North (-Z)";
            default: return "East (+X)";
        }
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        int x = preview ? 125 : (mc.thePlayer != null ? MathHelper.floor_double(mc.thePlayer.posX) : 0);
        int y = preview ? 72 : (mc.thePlayer != null ? MathHelper.floor_double(mc.thePlayer.posY) : 0);
        int z = preview ? -348 : (mc.thePlayer != null ? MathHelper.floor_double(mc.thePlayer.posZ) : 0);
        String biomeName = "Plains";
        if (!preview && mc.theWorld != null && mc.thePlayer != null) {
            BiomeGenBase biome = mc.theWorld.getBiomeGenForCoords(new BlockPos(x, y, z));
            biomeName = biome != null ? biome.biomeName : "Unknown";
        }

        HudPosition pos = getPosition();
        RenderUtils.drawHudCard(0, 0, getWidth(), getHeight(), pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);
        float ly = 4;
        RenderUtils.drawString("X: " + x, 6, ly, pos.textColor, pos.drawShadow); ly += 10;
        RenderUtils.drawString("Y: " + y, 6, ly, pos.textColor, pos.drawShadow); ly += 10;
        RenderUtils.drawString("Z: " + z, 6, ly, pos.textColor, pos.drawShadow); ly += 10;
        if (showDirection.getBool()) {
            RenderUtils.drawString("Dir: " + (preview ? "North (-Z)" : getDirection()), 6, ly, KomaConstants.COLOR_LIGHT_VIOLET, false);
            ly += 10;
        }
        if (showBiome.getBool()) {
            RenderUtils.drawString("Biome: " + biomeName, 6, ly, KomaConstants.COLOR_MUTED, false);
        }
    }
}
