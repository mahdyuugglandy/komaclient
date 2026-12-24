package com.koma.client.modules.combat;

import com.koma.client.KomaClient;
import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;
import com.koma.client.utils.MathUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class KeystrokesModule extends Module {

    private final Setting showMouse = addSetting(Setting.bool("showMouse", "Show LMB / RMB", "Render mouse buttons under WASD", true));
    private final Setting showSpace = addSetting(Setting.bool("showSpace", "Show Spacebar", "Render jump bar", true));
    private final Setting showModifiers = addSetting(Setting.bool("showModifiers", "Show Shift / Ctrl", "Render sneak and sprint keys", true));
    private final Setting gap = addSetting(Setting.number("gap", "Key Spacing", "Gap between key tiles", 2, 1, 5, 1));
    private final Setting activeColor = addSetting(Setting.color("activeColor", "Active Key Color", "Fill tint while pressed", KomaConstants.COLOR_PURPLE));

    public KeystrokesModule() {
        super("keystrokes", "Keystrokes", "Real-time W A S D, SPACE, SHIFT, CTRL, LMB & RMB display", ModuleCategory.MOVEMENT_HUD, true, new HudPosition(375, 8));
    }

    @Override
    public int getWidth() {
        int g = (int) gap.getNumber();
        return 22 * 3 + g * 2;
    }

    @Override
    public int getHeight() {
        int g = (int) gap.getNumber();
        int h = 22 * 2 + g;
        if (showMouse.getBool()) h += 18 + g;
        if (showSpace.getBool()) h += 12 + g;
        if (showModifiers.getBool()) h += 14 + g;
        return h;
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        int g = (int) gap.getNumber();
        int s = 22;
        int w = s * 3 + g * 2;

        boolean kW = preview || isKeyPressed(mc.gameSettings.keyBindForward.getKeyCode());
        boolean kA = preview || isKeyPressed(mc.gameSettings.keyBindLeft.getKeyCode());
        boolean kS = !preview && isKeyPressed(mc.gameSettings.keyBindBack.getKeyCode());
        boolean kD = !preview && isKeyPressed(mc.gameSettings.keyBindRight.getKeyCode());
        boolean kSpace = isKeyPressed(mc.gameSettings.keyBindJump.getKeyCode());
        boolean kShift = isKeyPressed(mc.gameSettings.keyBindSneak.getKeyCode());
        boolean kCtrl = isKeyPressed(mc.gameSettings.keyBindSprint.getKeyCode());
        boolean mL = !preview && Mouse.isButtonDown(0);
        boolean mR = !preview && Mouse.isButtonDown(1);

        drawKey(s + g, 0, s, s, "W", kW);
        drawKey(0, s + g, s, s, "A", kA);
        drawKey(s + g, s + g, s, s, "S", kS);
        drawKey((s + g) * 2, s + g, s, s, "D", kD);

        float nextY = (s + g) * 2;
        if (showMouse.getBool()) {
            int halfW = (w - g) / 2;
            CpsModule cps = (CpsModule) KomaClient.getInstance().getModuleManager().getById("cps");
            String lLabel = "LMB";
            String rLabel = "RMB";
            if (cps != null && cps.isEnabled()) {
                lLabel = "LMB " + (preview ? 9 : cps.getLeftCps());
                rLabel = "RMB " + (preview ? 4 : cps.getRightCps());
            }
            drawKey(0, nextY, halfW, 18, lLabel, mL);
            drawKey(halfW + g, nextY, halfW, 18, rLabel, mR);
            nextY += 18 + g;
        }
        if (showSpace.getBool()) {
            drawKey(0, nextY, w, 12, "---", kSpace);
            nextY += 12 + g;
        }
        if (showModifiers.getBool()) {
            int halfW = (w - g) / 2;
            drawKey(0, nextY, halfW, 14, "SHIFT", kShift);
            drawKey(halfW + g, nextY, halfW, 14, "CTRL", kCtrl);
        }
    }

    private boolean isKeyPressed(int keyCode) {
        return keyCode > 0 && Keyboard.isKeyDown(keyCode);
    }

    private void drawKey(float x, float y, float w, float h, String label, boolean pressed) {
        HudPosition pos = getPosition();
        int fill = pressed ? MathUtils.applyAlpha(activeColor.getColor(), 0.92F) : MathUtils.applyAlpha(pos.bgColor, pos.opacity);
        int border = pressed ? KomaConstants.COLOR_LIGHT_VIOLET : KomaConstants.COLOR_BORDER;
        RenderUtils.drawRoundedRect(x, y, w, h, 3.0F, fill);
        if (pos.drawBorder) {
            RenderUtils.drawRoundedOutline(x, y, w, h, 3.0F, 1.0F, border);
        }
        int tw = RenderUtils.getStringWidth(label);
        RenderUtils.drawString(label, x + (w - tw) * 0.5F, y + (h - 7.0F) * 0.5F, pressed ? KomaConstants.COLOR_WHITE : pos.textColor, pos.drawShadow);
    }
}
