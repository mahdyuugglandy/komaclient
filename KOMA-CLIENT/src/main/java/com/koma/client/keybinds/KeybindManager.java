package com.koma.client.keybinds;

import com.koma.client.core.Module;
import com.koma.client.core.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KeybindManager {

    public static final String CATEGORY = "KOMA CLIENT";

    private KeyBinding openGuiKey;
    private KeyBinding toggleHudKey;
    private KeyBinding hudEditorKey;
    private final Map<String, KeyBinding> moduleKeybinds = new HashMap<String, KeyBinding>();

    public void registerKeybinds(ModuleManager moduleManager) {
        openGuiKey = new KeyBinding("Open KOMA Menu", Keyboard.KEY_RSHIFT, CATEGORY);
        toggleHudKey = new KeyBinding("Toggle KOMA HUD", Keyboard.KEY_RMENU, CATEGORY);
        hudEditorKey = new KeyBinding("Open HUD Editor", Keyboard.KEY_RCONTROL, CATEGORY);

        ClientRegistry.registerKeyBinding(openGuiKey);
        ClientRegistry.registerKeyBinding(toggleHudKey);
        ClientRegistry.registerKeyBinding(hudEditorKey);

        for (Module m : moduleManager.getModules()) {
            KeyBinding kb = new KeyBinding("Toggle " + m.getName(), m.getDefaultKeyCode(), CATEGORY);
            ClientRegistry.registerKeyBinding(kb);
            moduleKeybinds.put(m.getId(), kb);
        }
    }

    public KeyBinding getOpenGuiKey() {
        return openGuiKey;
    }

    public KeyBinding getToggleHudKey() {
        return toggleHudKey;
    }

    public KeyBinding getHudEditorKey() {
        return hudEditorKey;
    }

    public KeyBinding getModuleKey(String moduleId) {
        return moduleKeybinds.get(moduleId);
    }

    public Map<String, KeyBinding> getAllModuleKeys() {
        return Collections.unmodifiableMap(moduleKeybinds);
    }

    public int getKeyCode(String id) {
        if ("open_gui".equals(id) && openGuiKey != null) return openGuiKey.getKeyCode();
        if ("toggle_hud".equals(id) && toggleHudKey != null) return toggleHudKey.getKeyCode();
        if ("hud_editor".equals(id) && hudEditorKey != null) return hudEditorKey.getKeyCode();
        KeyBinding kb = moduleKeybinds.get(id);
        return kb != null ? kb.getKeyCode() : 0;
    }

    public void setKeyCode(String id, int keyCode) {
        KeyBinding target = null;
        if ("open_gui".equals(id)) target = openGuiKey;
        else if ("toggle_hud".equals(id)) target = toggleHudKey;
        else if ("hud_editor".equals(id)) target = hudEditorKey;
        else target = moduleKeybinds.get(id);

        if (target != null) {
            target.setKeyCode(keyCode);
            KeyBinding.resetKeyBindingArrayAndHash();
        }
    }

    public String getKeyDisplayName(int keyCode) {
        if (keyCode == 0) {
            return "NONE";
        }
        String name = Keyboard.getKeyName(keyCode);
        return name != null ? name : "KEY_" + keyCode;
    }

    public List<String> findConflicts(String bindingId, int keyCode) {
        List<String> conflicts = new ArrayList<String>();
        if (keyCode == 0) {
            return conflicts;
        }
        Minecraft mc = Minecraft.getMinecraft();
        KeyBinding self = getBindingById(bindingId);
        if (mc.gameSettings != null && mc.gameSettings.keyBindings != null) {
            for (KeyBinding kb : mc.gameSettings.keyBindings) {
                if (kb != self && kb.getKeyCode() == keyCode) {
                    conflicts.add(kb.getKeyDescription());
                }
            }
        }
        return conflicts;
    }

    private KeyBinding getBindingById(String id) {
        if ("open_gui".equals(id)) return openGuiKey;
        if ("toggle_hud".equals(id)) return toggleHudKey;
        if ("hud_editor".equals(id)) return hudEditorKey;
        return moduleKeybinds.get(id);
    }
}
