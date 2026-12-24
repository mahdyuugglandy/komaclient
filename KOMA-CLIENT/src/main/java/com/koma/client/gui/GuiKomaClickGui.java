package com.koma.client.gui;

import com.koma.client.KomaClient;
import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.hud.NotificationManager;
import com.koma.client.modules.bedwars.QuickBuyPlannerModule;
import com.koma.client.modules.performance.PerformanceModule;
import com.koma.client.modules.visuals.CustomCrosshairModule;
import com.koma.client.profiles.ProfileManager;
import com.koma.client.render.RenderUtils;
import com.koma.client.render.ThemeManager;
import com.koma.client.utils.MathUtils;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GuiKomaClickGui extends GuiScreen {

    private static final int[] COLOR_SWATCHES = new int[]{
            0xFFC084FC, 0xFFA855F7, 0xFF9333EA, 0xFF6366F1,
            0xFF38BDF8, 0xFF22C55E, 0xFFFACC15, 0xFFEF4444, 0xFFF8F5FF
    };

    private final KomaClient client;
    private ModuleCategory activeCategory = ModuleCategory.COMBAT_HUD;
    private Module expandedModule = null;
    private GuiTextField searchField;
    private String rebindingId = null;
    private int scrollOffset = 0;
    private long openTime = 0L;

    public GuiKomaClickGui(KomaClient client) {
        this.client = client;
        this.openTime = System.currentTimeMillis();
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        searchField = new GuiTextField(1, this.fontRendererObj, 0, 0, 140, 16);
        searchField.setMaxStringLength(40);
        searchField.setEnableBackgroundDrawing(false);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        client.saveAllConfigs();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        ThemeManager.ThemePreset theme = client.getThemeManager().getActiveTheme();
        float anim = MathUtils.clamp((System.currentTimeMillis() - openTime) / 180.0F, 0.0F, 1.0F);
        float scale = 0.94F + anim * 0.06F;

        // Dimmed backdrop
        RenderUtils.drawRect(0, 0, this.width, this.height, MathUtils.applyAlpha(theme.background, 0.80F * anim));

        float panelW = Math.min(620, this.width - 28);
        float panelH = Math.min(350, this.height - 28);
        float panelX = (this.width - panelW) * 0.5F;
        float panelY = (this.height - panelH) * 0.5F;
        float sidebarW = 128;

        GlStateManager.pushMatrix();
        GlStateManager.translate(this.width * 0.5F, this.height * 0.5F, 0);
        GlStateManager.scale(scale, scale, 1.0F);
        GlStateManager.translate(-this.width * 0.5F, -this.height * 0.5F, 0);

        // Outer glow & container
        RenderUtils.drawPurpleGlow(panelX, panelY, panelW, panelH, 8.0F, theme.accent);
        RenderUtils.drawRoundedRect(panelX, panelY, panelW, panelH, 8.0F, MathUtils.applyAlpha(theme.secondary, 0.96F));
        RenderUtils.drawRoundedOutline(panelX, panelY, panelW, panelH, 8.0F, 1.0F, theme.border);

        // Left sidebar background
        RenderUtils.drawRoundedRect(panelX, panelY, sidebarW, panelH, 8.0F, 0xCC0D0916);
        RenderUtils.drawRect(panelX + sidebarW, panelY, panelX + sidebarW + 1, panelY + panelH, theme.border);

        // KOMA Brand header
        RenderUtils.drawKomaLogo(panelX + 12, panelY + 12, 22, theme.accent, theme.accentLight);
        RenderUtils.drawString("KOMA", panelX + 40, panelY + 14, theme.text, true);
        RenderUtils.drawString("CLIENT", panelX + 40, panelY + 24, theme.accentLight, false);

        // 9 sidebar categories
        float catY = panelY + 46;
        for (ModuleCategory cat : ModuleCategory.values()) {
            boolean active = (cat == activeCategory);
            boolean hovered = RenderUtils.isHovered(mouseX, mouseY, panelX + 8, catY, sidebarW - 16, 22);
            if (active) {
                RenderUtils.drawGradientRect(panelX + 8, catY, panelX + sidebarW - 8, catY + 22, theme.accent, 0xFF6D28D9, true);
            } else if (hovered) {
                RenderUtils.drawRoundedRect(panelX + 8, catY, sidebarW - 16, 22, 4.0F, 0x33A855F7);
            }
            RenderUtils.drawString(cat.getDisplayName(), panelX + 16, catY + 7, active ? theme.text : theme.muted, active);
            catY += 25;
        }

        // Footer version in sidebar
        RenderUtils.drawString("v" + KomaConstants.VERSION + " | MC 1.8.9", panelX + 12, panelY + panelH - 22, theme.muted, false);
        RenderUtils.drawString("Profile: " + client.getProfileManager().getActiveProfileName(), panelX + 12, panelY + panelH - 12, theme.accentLight, false);

        // Content Header
        float contentX = panelX + sidebarW + 14;
        float contentW = panelW - sidebarW - 28;
        RenderUtils.drawString(activeCategory.getDisplayName().toUpperCase(), contentX, panelY + 14, theme.text, true);
        RenderUtils.drawString(activeCategory.getDescription(), contentX, panelY + 26, theme.muted, false);

        // Search box
        float sx = contentX + contentW - 144;
        float sy = panelY + 14;
        RenderUtils.drawRoundedRect(sx, sy, 144, 18, 4.0F, 0xFF171023);
        RenderUtils.drawRoundedOutline(sx, sy, 144, 18, 4.0F, 1.0F, searchField.isFocused() ? theme.accentLight : theme.border);
        searchField.xPosition = (int) sx + 6;
        searchField.yPosition = (int) sy + 5;
        searchField.drawTextBox();
        if (searchField.getText().isEmpty() && !searchField.isFocused()) {
            RenderUtils.drawString("Search...", sx + 6, sy + 5, 0xFF6B6280, false);
        }

        // Content Body
        float bodyY = panelY + 46;
        float bodyH = panelH - 58;
        RenderUtils.enableScissor((int) contentX - 2, (int) bodyY, (int) contentW + 4, (int) bodyH);

        switch (activeCategory) {
            case COSMETICS:
                drawCosmeticsTab(contentX, bodyY - scrollOffset, contentW, mouseX, mouseY, theme);
                break;
            case HUD_EDITOR:
                drawHudEditorTab(contentX, bodyY, contentW, mouseX, mouseY, theme);
                break;
            case PROFILES:
                drawProfilesTab(contentX, bodyY - scrollOffset, contentW, mouseX, mouseY, theme);
                break;
            case SETTINGS:
                drawSettingsTab(contentX, bodyY - scrollOffset, contentW, mouseX, mouseY, theme);
                break;
            case PERFORMANCE:
                drawPerformanceTab(contentX, bodyY - scrollOffset, contentW, mouseX, mouseY, theme);
                break;
            default:
                drawModulesList(contentX, bodyY - scrollOffset, contentW, mouseX, mouseY, theme);
                break;
        }

        RenderUtils.disableScissor();
        GlStateManager.popMatrix();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private List<Module> getFilteredModules() {
        String q = searchField != null ? searchField.getText().trim().toLowerCase() : "";
        List<Module> list = new ArrayList<Module>();
        for (Module m : client.getModuleManager().getModules()) {
            if (!q.isEmpty()) {
                if (m.getName().toLowerCase().contains(q) || m.getDescription().toLowerCase().contains(q)) {
                    list.add(m);
                }
            } else if (m.getCategory() == activeCategory) {
                list.add(m);
            }
        }
        return list;
    }

    private void drawModulesList(float x, float y, float w, int mx, int my, ThemeManager.ThemePreset theme) {
        List<Module> mods = getFilteredModules();
        float curY = y;
        for (Module m : mods) {
            boolean expanded = (m == expandedModule);
            float cardH = 38;
            if (expanded) {
                cardH += m.getSettings().size() * 22 + 8;
                if (m instanceof CustomCrosshairModule) cardH += 46;
                if (m instanceof QuickBuyPlannerModule) cardH += 92;
            }
            RenderUtils.drawRoundedRect(x, curY, w, cardH, 6.0F, 0xEE171023);
            RenderUtils.drawRoundedOutline(x, curY, w, cardH, 6.0F, 1.0F, m.isEnabled() ? theme.accent : theme.border);

            RenderUtils.drawString(m.getName(), x + 10, curY + 8, theme.text, true);
            RenderUtils.drawString(m.getDescription(), x + 10, curY + 20, theme.muted, false);

            // Toggle pill
            float tx = x + w - 42;
            float ty = curY + 12;
            RenderUtils.drawRoundedRect(tx, ty, 32, 14, 7.0F, m.isEnabled() ? theme.accent : 0xFF281F38);
            float knobX = m.isEnabled() ? tx + 20 : tx + 2;
            RenderUtils.drawCircle(knobX + 5, ty + 7, 5, 0xFFF8F5FF, true);

            if (expanded) {
                float sy = curY + 40;
                if (m instanceof CustomCrosshairModule) {
                    RenderUtils.drawRoundedRect(x + 10, sy, w - 20, 40, 4.0F, 0xFF090610);
                    RenderUtils.drawString("LIVE PREVIEW", x + 16, sy + 16, theme.muted, false);
                    ((CustomCrosshairModule) m).drawAt(x + w * 0.5F, sy + 20);
                    sy += 46;
                }
                if (m instanceof QuickBuyPlannerModule) {
                    QuickBuyPlannerModule planner = (QuickBuyPlannerModule) m;
                    float px = x + 10;
                    int col = 0;
                    for (QuickBuyPlannerModule.PlanItem item : planner.getItems()) {
                        float bw = (w - 28) * 0.5F;
                        float bx = px + col * (bw + 8);
                        RenderUtils.drawRoundedRect(bx, sy, bw, 18, 3.0F, item.selected ? theme.accent : 0xFF201633);
                        RenderUtils.drawString(item.name + " (" + item.cost + " " + item.currency + ")", bx + 5, sy + 5, theme.text, false);
                        col++;
                        if (col >= 2) {
                            col = 0;
                            sy += 21;
                        }
                    }
                    sy += 8;
                }
                for (Setting s : m.getSettings()) {
                    drawSettingRow(x + 10, sy, w - 20, s, theme);
                    sy += 22;
                }
            }
            curY += cardH + 6;
        }
    }

    private void drawSettingRow(float x, float y, float w, Setting s, ThemeManager.ThemePreset theme) {
        RenderUtils.drawString(s.getName(), x + 2, y + 5, theme.text, false);
        if (s.getType() == Setting.Type.BOOLEAN) {
            float bx = x + w - 42;
            RenderUtils.drawRoundedRect(bx, y + 3, 40, 14, 3.0F, s.getBool() ? theme.accent : 0xFF2A203A);
            String t = s.getBool() ? "ON" : "OFF";
            RenderUtils.drawString(t, bx + (40 - RenderUtils.getStringWidth(t)) * 0.5F, y + 6, theme.text, false);
        } else if (s.getType() == Setting.Type.MODE) {
            float bx = x + w - 84;
            RenderUtils.drawRoundedRect(bx, y + 2, 82, 16, 3.0F, 0xFF241A36);
            RenderUtils.drawRoundedOutline(bx, y + 2, 82, 16, 3.0F, 1.0F, theme.border);
            String t = s.getMode();
            RenderUtils.drawString(t, bx + (82 - RenderUtils.getStringWidth(t)) * 0.5F, y + 6, theme.accentLight, false);
        } else if (s.getType() == Setting.Type.NUMBER) {
            float bx = x + w - 110;
            float pct = (float) ((s.getNumber() - s.getMin()) / Math.max(0.0001D, s.getMax() - s.getMin()));
            RenderUtils.drawRoundedRect(bx, y + 6, 80, 6, 3.0F, 0xFF281F38);
            RenderUtils.drawRoundedRect(bx, y + 6, Math.max(4, 80 * pct), 6, 3.0F, theme.accent);
            RenderUtils.drawString(String.format("%.1f", s.getNumber()), x + w - 24, y + 5, theme.muted, false);
        } else if (s.getType() == Setting.Type.COLOR) {
            float sx = x + w - (COLOR_SWATCHES.length * 13);
            for (int swatch : COLOR_SWATCHES) {
                RenderUtils.drawRoundedRect(sx, y + 4, 11, 11, 2.0F, swatch);
                if (s.getColor() == swatch) {
                    RenderUtils.drawRoundedOutline(sx - 1, y + 3, 13, 13, 2.0F, 1.0F, 0xFFFFFFFF);
                }
                sx += 13;
            }
        }
    }

    private void drawCosmeticsTab(float x, float y, float w, int mx, int my, ThemeManager.ThemePreset theme) {
        RenderUtils.drawString("Select KOMA Theme", x, y, theme.text, true);
        float cy = y + 16;
        for (ThemeManager.ThemePreset p : client.getThemeManager().getPresets()) {
            boolean active = p.id.equals(client.getThemeManager().getActiveThemeId());
            RenderUtils.drawRoundedRect(x, cy, w, 28, 5.0F, active ? 0xFF24163A : 0xEE171023);
            RenderUtils.drawRoundedOutline(x, cy, w, 28, 5.0F, 1.0F, active ? p.accentLight : theme.border);
            RenderUtils.drawRoundedRect(x + 8, cy + 7, 14, 14, 3.0F, p.accent);
            RenderUtils.drawString(p.name, x + 30, cy + 10, theme.text, active);
            if (active) RenderUtils.drawString("ACTIVE", x + w - 46, cy + 10, p.accentLight, true);
            cy += 34;
        }
        cy += 10;
        RenderUtils.drawRoundedRect(x, cy, w, 26, 5.0F, 0xEE171023);
        RenderUtils.drawString("Show KOMA Logo in HUD Corner", x + 10, cy + 9, theme.text, false);
        String val = client.getThemeManager().isShowLogoInHud() ? "ON" : "OFF";
        RenderUtils.drawRoundedRect(x + w - 48, cy + 6, 40, 14, 3.0F, client.getThemeManager().isShowLogoInHud() ? theme.accent : 0xFF281F38);
        RenderUtils.drawString(val, x + w - 36, cy + 9, theme.text, false);
    }

    private void drawHudEditorTab(float x, float y, float w, int mx, int my, ThemeManager.ThemePreset theme) {
        RenderUtils.drawRoundedRect(x, y, w, 86, 6.0F, 0xEE171023);
        RenderUtils.drawRoundedOutline(x, y, w, 86, 6.0F, 1.0F, theme.accent);
        RenderUtils.drawString("Interactive Drag & Drop HUD Editor", x + 14, y + 14, theme.text, true);
        RenderUtils.drawString("Move, resize, adjust opacity, toggle backgrounds, and apply Minimal / PvP / BedWars layouts.", x + 14, y + 30, theme.muted, false);
        RenderUtils.drawGradientRect(x + 14, y + 50, x + 184, y + 72, theme.accent, 0xFF6D28D9, true);
        RenderUtils.drawString("OPEN HUD EDITOR", x + 52, y + 57, theme.text, true);
    }

    private void drawProfilesTab(float x, float y, float w, int mx, int my, ThemeManager.ThemePreset theme) {
        ProfileManager pm = client.getProfileManager();
        float cy = y;
        for (ProfileManager.ProfileData data : pm.getProfiles()) {
            boolean active = data.name.equals(pm.getActiveProfileName());
            RenderUtils.drawRoundedRect(x, cy, w, 32, 5.0F, active ? 0xFF24163A : 0xEE171023);
            RenderUtils.drawRoundedOutline(x, cy, w, 32, 5.0F, 1.0F, active ? theme.accentLight : theme.border);
            RenderUtils.drawString(data.name, x + 10, cy + 8, theme.text, active);
            RenderUtils.drawString("Layout: " + data.hudPreset, x + 10, cy + 19, theme.muted, false);
            RenderUtils.drawRoundedRect(x + w - 118, cy + 8, 52, 16, 3.0F, theme.accent);
            RenderUtils.drawString(active ? "ACTIVE" : "LOAD", x + w - 108, cy + 12, theme.text, false);
            RenderUtils.drawRoundedRect(x + w - 60, cy + 8, 50, 16, 3.0F, 0xFF281F38);
            RenderUtils.drawString("EXPORT", x + w - 53, cy + 12, theme.muted, false);
            cy += 38;
        }
    }

    private void drawPerformanceTab(float x, float y, float w, int mx, int my, ThemeManager.ThemePreset theme) {
        PerformanceModule pm = (PerformanceModule) client.getModuleManager().getById("performance");
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
        long max = rt.maxMemory() / (1024L * 1024L);

        RenderUtils.drawRoundedRect(x, y, w, 46, 6.0F, 0xEE171023);
        RenderUtils.drawRoundedOutline(x, y, w, 46, 6.0F, 1.0F, theme.border);
        RenderUtils.drawString("JVM Heap Memory: " + used + " MB / " + max + " MB", x + 12, y + 10, theme.text, true);
        RenderUtils.drawString("Render Distance: " + mc.gameSettings.renderDistanceChunks + " chunks | Particles: " + mc.gameSettings.particleSetting, x + 12, y + 26, theme.muted, false);

        String[] presets = new String[]{"LOW END", "BALANCED", "HIGH PERFORMANCE"};
        float py = y + 58;
        for (String name : presets) {
            boolean active = pm != null && name.equals(pm.preset.getMode());
            RenderUtils.drawRoundedRect(x, py, w, 26, 5.0F, active ? 0xFF24163A : 0xEE171023);
            RenderUtils.drawRoundedOutline(x, py, w, 26, 5.0F, 1.0F, active ? theme.accentLight : theme.border);
            RenderUtils.drawString(name, x + 12, py + 9, theme.text, active);
            if (active) RenderUtils.drawString("SELECTED", x + w - 58, py + 9, theme.accentLight, true);
            py += 32;
        }
    }

    private void drawSettingsTab(float x, float y, float w, int mx, int my, ThemeManager.ThemePreset theme) {
        String[][] binds = new String[][]{
                {"open_gui", "Open Click GUI"},
                {"toggle_hud", "Toggle HUD"},
                {"hud_editor", "Open HUD Editor"}
        };
        float cy = y;
        for (String[] row : binds) {
            RenderUtils.drawRoundedRect(x, cy, w, 26, 5.0F, 0xEE171023);
            RenderUtils.drawRoundedOutline(x, cy, w, 26, 5.0F, 1.0F, theme.border);
            RenderUtils.drawString(row[1], x + 10, cy + 9, theme.text, false);
            int code = client.getKeybindManager().getKeyCode(row[0]);
            String keyLabel = row[0].equals(rebindingId) ? "PRESS KEY..." : client.getKeybindManager().getKeyDisplayName(code);
            RenderUtils.drawRoundedRect(x + w - 92, cy + 5, 84, 16, 3.0F, row[0].equals(rebindingId) ? theme.accent : 0xFF241A36);
            RenderUtils.drawString(keyLabel, x + w - 84, cy + 9, theme.text, false);
            cy += 32;
        }
        cy += 8;
        RenderUtils.drawRoundedRect(x, cy, w, 28, 5.0F, 0xEE171023);
        RenderUtils.drawString("Config folder: config/koma/ (saved atomically)", x + 10, cy + 10, theme.muted, false);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        searchField.mouseClicked(mouseX, mouseY, mouseButton);

        float panelW = Math.min(620, this.width - 28);
        float panelH = Math.min(350, this.height - 28);
        float panelX = (this.width - panelW) * 0.5F;
        float panelY = (this.height - panelH) * 0.5F;
        float sidebarW = 128;

        // Sidebar clicks
        float catY = panelY + 46;
        for (ModuleCategory cat : ModuleCategory.values()) {
            if (RenderUtils.isHovered(mouseX, mouseY, panelX + 8, catY, sidebarW - 16, 22)) {
                activeCategory = cat;
                scrollOffset = 0;
                rebindingId = null;
                return;
            }
            catY += 25;
        }

        float x = panelX + sidebarW + 14;
        float w = panelW - sidebarW - 28;
        float y = panelY + 46 - scrollOffset;

        if (activeCategory == ModuleCategory.HUD_EDITOR) {
            if (RenderUtils.isHovered(mouseX, mouseY, x + 14, panelY + 96, 170, 22)) {
                this.mc.displayGuiScreen(new GuiHudEditor(client, this));
            }
            return;
        }

        if (activeCategory == ModuleCategory.COSMETICS) {
            float cy = y;
            for (ThemeManager.ThemePreset p : client.getThemeManager().getPresets()) {
                if (RenderUtils.isHovered(mouseX, mouseY, x, cy, w, 28)) {
                    client.getThemeManager().setActiveThemeId(p.id);
                    client.getNotificationManager().push("Theme Applied", p.name, NotificationManager.Type.INFO);
                    return;
                }
                cy += 34;
            }
            cy += 10;
            if (RenderUtils.isHovered(mouseX, mouseY, x, cy, w, 26)) {
                client.getThemeManager().setShowLogoInHud(!client.getThemeManager().isShowLogoInHud());
            }
            return;
        }

        if (activeCategory == ModuleCategory.PROFILES) {
            float cy = y;
            for (ProfileManager.ProfileData data : client.getProfileManager().getProfiles()) {
                if (RenderUtils.isHovered(mouseX, mouseY, x + w - 118, cy + 8, 52, 16)) {
                    client.getProfileManager().activateProfile(data.name);
                    return;
                }
                if (RenderUtils.isHovered(mouseX, mouseY, x + w - 60, cy + 8, 50, 16)) {
                    client.getProfileManager().exportProfile(data.name);
                    return;
                }
                cy += 38;
            }
            return;
        }

        if (activeCategory == ModuleCategory.PERFORMANCE) {
            PerformanceModule pm = (PerformanceModule) client.getModuleManager().getById("performance");
            String[] presets = new String[]{"LOW END", "BALANCED", "HIGH PERFORMANCE"};
            float py = y + 58;
            for (String name : presets) {
                if (RenderUtils.isHovered(mouseX, mouseY, x, py, w, 26) && pm != null) {
                    pm.applyPreset(name);
                    client.getNotificationManager().push("Preset Applied", name, NotificationManager.Type.INFO);
                    return;
                }
                py += 32;
            }
            return;
        }

        if (activeCategory == ModuleCategory.SETTINGS) {
            String[] bindIds = new String[]{"open_gui", "toggle_hud", "hud_editor"};
            float cy = y;
            for (String id : bindIds) {
                if (RenderUtils.isHovered(mouseX, mouseY, x + w - 92, cy + 5, 84, 16)) {
                    rebindingId = id;
                    return;
                }
                cy += 32;
            }
            return;
        }

        // Module cards click & setting edits
        float curY = y;
        for (Module m : getFilteredModules()) {
            boolean expanded = (m == expandedModule);
            float cardH = 38;
            if (expanded) {
                cardH += m.getSettings().size() * 22 + 8;
                if (m instanceof CustomCrosshairModule) cardH += 46;
                if (m instanceof QuickBuyPlannerModule) cardH += 92;
            }
            if (RenderUtils.isHovered(mouseX, mouseY, x + w - 42, curY + 12, 32, 14)) {
                m.toggle();
                return;
            }
            if (RenderUtils.isHovered(mouseX, mouseY, x, curY, w, 38)) {
                expandedModule = (m == expandedModule) ? null : m;
                return;
            }
            if (expanded) {
                float sy = curY + 40;
                if (m instanceof CustomCrosshairModule) sy += 46;
                if (m instanceof QuickBuyPlannerModule) {
                    QuickBuyPlannerModule planner = (QuickBuyPlannerModule) m;
                    float px = x + 10;
                    int col = 0;
                    for (QuickBuyPlannerModule.PlanItem item : planner.getItems()) {
                        float bw = (w - 28) * 0.5F;
                        float bx = px + col * (bw + 8);
                        if (RenderUtils.isHovered(mouseX, mouseY, bx, sy, bw, 18)) {
                            planner.toggleItem(item.name);
                            return;
                        }
                        col++;
                        if (col >= 2) {
                            col = 0;
                            sy += 21;
                        }
                    }
                    sy += 8;
                }
                for (Setting s : m.getSettings()) {
                    handleSettingClick(x + 10, sy, w - 20, mouseX, mouseY, s);
                    sy += 22;
                }
            }
            curY += cardH + 6;
        }
    }

    private void handleSettingClick(float x, float y, float w, int mx, int my, Setting s) {
        if (!RenderUtils.isHovered(mx, my, x, y, w, 20)) return;
        if (s.getType() == Setting.Type.BOOLEAN) {
            s.setBool(!s.getBool());
        } else if (s.getType() == Setting.Type.MODE) {
            s.cycleMode();
        } else if (s.getType() == Setting.Type.NUMBER) {
            float bx = x + w - 110;
            float pct = MathUtils.clamp((mx - bx) / 80.0F, 0.0F, 1.0F);
            s.setNumber(s.getMin() + pct * (s.getMax() - s.getMin()));
        } else if (s.getType() == Setting.Type.COLOR) {
            float sx = x + w - (COLOR_SWATCHES.length * 13);
            for (int swatch : COLOR_SWATCHES) {
                if (RenderUtils.isHovered(mx, my, sx, y + 3, 12, 12)) {
                    s.setColor(swatch);
                    break;
                }
                sx += 13;
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (rebindingId != null) {
            if (keyCode != Keyboard.KEY_ESCAPE) {
                List<String> conflicts = client.getKeybindManager().findConflicts(rebindingId, keyCode);
                client.getKeybindManager().setKeyCode(rebindingId, keyCode);
                if (!conflicts.isEmpty()) {
                    client.getNotificationManager().push("Keybind Conflict", "Also used by: " + conflicts.get(0), NotificationManager.Type.ERROR);
                } else {
                    client.getNotificationManager().push("Keybind Updated", client.getKeybindManager().getKeyDisplayName(keyCode), NotificationManager.Type.INFO);
                }
            }
            rebindingId = null;
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == client.getKeybindManager().getOpenGuiKey().getKeyCode()) {
            this.mc.displayGuiScreen(null);
            return;
        }
        searchField.textboxKeyTyped(typedChar, keyCode);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scrollOffset = Math.max(0, scrollOffset - (wheel > 0 ? 18 : -18));
        }
    }
}
