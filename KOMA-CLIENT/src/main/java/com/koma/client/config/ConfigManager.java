package com.koma.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleManager;
import com.koma.client.core.Setting;
import com.koma.client.hud.HudPosition;
import com.koma.client.keybinds.KeybindManager;
import com.koma.client.profiles.ProfileManager;
import com.koma.client.render.ThemeManager;
import com.koma.client.utils.LoggerUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class ConfigManager {

    private final File configDir;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ConfigManager(File configDir) {
        this.configDir = configDir;
        if (!this.configDir.exists() && !this.configDir.mkdirs()) {
            LoggerUtils.warn("Could not create config directory: " + configDir.getAbsolutePath());
        }
    }

    public File getConfigDir() {
        return configDir;
    }

    public File getFile(String name) {
        return new File(configDir, name);
    }

    public void loadAll(ModuleManager modules, ThemeManager theme, KeybindManager keybinds, ProfileManager profiles) {
        loadTheme(theme);
        loadModules(modules);
        loadHud(modules);
        loadKeybinds(keybinds);
        loadProfiles(profiles);
        loadMain();
    }

    public void saveAll(ModuleManager modules, ThemeManager theme, KeybindManager keybinds, ProfileManager profiles) {
        saveMain(profiles);
        saveModules(modules);
        saveHud(modules);
        saveKeybinds(keybinds);
        saveTheme(theme);
        saveProfiles(profiles);
    }

    private JsonObject readJsonSafe(String fileName) {
        File file = getFile(fileName);
        if (!file.exists()) {
            return null;
        }
        InputStreamReader reader = null;
        try {
            reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
            JsonElement element = new JsonParser().parse(reader);
            if (element != null && element.isJsonObject()) {
                return element.getAsJsonObject();
            }
            LoggerUtils.warn("Config file " + fileName + " is not a JSON object; loading defaults without deleting file.");
        } catch (Throwable t) {
            LoggerUtils.error("Corrupt config file " + fileName + " - keeping original untouched and using defaults.", t);
        } finally {
            try {
                if (reader != null) reader.close();
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private void writeJsonAtomic(String fileName, JsonObject json) {
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        File target = getFile(fileName);
        File temp = getFile(fileName + ".tmp");
        OutputStreamWriter writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(temp), StandardCharsets.UTF_8);
            gson.toJson(json, writer);
            writer.flush();
            writer.close();
            writer = null;
            if (target.exists() && !target.delete()) {
                LoggerUtils.warn("Could not replace existing config file: " + target.getName());
            }
            if (!temp.renameTo(target)) {
                LoggerUtils.warn("Atomic rename failed for: " + target.getName());
            }
        } catch (Throwable t) {
            LoggerUtils.error("Failed to write config file " + fileName, t);
        } finally {
            try {
                if (writer != null) writer.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private void loadMain() {
        JsonObject root = readJsonSafe("main.json");
        if (root == null) {
            return;
        }
        LoggerUtils.info("Loaded main.json (config version " + (root.has("version") ? root.get("version").getAsString() : "unknown") + ")");
    }

    private void saveMain(ProfileManager profiles) {
        JsonObject root = new JsonObject();
        root.addProperty("modId", KomaConstants.MOD_ID);
        root.addProperty("version", KomaConstants.VERSION);
        root.addProperty("activeProfile", profiles.getActiveProfileName());
        root.addProperty("lastSaved", System.currentTimeMillis());
        writeJsonAtomic("main.json", root);
    }

    private void loadModules(ModuleManager manager) {
        JsonObject root = readJsonSafe("modules.json");
        if (root == null) {
            return;
        }
        for (Module m : manager.getModules()) {
            if (!root.has(m.getId()) || !root.get(m.getId()).isJsonObject()) {
                continue;
            }
            JsonObject obj = root.getAsJsonObject(m.getId());
            if (obj.has("enabled")) {
                m.setEnabled(obj.get("enabled").getAsBoolean(), false);
            }
            if (obj.has("settings") && obj.get("settings").isJsonObject()) {
                JsonObject settingsObj = obj.getAsJsonObject("settings");
                for (Setting s : m.getSettings()) {
                    if (!settingsObj.has(s.getKey())) continue;
                    JsonElement el = settingsObj.get(s.getKey());
                    try {
                        switch (s.getType()) {
                            case BOOLEAN:
                                s.setBool(el.getAsBoolean());
                                break;
                            case NUMBER:
                                s.setNumber(el.getAsDouble());
                                break;
                            case MODE:
                                s.setMode(el.getAsString());
                                break;
                            case COLOR:
                                s.setColor(el.getAsInt());
                                break;
                            case STRING:
                                s.setString(el.getAsString());
                                break;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
    }

    private void saveModules(ModuleManager manager) {
        JsonObject root = new JsonObject();
        for (Module m : manager.getModules()) {
            JsonObject obj = new JsonObject();
            obj.addProperty("enabled", m.isEnabled());
            JsonObject settingsObj = new JsonObject();
            for (Setting s : m.getSettings()) {
                switch (s.getType()) {
                    case BOOLEAN:
                        settingsObj.addProperty(s.getKey(), s.getBool());
                        break;
                    case NUMBER:
                        settingsObj.addProperty(s.getKey(), s.getNumber());
                        break;
                    case MODE:
                        settingsObj.addProperty(s.getKey(), s.getMode());
                        break;
                    case COLOR:
                        settingsObj.addProperty(s.getKey(), s.getColor());
                        break;
                    case STRING:
                        settingsObj.addProperty(s.getKey(), s.getString());
                        break;
                }
            }
            obj.add("settings", settingsObj);
            root.add(m.getId(), obj);
        }
        writeJsonAtomic("modules.json", root);
    }

    private void loadHud(ModuleManager manager) {
        JsonObject root = readJsonSafe("hud.json");
        if (root == null) {
            return;
        }
        for (Module m : manager.getModules()) {
            if (!root.has(m.getId()) || !root.get(m.getId()).isJsonObject()) {
                continue;
            }
            JsonObject obj = root.getAsJsonObject(m.getId());
            HudPosition p = m.getPosition();
            if (obj.has("x")) p.x = obj.get("x").getAsFloat();
            if (obj.has("y")) p.y = obj.get("y").getAsFloat();
            if (obj.has("scale")) p.scale = obj.get("scale").getAsFloat();
            if (obj.has("opacity")) p.opacity = obj.get("opacity").getAsFloat();
            if (obj.has("textColor")) p.textColor = obj.get("textColor").getAsInt();
            if (obj.has("bgColor")) p.bgColor = obj.get("bgColor").getAsInt();
            if (obj.has("drawBackground")) p.drawBackground = obj.get("drawBackground").getAsBoolean();
            if (obj.has("drawBorder")) p.drawBorder = obj.get("drawBorder").getAsBoolean();
            if (obj.has("drawShadow")) p.drawShadow = obj.get("drawShadow").getAsBoolean();
            if (obj.has("fontSize")) p.fontSize = obj.get("fontSize").getAsFloat();
        }
    }

    private void saveHud(ModuleManager manager) {
        JsonObject root = new JsonObject();
        for (Module m : manager.getModules()) {
            HudPosition p = m.getPosition();
            JsonObject obj = new JsonObject();
            obj.addProperty("x", p.x);
            obj.addProperty("y", p.y);
            obj.addProperty("scale", p.scale);
            obj.addProperty("opacity", p.opacity);
            obj.addProperty("textColor", p.textColor);
            obj.addProperty("bgColor", p.bgColor);
            obj.addProperty("drawBackground", p.drawBackground);
            obj.addProperty("drawBorder", p.drawBorder);
            obj.addProperty("drawShadow", p.drawShadow);
            obj.addProperty("fontSize", p.fontSize);
            root.add(m.getId(), obj);
        }
        writeJsonAtomic("hud.json", root);
    }

    private void loadKeybinds(KeybindManager keybinds) {
        JsonObject root = readJsonSafe("keybinds.json");
        if (root == null) {
            return;
        }
        for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
            try {
                keybinds.setKeyCode(entry.getKey(), entry.getValue().getAsInt());
            } catch (Throwable ignored) {
            }
        }
    }

    private void saveKeybinds(KeybindManager keybinds) {
        JsonObject root = new JsonObject();
        root.addProperty("open_gui", keybinds.getKeyCode("open_gui"));
        root.addProperty("toggle_hud", keybinds.getKeyCode("toggle_hud"));
        root.addProperty("hud_editor", keybinds.getKeyCode("hud_editor"));
        for (String id : keybinds.getAllModuleKeys().keySet()) {
            root.addProperty(id, keybinds.getKeyCode(id));
        }
        writeJsonAtomic("keybinds.json", root);
    }

    private void loadTheme(ThemeManager theme) {
        JsonObject root = readJsonSafe("theme.json");
        if (root == null) {
            return;
        }
        if (root.has("activeTheme")) theme.setActiveThemeId(root.get("activeTheme").getAsString());
        if (root.has("accentColor")) theme.setAccentColor(root.get("accentColor").getAsInt());
        if (root.has("showLogoInHud")) theme.setShowLogoInHud(root.get("showLogoInHud").getAsBoolean());
        if (root.has("guiBlurEnabled")) theme.setGuiBlurEnabled(root.get("guiBlurEnabled").getAsBoolean());
    }

    private void saveTheme(ThemeManager theme) {
        JsonObject root = new JsonObject();
        root.addProperty("activeTheme", theme.getActiveThemeId());
        root.addProperty("accentColor", theme.getAccentColor());
        root.addProperty("showLogoInHud", theme.isShowLogoInHud());
        root.addProperty("guiBlurEnabled", theme.isGuiBlurEnabled());
        writeJsonAtomic("theme.json", root);
    }

    private void loadProfiles(ProfileManager profiles) {
        JsonObject root = readJsonSafe("profiles.json");
        if (root != null) {
            profiles.fromJson(root);
        }
    }

    private void saveProfiles(ProfileManager profiles) {
        writeJsonAtomic("profiles.json", profiles.toJson());
    }

    public boolean exportProfileJson(String fileName, JsonObject data) {
        File exportDir = new File(configDir, "exports");
        if (!exportDir.exists() && !exportDir.mkdirs()) {
            return false;
        }
        String safeName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_") + ".json";
        File target = new File(exportDir, safeName);
        OutputStreamWriter writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(target), StandardCharsets.UTF_8);
            gson.toJson(data, writer);
            writer.flush();
            return true;
        } catch (Throwable t) {
            LoggerUtils.error("Failed exporting profile: " + safeName, t);
            return false;
        } finally {
            try {
                if (writer != null) writer.close();
            } catch (Throwable ignored) {
            }
        }
    }

    public JsonObject importProfileJson(File file) {
        if (file == null || !file.exists()) {
            return null;
        }
        InputStreamReader reader = null;
        try {
            reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
            JsonElement el = new JsonParser().parse(reader);
            return el != null && el.isJsonObject() ? el.getAsJsonObject() : null;
        } catch (Throwable t) {
            LoggerUtils.error("Failed importing profile: " + file.getName(), t);
            return null;
        } finally {
            try {
                if (reader != null) reader.close();
            } catch (Throwable ignored) {
            }
        }
    }
}
