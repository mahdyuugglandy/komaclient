package com.koma.client;

import com.koma.client.config.ConfigManager;
import com.koma.client.core.KomaConstants;
import com.koma.client.core.ModuleManager;
import com.koma.client.events.KomaEventHandler;
import com.koma.client.hud.NotificationManager;
import com.koma.client.keybinds.KeybindManager;
import com.koma.client.profiles.ProfileManager;
import com.koma.client.render.ThemeManager;
import com.koma.client.utils.LoggerUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import java.io.File;

@Mod(
        modid = KomaConstants.MOD_ID,
        name = KomaConstants.MOD_NAME,
        version = KomaConstants.VERSION,
        acceptedMinecraftVersions = "[1.8.9]",
        clientSideOnly = true
)
public class KomaClient {

    private static KomaClient instance;

    private ConfigManager configManager;
    private ThemeManager themeManager;
    private ModuleManager moduleManager;
    private KeybindManager keybindManager;
    private ProfileManager profileManager;
    private NotificationManager notificationManager;
    private KomaEventHandler eventHandler;

    private boolean hudVisible = true;
    private boolean shutdownHookRegistered = false;

    public KomaClient() {
        instance = this;
    }

    public static KomaClient getInstance() {
        return instance;
    }

    @EventHandler
    public void onPreInit(FMLPreInitializationEvent event) {
        LoggerUtils.info("Initializing " + KomaConstants.MOD_NAME + " v" + KomaConstants.VERSION + " - " + KomaConstants.TAGLINE);
        File configRoot = new File(event.getModConfigurationDirectory(), "koma");
        this.configManager = new ConfigManager(configRoot);
        this.themeManager = new ThemeManager();
        this.notificationManager = new NotificationManager();
        this.moduleManager = new ModuleManager();
        this.keybindManager = new KeybindManager();
        this.profileManager = new ProfileManager(this.configManager, this.moduleManager, this.themeManager);
    }

    @EventHandler
    public void onInit(FMLInitializationEvent event) {
        this.moduleManager.registerDefaults();
        this.keybindManager.registerKeybinds(this.moduleManager);

        // Load persisted configs safely; malformed files never crash the game
        this.configManager.loadAll(this.moduleManager, this.themeManager, this.keybindManager, this.profileManager);
        this.profileManager.ensureDefaultProfiles();

        this.eventHandler = new KomaEventHandler(this);
        MinecraftForge.EVENT_BUS.register(this.eventHandler);

        registerShutdownHook();
        LoggerUtils.info("KOMA CLIENT ready. Press Right Shift in-game to open Click GUI.");
    }

    private void registerShutdownHook() {
        if (shutdownHookRegistered) {
            return;
        }
        shutdownHookRegistered = true;
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    saveAllConfigs();
                } catch (Throwable t) {
                    LoggerUtils.error("Failed saving configuration during shutdown", t);
                }
            }
        }, "KOMA-Config-Shutdown"));
    }

    public void saveAllConfigs() {
        if (configManager != null) {
            configManager.saveAll(moduleManager, themeManager, keybindManager, profileManager);
        }
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public ThemeManager getThemeManager() {
        return themeManager;
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }

    public KeybindManager getKeybindManager() {
        return keybindManager;
    }

    public ProfileManager getProfileManager() {
        return profileManager;
    }

    public NotificationManager getNotificationManager() {
        return notificationManager;
    }

    public boolean isHudVisible() {
        return hudVisible;
    }

    public void setHudVisible(boolean hudVisible) {
        this.hudVisible = hudVisible;
    }

    public void toggleHudVisible() {
        this.hudVisible = !this.hudVisible;
        if (notificationManager != null) {
            notificationManager.push(
                    this.hudVisible ? "HUD Enabled" : "HUD Hidden",
                    this.hudVisible ? "All active KOMA modules are visible." : "Press Right Alt to show HUD again.",
                    this.hudVisible ? NotificationManager.Type.ENABLE : NotificationManager.Type.DISABLE
            );
        }
    }
}
