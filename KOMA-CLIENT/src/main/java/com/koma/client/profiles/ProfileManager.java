package com.koma.client.profiles;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.koma.client.KomaClient;
import com.koma.client.config.ConfigManager;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleManager;
import com.koma.client.hud.HudLayoutPreset;
import com.koma.client.hud.NotificationManager;
import com.koma.client.render.ThemeManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProfileManager {

    public static class ProfileData {
        public String name;
        public String themeId;
        public Map<String, Boolean> moduleStates = new LinkedHashMap<String, Boolean>();
        public String hudPreset;

        public ProfileData(String name, String themeId, String hudPreset) {
            this.name = name;
            this.themeId = themeId;
            this.hudPreset = hudPreset;
        }
    }

    private final ConfigManager configManager;
    private final ModuleManager moduleManager;
    private final ThemeManager themeManager;

    private final Map<String, ProfileData> profiles = new LinkedHashMap<String, ProfileData>();
    private String activeProfileName = "KOMA DEFAULT";
    private String defaultProfileName = "KOMA DEFAULT";

    public ProfileManager(ConfigManager configManager, ModuleManager moduleManager, ThemeManager themeManager) {
        this.configManager = configManager;
        this.moduleManager = moduleManager;
        this.themeManager = themeManager;
    }

    public void ensureDefaultProfiles() {
        if (!profiles.containsKey("KOMA DEFAULT")) {
            profiles.put("KOMA DEFAULT", new ProfileData("KOMA DEFAULT", "purple-void", "KOMA PvP"));
        }
        if (!profiles.containsKey("KOMA BEDWARS")) {
            profiles.put("KOMA BEDWARS", new ProfileData("KOMA BEDWARS", "neon-violet", "KOMA BedWars"));
        }
        if (!profiles.containsKey("KOMA PVP")) {
            profiles.put("KOMA PVP", new ProfileData("KOMA PVP", "purple-void", "KOMA PvP"));
        }
        if (!profiles.containsKey("KOMA MINIMAL")) {
            profiles.put("KOMA MINIMAL", new ProfileData("KOMA MINIMAL", "minimal-purple", "KOMA Minimal"));
        }
    }

    public List<ProfileData> getProfiles() {
        return Collections.unmodifiableList(new ArrayList<ProfileData>(profiles.values()));
    }

    public String getActiveProfileName() {
        return activeProfileName;
    }

    public String getDefaultProfileName() {
        return defaultProfileName;
    }

    public void setDefaultProfile(String name) {
        if (profiles.containsKey(name)) {
            this.defaultProfileName = name;
        }
    }

    public void activateProfile(String name) {
        ProfileData target = profiles.get(name);
        if (target == null) {
            return;
        }
        this.activeProfileName = target.name;
        this.themeManager.setActiveThemeId(target.themeId);
        if (target.hudPreset != null) {
            HudLayoutPreset.applyPreset(target.hudPreset, moduleManager);
        }
        for (Map.Entry<String, Boolean> entry : target.moduleStates.entrySet()) {
            Module m = moduleManager.getById(entry.getKey());
            if (m != null) {
                m.setEnabled(entry.getValue(), false);
            }
        }
        if (KomaClient.getInstance() != null && KomaClient.getInstance().getNotificationManager() != null) {
            KomaClient.getInstance().getNotificationManager().push("Profile Changed", target.name, NotificationManager.Type.PROFILE);
        }
    }

    public boolean createProfile(String name) {
        String clean = name != null ? name.trim().toUpperCase() : "";
        if (clean.length() < 2 || profiles.containsKey(clean)) {
            return false;
        }
        ProfileData data = new ProfileData(clean, themeManager.getActiveThemeId(), "KOMA PvP");
        for (Module m : moduleManager.getModules()) {
            data.moduleStates.put(m.getId(), m.isEnabled());
        }
        profiles.put(clean, data);
        return true;
    }

    public boolean duplicateProfile(String sourceName) {
        ProfileData src = profiles.get(sourceName);
        if (src == null) {
            return false;
        }
        String newName = sourceName + " COPY";
        int idx = 2;
        while (profiles.containsKey(newName)) {
            newName = sourceName + " COPY " + idx++;
        }
        ProfileData copy = new ProfileData(newName, src.themeId, src.hudPreset);
        copy.moduleStates.putAll(src.moduleStates);
        profiles.put(newName, copy);
        return true;
    }

    public boolean renameProfile(String oldName, String newName) {
        String clean = newName != null ? newName.trim().toUpperCase() : "";
        if (!profiles.containsKey(oldName) || clean.length() < 2 || profiles.containsKey(clean)) {
            return false;
        }
        ProfileData data = profiles.remove(oldName);
        data.name = clean;
        profiles.put(clean, data);
        if (activeProfileName.equals(oldName)) activeProfileName = clean;
        if (defaultProfileName.equals(oldName)) defaultProfileName = clean;
        return true;
    }

    public boolean deleteProfile(String name) {
        if (profiles.size() <= 1 || "KOMA DEFAULT".equals(name)) {
            return false;
        }
        boolean removed = profiles.remove(name) != null;
        if (removed && activeProfileName.equals(name)) {
            activateProfile("KOMA DEFAULT");
        }
        return removed;
    }

    public boolean exportProfile(String name) {
        ProfileData data = profiles.get(name);
        if (data == null) {
            return false;
        }
        JsonObject obj = serializeProfile(data);
        boolean ok = configManager.exportProfileJson("profile_" + name, obj);
        if (ok && KomaClient.getInstance() != null) {
            KomaClient.getInstance().getNotificationManager().push("Configuration Exported", name, NotificationManager.Type.INFO);
        }
        return ok;
    }

    private JsonObject serializeProfile(ProfileData data) {
        JsonObject obj = new JsonObject();
        obj.addProperty("name", data.name);
        obj.addProperty("themeId", data.themeId);
        obj.addProperty("hudPreset", data.hudPreset);
        JsonObject states = new JsonObject();
        for (Map.Entry<String, Boolean> e : data.moduleStates.entrySet()) {
            states.addProperty(e.getKey(), e.getValue());
        }
        obj.add("modules", states);
        return obj;
    }

    public JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("active", activeProfileName);
        root.addProperty("default", defaultProfileName);
        JsonObject map = new JsonObject();
        for (ProfileData data : profiles.values()) {
            map.add(data.name, serializeProfile(data));
        }
        root.add("profiles", map);
        return root;
    }

    public void fromJson(JsonObject root) {
        if (root.has("active")) activeProfileName = root.get("active").getAsString();
        if (root.has("default")) defaultProfileName = root.get("default").getAsString();
        if (root.has("profiles") && root.get("profiles").isJsonObject()) {
            profiles.clear();
            JsonObject map = root.getAsJsonObject("profiles");
            for (Map.Entry<String, JsonElement> entry : map.entrySet()) {
                if (!entry.getValue().isJsonObject()) continue;
                JsonObject p = entry.getValue().getAsJsonObject();
                String name = p.has("name") ? p.get("name").getAsString() : entry.getKey();
                String themeId = p.has("themeId") ? p.get("themeId").getAsString() : "purple-void";
                String hudPreset = p.has("hudPreset") ? p.get("hudPreset").getAsString() : "KOMA PvP";
                ProfileData data = new ProfileData(name, themeId, hudPreset);
                if (p.has("modules") && p.get("modules").isJsonObject()) {
                    for (Map.Entry<String, JsonElement> m : p.getAsJsonObject("modules").entrySet()) {
                        data.moduleStates.put(m.getKey(), m.getValue().getAsBoolean());
                    }
                }
                profiles.put(name, data);
            }
        }
        ensureDefaultProfiles();
    }
}
