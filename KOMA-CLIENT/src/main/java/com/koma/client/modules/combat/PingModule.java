package com.koma.client.modules.combat;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;
import net.minecraft.client.network.NetworkPlayerInfo;

public class PingModule extends Module {

    private final Setting showQuality = addSetting(Setting.bool("showQuality", "Show Quality Bars", "Display connection quality indicator", true));

    public PingModule() {
        super("ping", "Ping Display", "Real server connection latency from NetHandlerPlayClient", ModuleCategory.COMBAT_HUD, true, new HudPosition(8, 28));
    }

    @Override
    public int getWidth() {
        return showQuality.getBool() ? 82 : 64;
    }

    @Override
    public int getHeight() {
        return 16;
    }

    private int readRealPing() {
        if (mc.isSingleplayer()) {
            return 0;
        }
        if (mc.getNetHandler() == null || mc.thePlayer == null) {
            return -1;
        }
        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
        if (info == null) {
            return -1;
        }
        return info.getResponseTime();
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        int ping = preview ? 42 : readRealPing();
        String label;
        int color = KomaConstants.COLOR_SUCCESS;

        if (mc.isSingleplayer() && !preview) {
            label = "LOCAL";
            color = KomaConstants.COLOR_LIGHT_VIOLET;
        } else if (ping < 0) {
            label = "OFFLINE";
            color = KomaConstants.COLOR_DANGER;
        } else {
            label = ping + " ms";
            if (ping > 160) color = KomaConstants.COLOR_DANGER;
            else if (ping > 90) color = KomaConstants.COLOR_WARNING;
        }

        HudPosition pos = getPosition();
        RenderUtils.drawHudCard(0, 0, getWidth(), getHeight(), pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);
        RenderUtils.drawString(label, 6, 4, pos.textColor, pos.drawShadow);

        if (showQuality.getBool()) {
            int bars = ping < 0 ? 0 : (ping < 50 ? 4 : ping < 100 ? 3 : ping < 160 ? 2 : 1);
            float bx = getWidth() - 22;
            for (int i = 0; i < 4; i++) {
                float bh = 3 + i * 2;
                int bc = i < bars ? color : 0x44A69BB5;
                RenderUtils.drawRect(bx + i * 4, 12 - bh, bx + i * 4 + 2.5F, 12, bc);
            }
        }
    }
}
