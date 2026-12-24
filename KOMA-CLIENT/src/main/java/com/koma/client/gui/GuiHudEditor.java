package com.koma.client.gui;

import com.koma.client.KomaClient;
import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.hud.HudLayoutPreset;
import com.koma.client.hud.HudPosition;
import com.koma.client.hud.NotificationManager;
import com.koma.client.render.RenderUtils;
import com.koma.client.utils.MathUtils;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;

import java.io.IOException;

public class GuiHudEditor extends GuiScreen {

    private final KomaClient client;
    private final GuiScreen parentScreen;

    private Module draggingModule = null;
    private Module selectedModule = null;
    private float dragOffsetX = 0;
    private float dragOffsetY = 0;

    public GuiHudEditor(KomaClient client, GuiScreen parentScreen) {
        this.client = client;
        this.parentScreen = parentScreen;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Subtle dark veil & center alignment crosshair
        RenderUtils.drawRect(0, 0, this.width, this.height, 0x88090610);
        RenderUtils.drawRect(this.width * 0.5F, 0, this.width * 0.5F + 0.5F, this.height, 0x33A855F7);
        RenderUtils.drawRect(0, this.height * 0.5F, this.width, this.height * 0.5F + 0.5F, 0x33A855F7);

        // Top toolbar
        float barW = Math.min(460, this.width - 20);
        float barX = (this.width - barW) * 0.5F;
        RenderUtils.drawRoundedRect(barX, 8, barW, 24, 5.0F, 0xE6100B19);
        RenderUtils.drawRoundedOutline(barX, 8, barW, 24, 5.0F, 1.0F, KomaConstants.COLOR_BORDER);

        RenderUtils.drawKomaLogo(barX + 8, 12, 16, KomaConstants.COLOR_PURPLE, KomaConstants.COLOR_LIGHT_VIOLET);
        RenderUtils.drawString("HUD EDITOR", barX + 28, 16, KomaConstants.COLOR_WHITE, true);

        drawToolbarBtn(barX + 108, 12, 68, 16, "Minimal", mouseX, mouseY);
        drawToolbarBtn(barX + 180, 12, 54, 16, "PvP", mouseX, mouseY);
        drawToolbarBtn(barX + 238, 12, 68, 16, "BedWars", mouseX, mouseY);
        drawToolbarBtn(barX + barW - 72, 12, 64, 16, "Save", mouseX, mouseY);

        // Render all HUD modules in preview mode
        for (Module m : client.getModuleManager().getModules()) {
            if (!m.isHudElement()) {
                continue;
            }
            HudPosition p = m.getPosition();
            float w = m.getWidth() * p.scale;
            float h = m.getHeight() * p.scale;
            boolean selected = (m == selectedModule);

            if (m == draggingModule) {
                p.x = MathUtils.clamp(mouseX - dragOffsetX, 0, Math.max(0, this.width - w));
                p.y = MathUtils.clamp(mouseY - dragOffsetY, 0, Math.max(0, this.height - h));
            }

            GlStateManager.pushMatrix();
            GlStateManager.translate(p.x, p.y, 0.0F);
            GlStateManager.scale(p.scale, p.scale, 1.0F);
            m.renderHud(partialTicks, true);
            GlStateManager.popMatrix();

            int boxCol = selected ? KomaConstants.COLOR_LIGHT_VIOLET : (m.isEnabled() ? 0x66A855F7 : 0x55A69BB5);
            RenderUtils.drawRoundedOutline(p.x - 1, p.y - 1, w + 2, h + 2, 3.0F, selected ? 1.5F : 1.0F, boxCol);
        }

        // Bottom inspector bar when a module is selected
        if (selectedModule != null) {
            HudPosition sp = selectedModule.getPosition();
            float ix = (this.width - 360) * 0.5F;
            float iy = this.height - 40;
            RenderUtils.drawRoundedRect(ix, iy, 360, 32, 5.0F, 0xEE171023);
            RenderUtils.drawRoundedOutline(ix, iy, 360, 32, 5.0F, 1.0F, KomaConstants.COLOR_ELECTRIC);

            RenderUtils.drawString(selectedModule.getName(), ix + 10, iy + 6, KomaConstants.COLOR_WHITE, true);
            RenderUtils.drawString(String.format("Scale: %.2fx  Opacity: %d%%", sp.scale, (int) (sp.opacity * 100)), ix + 10, iy + 18, KomaConstants.COLOR_MUTED, false);

            drawToolbarBtn(ix + 178, iy + 8, 22, 16, "-", mouseX, mouseY);
            drawToolbarBtn(ix + 203, iy + 8, 22, 16, "+", mouseX, mouseY);
            drawToolbarBtn(ix + 229, iy + 8, 34, 16, sp.drawBackground ? "BG" : "NoBG", mouseX, mouseY);
            drawToolbarBtn(ix + 266, iy + 8, 42, 16, sp.drawBorder ? "Edge" : "Flat", mouseX, mouseY);
            drawToolbarBtn(ix + 311, iy + 8, 41, 16, "Reset", mouseX, mouseY);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawToolbarBtn(float x, float y, float w, float h, String label, int mouseX, int mouseY) {
        boolean hovered = RenderUtils.isHovered(mouseX, mouseY, x, y, w, h);
        RenderUtils.drawRoundedRect(x, y, w, h, 3.0F, hovered ? KomaConstants.COLOR_PURPLE : 0xFF1F1630);
        RenderUtils.drawRoundedOutline(x, y, w, h, 3.0F, 1.0F, hovered ? KomaConstants.COLOR_LIGHT_VIOLET : KomaConstants.COLOR_BORDER);
        int tw = RenderUtils.getStringWidth(label);
        RenderUtils.drawString(label, x + (w - tw) * 0.5F, y + (h - 7) * 0.5F, KomaConstants.COLOR_WHITE, false);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton != 0) return;

        float barW = Math.min(460, this.width - 20);
        float barX = (this.width - barW) * 0.5F;
        if (RenderUtils.isHovered(mouseX, mouseY, barX + 108, 12, 68, 16)) {
            HudLayoutPreset.applyPreset("KOMA Minimal", client.getModuleManager());
            client.getNotificationManager().push("Layout Applied", "KOMA Minimal", NotificationManager.Type.INFO);
            return;
        }
        if (RenderUtils.isHovered(mouseX, mouseY, barX + 180, 12, 54, 16)) {
            HudLayoutPreset.applyPreset("KOMA PvP", client.getModuleManager());
            client.getNotificationManager().push("Layout Applied", "KOMA PvP", NotificationManager.Type.INFO);
            return;
        }
        if (RenderUtils.isHovered(mouseX, mouseY, barX + 238, 12, 68, 16)) {
            HudLayoutPreset.applyPreset("KOMA BedWars", client.getModuleManager());
            client.getNotificationManager().push("Layout Applied", "KOMA BedWars", NotificationManager.Type.INFO);
            return;
        }
        if (RenderUtils.isHovered(mouseX, mouseY, barX + barW - 72, 12, 64, 16)) {
            client.saveAllConfigs();
            client.getNotificationManager().push("Settings Saved", "HUD layout persisted to config/koma/hud.json", NotificationManager.Type.INFO);
            this.mc.displayGuiScreen(parentScreen);
            return;
        }

        // Inspector controls
        if (selectedModule != null) {
            float ix = (this.width - 360) * 0.5F;
            float iy = this.height - 40;
            HudPosition sp = selectedModule.getPosition();
            if (RenderUtils.isHovered(mouseX, mouseY, ix + 178, iy + 8, 22, 16)) {
                sp.scale = MathUtils.clamp(sp.scale - 0.1F, 0.5F, 2.0F);
                return;
            }
            if (RenderUtils.isHovered(mouseX, mouseY, ix + 203, iy + 8, 22, 16)) {
                sp.scale = MathUtils.clamp(sp.scale + 0.1F, 0.5F, 2.0F);
                return;
            }
            if (RenderUtils.isHovered(mouseX, mouseY, ix + 229, iy + 8, 34, 16)) {
                sp.drawBackground = !sp.drawBackground;
                return;
            }
            if (RenderUtils.isHovered(mouseX, mouseY, ix + 266, iy + 8, 42, 16)) {
                sp.drawBorder = !sp.drawBorder;
                return;
            }
            if (RenderUtils.isHovered(mouseX, mouseY, ix + 311, iy + 8, 41, 16)) {
                sp.x = 12;
                sp.y = 40;
                sp.scale = 1.0F;
                sp.opacity = 0.86F;
                return;
            }
        }

        // Hit-test HUD elements
        for (Module m : client.getModuleManager().getModules()) {
            if (!m.isHudElement()) continue;
            HudPosition p = m.getPosition();
            float w = m.getWidth() * p.scale;
            float h = m.getHeight() * p.scale;
            if (RenderUtils.isHovered(mouseX, mouseY, p.x, p.y, w, h)) {
                selectedModule = m;
                draggingModule = m;
                dragOffsetX = mouseX - p.x;
                dragOffsetY = mouseY - p.y;
                return;
            }
        }
        selectedModule = null;
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (draggingModule != null) {
            draggingModule = null;
            client.saveAllConfigs();
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            client.saveAllConfigs();
            this.mc.displayGuiScreen(parentScreen);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }
}
