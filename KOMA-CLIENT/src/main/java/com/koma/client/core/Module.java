package com.koma.client.core;

import com.koma.client.KomaClient;
import com.koma.client.hud.HudElement;
import com.koma.client.hud.HudPosition;
import com.koma.client.hud.NotificationManager;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module implements HudElement {

    protected final Minecraft mc = Minecraft.getMinecraft();

    private final String id;
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final HudPosition hudPosition;
    private final List<Setting> settings = new ArrayList<Setting>();

    private boolean enabled;
    private int defaultKeyCode;

    protected Module(String id, String name, String description, ModuleCategory category, boolean defaultEnabled, HudPosition defaultHud) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = defaultEnabled;
        this.hudPosition = defaultHud != null ? defaultHud : new HudPosition(8, 8);
        this.defaultKeyCode = 0;
    }

    protected Setting addSetting(Setting setting) {
        this.settings.add(setting);
        return setting;
    }

    public String getId() {
        return id;
    }

    @Override
    public String getHudId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ModuleCategory getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        setEnabled(enabled, false);
    }

    public void setEnabled(boolean enabled, boolean notify) {
        if (this.enabled == enabled) {
            return;
        }
        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
        if (notify && KomaClient.getInstance() != null && KomaClient.getInstance().getNotificationManager() != null) {
            KomaClient.getInstance().getNotificationManager().push(
                    enabled ? "Module Enabled" : "Module Disabled",
                    this.name,
                    enabled ? NotificationManager.Type.ENABLE : NotificationManager.Type.DISABLE
            );
        }
    }

    public void toggle() {
        setEnabled(!this.enabled, true);
    }

    public int getDefaultKeyCode() {
        return defaultKeyCode;
    }

    public void setDefaultKeyCode(int keyCode) {
        this.defaultKeyCode = keyCode;
    }

    public List<Setting> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    public Setting getSetting(String key) {
        for (Setting s : settings) {
            if (s.getKey().equals(key)) {
                return s;
            }
        }
        return null;
    }

    @Override
    public HudPosition getPosition() {
        return hudPosition;
    }

    @Override
    public boolean isHudElement() {
        return true;
    }

    @Override
    public int getWidth() {
        return 84;
    }

    @Override
    public int getHeight() {
        return 20;
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void onTick() {
    }

    public void onLeftClick() {
    }

    public void onRightClick() {
    }

    public void onPlayerAttack(int entityId) {
    }

    public void onChatMessage(String unformattedText) {
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
    }
}
