package com.koma.client.events;

import com.koma.client.KomaClient;
import com.koma.client.core.Module;
import com.koma.client.gui.GuiHudEditor;
import com.koma.client.gui.GuiKomaClickGui;
import com.koma.client.modules.visuals.CustomCrosshairModule;
import com.koma.client.render.RenderUtils;
import com.koma.client.utils.ChatColorUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

import java.util.Map;

public class KomaEventHandler {

    private final KomaClient client;
    private final Minecraft mc = Minecraft.getMinecraft();

    public KomaEventHandler(KomaClient client) {
        this.client = client;
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (mc.currentScreen != null) {
            return;
        }
        if (client.getKeybindManager().getOpenGuiKey().isPressed()) {
            mc.displayGuiScreen(new GuiKomaClickGui(client));
            return;
        }
        if (client.getKeybindManager().getToggleHudKey().isPressed()) {
            client.toggleHudVisible();
            return;
        }
        if (client.getKeybindManager().getHudEditorKey().isPressed()) {
            mc.displayGuiScreen(new GuiHudEditor(client, null));
            return;
        }
        for (Map.Entry<String, KeyBinding> entry : client.getKeybindManager().getAllModuleKeys().entrySet()) {
            if (entry.getValue().isPressed()) {
                Module module = client.getModuleManager().getById(entry.getKey());
                if (module != null) {
                    module.toggle();
                    client.saveAllConfigs();
                }
            }
        }
    }

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        if (mc.currentScreen != null) {
            return;
        }
        int button = Mouse.getEventButton();
        boolean pressed = Mouse.getEventButtonState();
        if (!pressed) {
            return;
        }
        if (button == 0) {
            for (Module m : client.getModuleManager().getEnabledModules()) {
                m.onLeftClick();
            }
        } else if (button == 1) {
            for (Module m : client.getModuleManager().getEnabledModules()) {
                m.onRightClick();
            }
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.theWorld == null || mc.thePlayer == null) {
            return;
        }
        for (Module m : client.getModuleManager().getEnabledModules()) {
            m.onTick();
        }
    }

    @SubscribeEvent
    public void onAttackEntity(AttackEntityEvent event) {
        if (mc.thePlayer == null || event.entityPlayer == null) {
            return;
        }
        if (event.entityPlayer.getEntityId() == mc.thePlayer.getEntityId() && event.target != null) {
            for (Module m : client.getModuleManager().getEnabledModules()) {
                m.onPlayerAttack(event.target.getEntityId());
            }
        }
    }

    @SubscribeEvent
    public void onChatReceived(ClientChatReceivedEvent event) {
        if (event.message == null) {
            return;
        }
        String text = ChatColorUtils.stripColor(event.message.getUnformattedText());
        for (Module m : client.getModuleManager().getEnabledModules()) {
            m.onChatMessage(text);
        }
    }

    @SubscribeEvent
    public void onRenderOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS) {
            Module crosshair = client.getModuleManager().getById("crosshair");
            if (crosshair instanceof CustomCrosshairModule && crosshair.isEnabled()) {
                event.setCanceled(true);
                ((CustomCrosshairModule) crosshair).renderCrosshair(event.resolution);
            }
        }
    }

    @SubscribeEvent
    public void onRenderOverlayPost(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT) {
            return;
        }
        if (mc.gameSettings.showDebugInfo || mc.currentScreen instanceof GuiHudEditor) {
            return;
        }

        if (client.isHudVisible()) {
            for (Module m : client.getModuleManager().getEnabledModules()) {
                if ("hit_feedback".equals(m.getId())) {
                    m.renderHud(event.partialTicks, false);
                    continue;
                }
                if (!m.isHudElement()) {
                    continue;
                }
                GlStateManager.pushMatrix();
                GlStateManager.translate(m.getPosition().x, m.getPosition().y, 0.0F);
                GlStateManager.scale(m.getPosition().scale, m.getPosition().scale, 1.0F);
                m.renderHud(event.partialTicks, false);
                GlStateManager.popMatrix();
            }

            if (client.getThemeManager().isShowLogoInHud()) {
                ScaledResolution sr = event.resolution;
                float lx = sr.getScaledWidth() - 32.0F;
                float ly = sr.getScaledHeight() - 34.0F;
                RenderUtils.drawKomaLogo(lx, ly, 20.0F, client.getThemeManager().getAccentColor(), client.getThemeManager().getActiveTheme().accentLight);
                RenderUtils.drawString("KOMA", lx - 1.0F, ly + 22.0F, 0xBBF8F5FF, true);
            }
        }

        client.getNotificationManager().render();
    }
}
