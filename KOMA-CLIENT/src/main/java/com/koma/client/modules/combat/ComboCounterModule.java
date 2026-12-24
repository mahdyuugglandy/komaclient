package com.koma.client.modules.combat;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;

public class ComboCounterModule extends Module {

    private final Setting resetSeconds = addSetting(Setting.number("resetSeconds", "Reset Timeout (s)", "Seconds before combo resets", 2.5, 1.0, 5.0, 0.5));

    private int combo = 0;
    private int lastTargetId = -1;
    private long lastHitTime = 0L;

    public ComboCounterModule() {
        super("combo", "Combo Counter", "Counts consecutive valid player hits with auto reset", ModuleCategory.COMBAT_HUD, true, new HudPosition(8, 68));
    }

    @Override
    public int getWidth() {
        return 76;
    }

    @Override
    public int getHeight() {
        return 16;
    }

    @Override
    public void onPlayerAttack(int entityId) {
        long now = System.currentTimeMillis();
        if (entityId != lastTargetId || now - lastHitTime > (long) (resetSeconds.getNumber() * 1000.0D)) {
            combo = 1;
        } else {
            combo++;
        }
        lastTargetId = entityId;
        lastHitTime = now;
    }

    @Override
    public void onTick() {
        if (combo > 0 && System.currentTimeMillis() - lastHitTime > (long) (resetSeconds.getNumber() * 1000.0D)) {
            combo = 0;
            lastTargetId = -1;
        }
    }

    public int getCombo() {
        return combo;
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        int val = preview ? 5 : combo;
        HudPosition pos = getPosition();
        RenderUtils.drawHudCard(0, 0, getWidth(), getHeight(), pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);
        String text = val > 0 ? (val + " HIT COMBO") : "0 COMBO";
        RenderUtils.drawString(text, 6, 4, val >= 3 ? KomaConstants.COLOR_LIGHT_VIOLET : pos.textColor, pos.drawShadow);
    }
}
