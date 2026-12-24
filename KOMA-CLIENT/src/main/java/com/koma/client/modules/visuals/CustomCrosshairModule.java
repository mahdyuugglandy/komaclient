package com.koma.client.modules.visuals;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.render.RenderUtils;
import com.koma.client.utils.MathUtils;
import net.minecraft.client.gui.ScaledResolution;

public class CustomCrosshairModule extends Module {

    public final Setting shape = addSetting(Setting.mode("shape", "Shape", "Crosshair geometry", "Cross", "Cross", "Dot", "Circle", "Box"));
    public final Setting size = addSetting(Setting.number("size", "Size", "Arm length or radius", 6, 2, 16, 1));
    public final Setting thickness = addSetting(Setting.number("thickness", "Thickness", "Line thickness in pixels", 1.5, 1, 4, 0.5));
    public final Setting gap = addSetting(Setting.number("gap", "Gap", "Space from center point", 3, 0, 10, 1));
    public final Setting opacity = addSetting(Setting.number("opacity", "Opacity", "Crosshair opacity", 1.0, 0.2, 1.0, 0.05));
    public final Setting color = addSetting(Setting.color("color", "Color", "Primary crosshair color", KomaConstants.COLOR_LIGHT_VIOLET));
    public final Setting outline = addSetting(Setting.bool("outline", "Outline", "Draw dark edge for high contrast", true));
    public final Setting centerDot = addSetting(Setting.bool("centerDot", "Center Dot", "Draw dot in exact center", true));

    public CustomCrosshairModule() {
        super("crosshair", "Custom Crosshair", "Customizable PvP crosshair replacing vanilla overlay", ModuleCategory.PVP_VISUALS, true, null);
    }

    @Override
    public boolean isHudElement() {
        return false;
    }

    public void renderCrosshair(ScaledResolution sr) {
        drawAt(sr.getScaledWidth() * 0.5F, sr.getScaledHeight() * 0.5F);
    }

    public void drawAt(float cx, float cy) {
        int col = MathUtils.applyAlpha(color.getColor(), (float) opacity.getNumber());
        int outCol = MathUtils.applyAlpha(0xFF090610, (float) opacity.getNumber());
        float s = (float) size.getNumber();
        float t = (float) thickness.getNumber() * 0.5F;
        float g = (float) gap.getNumber();
        String mode = shape.getMode();

        if ("Circle".equals(mode)) {
            if (outline.getBool()) RenderUtils.drawCircle(cx, cy, s + 0.8F, outCol, false);
            RenderUtils.drawCircle(cx, cy, s, col, false);
        } else if ("Box".equals(mode)) {
            if (outline.getBool()) RenderUtils.drawRoundedOutline(cx - s - 1, cy - s - 1, (s + 1) * 2, (s + 1) * 2, 1.0F, 1.5F, outCol);
            RenderUtils.drawRoundedOutline(cx - s, cy - s, s * 2, s * 2, 1.0F, 1.0F, col);
        } else if ("Cross".equals(mode)) {
            drawArm(cx - g - s, cy - t, cx - g, cy + t, col, outCol);
            drawArm(cx + g, cy - t, cx + g + s, cy + t, col, outCol);
            drawArm(cx - t, cy - g - s, cx + t, cy - g, col, outCol);
            drawArm(cx - t, cy + g, cx + t, cy + g + s, col, outCol);
        }

        if (centerDot.getBool() || "Dot".equals(mode)) {
            float d = "Dot".equals(mode) ? Math.max(1.5F, t + 1.0F) : Math.max(1.0F, t);
            if (outline.getBool()) RenderUtils.drawRect(cx - d - 0.7F, cy - d - 0.7F, cx + d + 0.7F, cy + d + 0.7F, outCol);
            RenderUtils.drawRect(cx - d, cy - d, cx + d, cy + d, col);
        }
    }

    private void drawArm(float x1, float y1, float x2, float y2, int col, int outCol) {
        if (outline.getBool()) {
            RenderUtils.drawRect(x1 - 0.7F, y1 - 0.7F, x2 + 0.7F, y2 + 0.7F, outCol);
        }
        RenderUtils.drawRect(x1, y1, x2, y2, col);
    }
}
