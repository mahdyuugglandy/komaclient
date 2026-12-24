package com.koma.client.modules.combat;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class ArmorHudModule extends Module {

    private final Setting showPercent = addSetting(Setting.bool("showPercent", "Show Durability %", "Display percentage next to armor icon", true));
    private final Setting lowWarn = addSetting(Setting.number("lowWarn", "Low Warning %", "Turn durability red below threshold", 25, 5, 50, 5));

    public ArmorHudModule() {
        super("armor", "Armor HUD", "Equipped armor icons with live durability percentage", ModuleCategory.COMBAT_HUD, true, new HudPosition(380, 160));
    }

    @Override
    public int getWidth() {
        return showPercent.getBool() ? 58 : 26;
    }

    @Override
    public int getHeight() {
        return 74;
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        HudPosition pos = getPosition();
        RenderUtils.drawHudCard(0, 0, getWidth(), getHeight(), pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);

        ItemStack[] stacks;
        if (preview || mc.thePlayer == null) {
            stacks = new ItemStack[]{
                    new ItemStack(Items.diamond_boots),
                    new ItemStack(Items.diamond_leggings),
                    new ItemStack(Items.diamond_chestplate),
                    new ItemStack(Items.diamond_helmet)
            };
        } else {
            stacks = mc.thePlayer.inventory.armorInventory;
        }

        RenderHelper.enableGUIStandardItemLighting();
        int row = 0;
        for (int i = 3; i >= 0; i--) {
            ItemStack stack = stacks[i];
            if (stack == null) {
                continue;
            }
            int y = 4 + row * 17;
            mc.getRenderItem().renderItemAndEffectIntoGUI(stack, 5, y);
            if (showPercent.getBool() && stack.isItemStackDamageable()) {
                int max = stack.getMaxDamage();
                int rem = max - stack.getItemDamage();
                int pct = max > 0 ? Math.max(0, Math.min(100, (int) ((rem / (float) max) * 100.0F))) : 100;
                int c = pct <= lowWarn.getNumber() ? KomaConstants.COLOR_DANGER : (pct <= 50 ? KomaConstants.COLOR_WARNING : pos.textColor);
                RenderUtils.drawString(pct + "%", 24, y + 4, c, pos.drawShadow);
            }
            row++;
        }
        RenderHelper.disableStandardItemLighting();
    }
}
