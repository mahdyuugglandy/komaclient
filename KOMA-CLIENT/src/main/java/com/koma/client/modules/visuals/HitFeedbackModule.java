package com.koma.client.modules.visuals;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.render.RenderUtils;
import com.koma.client.utils.MathUtils;
import net.minecraft.client.gui.ScaledResolution;

public class HitFeedbackModule extends Module {

    private final Setting hitColor = addSetting(Setting.color("hitColor", "Feedback Color", "Color flashed on valid hit", KomaConstants.COLOR_LIGHT_VIOLET));
    private final Setting showRing = addSetting(Setting.bool("showRing", "Hit Marker", "Draw subtle crosshair pulse on valid attack", true));
    private long lastHitAt = 0L;

    public HitFeedbackModule() {
        super("hit_feedback", "Hit Feedback", "Visual marker shown locally when landing a valid hit", ModuleCategory.PVP_VISUALS, true, null);
    }

    @Override
    public void onPlayerAttack(int entityId) {
        lastHitAt = System.currentTimeMillis();
    }

    @Override
    public int getWidth() {
        return 40;
    }

    @Override
    public int getHeight() {
        return 40;
    }

    @Override
    public boolean isHudElement() {
        return false;
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        if (!showRing.getBool()) return;
        long elapsed = System.currentTimeMillis() - lastHitAt;
        if (!preview && elapsed > 220L) return;

        float alpha = preview ? 0.85F : MathUtils.clamp(1.0F - (elapsed / 220.0F), 0.0F, 1.0F);
        ScaledResolution sr = new ScaledResolution(mc);
        float cx = sr.getScaledWidth() * 0.5F;
        float cy = sr.getScaledHeight() * 0.5F;
        float spread = preview ? 7.0F : 4.0F + (elapsed / 220.0F) * 5.0F;
        int col = MathUtils.applyAlpha(hitColor.getColor(), alpha);

        RenderUtils.drawRect(cx - spread - 2, cy - spread - 2, cx - spread, cy - spread, col);
        RenderUtils.drawRect(cx + spread, cy - spread - 2, cx + spread + 2, cy - spread, col);
        RenderUtils.drawRect(cx - spread - 2, cy + spread, cx - spread, cy + spread + 2, col);
        RenderUtils.drawRect(cx + spread, cy + spread, cx + spread + 2, cy + spread + 2, col);
    }
}
