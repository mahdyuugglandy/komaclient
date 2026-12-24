package com.koma.client.render;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ThemeManager {

    public static class ThemePreset {
        public final String id;
        public final String name;
        public final int background;
        public final int secondary;
        public final int panel;
        public final int accent;
        public final int accentLight;
        public final int border;
        public final int text;
        public final int muted;

        public ThemePreset(String id, String name, int background, int secondary, int panel, int accent, int accentLight, int border, int text, int muted) {
            this.id = id;
            this.name = name;
            this.background = background;
            this.secondary = secondary;
            this.panel = panel;
            this.accent = accent;
            this.accentLight = accentLight;
            this.border = border;
            this.text = text;
            this.muted = muted;
        }
    }

    private static final List<ThemePreset> PRESETS = Arrays.asList(
            new ThemePreset("purple-void", "Purple Void", 0xFF090610, 0xFF100B19, 0xE6171023, 0xFF9333EA, 0xFFC084FC, 0x38A855F7, 0xFFF8F5FF, 0xFFA69BB5),
            new ThemePreset("dark-galaxy", "Dark Galaxy", 0xFF060612, 0xFF0C0E20, 0xE614142E, 0xFF7C3AED, 0xFFA78BFA, 0x388B5CF6, 0xFFF5F3FF, 0xFF98A2C4),
            new ThemePreset("neon-violet", "Neon Violet", 0xFF0B0514, 0xFF140A24, 0xEB1D1030, 0xFFA855F7, 0xFFE879F9, 0x55C084FC, 0xFFFFFFFF, 0xFFB8A6CE),
            new ThemePreset("midnight", "Midnight", 0xFF08090F, 0xFF10131C, 0xE6161B28, 0xFF6366F1, 0xFFA5B4FC, 0x336366F1, 0xFFF1F5F9, 0xFF94A3B8),
            new ThemePreset("minimal-purple", "Minimal Purple", 0xFF0A080E, 0xFF110E17, 0xDD17131E, 0xFF8B5CF6, 0xFFC4B5FD, 0x26A855F7, 0xFFF8F5FF, 0xFF9C93AA)
    );

    private String activeThemeId = "purple-void";
    private int customAccentColor = 0xFFA855F7;
    private boolean showLogoInHud = true;
    private boolean guiBlurEnabled = true;

    public List<ThemePreset> getPresets() {
        return Collections.unmodifiableList(PRESETS);
    }

    public ThemePreset getActiveTheme() {
        for (ThemePreset preset : PRESETS) {
            if (preset.id.equals(activeThemeId)) {
                return preset;
            }
        }
        return PRESETS.get(0);
    }

    public String getActiveThemeId() {
        return activeThemeId;
    }

    public void setActiveThemeId(String id) {
        for (ThemePreset preset : PRESETS) {
            if (preset.id.equals(id)) {
                this.activeThemeId = preset.id;
                this.customAccentColor = preset.accent;
                return;
            }
        }
    }

    public int getAccentColor() {
        return customAccentColor;
    }

    public void setAccentColor(int color) {
        this.customAccentColor = color;
    }

    public boolean isShowLogoInHud() {
        return showLogoInHud;
    }

    public void setShowLogoInHud(boolean showLogoInHud) {
        this.showLogoInHud = showLogoInHud;
    }

    public boolean isGuiBlurEnabled() {
        return guiBlurEnabled;
    }

    public void setGuiBlurEnabled(boolean guiBlurEnabled) {
        this.guiBlurEnabled = guiBlurEnabled;
    }
}
