package com.koma.client.modules.combat;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class DurabilityHudModule extends Module {

    public DurabilityHudModule() {
        super("durability", "Durability HUD", "Held item remaining durability synced with real inventory", ModuleCategory.COMBAT_HUD, false, new HudPosition(370, 210));
    }

    @Override
    public int getWidth() {
        return 76;
    }

    @Override
    public int getHeight() {
        return 24;
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        ItemStack stack = preview ? new ItemStack(Items.diamond_sword) : (mc.thePlayer != null ? mc.thePlayer.getHeldItem() : null);
        if (stack == null || !stack.isItemStackDamageable()) {
            if (!preview) return;
        }

        int max = stack != null ? stack.getMaxDamage() : 1561;
        int rem = stack != null ? (max - stack.getItemDamage()) : 1420;
        int pct = max > 0 ? (int) ((rem / (float) max) * 100.0F) : 100;

        HudPosition pos = getPosition();
        RenderUtils.drawHudCard(0, 0, getWidth(), getHeight(), pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);

        if (stack != null) {
            RenderHelper.enableGUIStandardItemLighting();
            mc.getRenderItem().renderItemAndEffectIntoGUI(stack, 5, 4);
            RenderHelper.disableStandardItemLighting();
        }
        int color = pct < 20 ? KomaConstants.COLOR_DANGER : (pct < 45 ? KomaConstants.COLOR_WARNING : pos.textColor);
        RenderUtils.drawString(rem + "/" + max, 24, 4, color, pos.drawShadow);
        RenderUtils.drawString(pct + "%", 24, 13, KomaConstants.COLOR_LIGHT_VIOLET, false);
    }
}
