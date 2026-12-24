package com.koma.client.modules.bedwars;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class BedWarsResourceModule extends Module {

    public BedWarsResourceModule() {
        super("bw_resources", "Resource Counter", "Counts Iron, Gold, Diamond & Emerald in real inventory", ModuleCategory.BEDWARS, true, new HudPosition(8, 88));
    }

    @Override
    public int getWidth() {
        return 104;
    }

    @Override
    public int getHeight() {
        return 48;
    }

    public int countItem(Item target) {
        if (mc.thePlayer == null || mc.thePlayer.inventory == null) return 0;
        int total = 0;
        for (ItemStack stack : mc.thePlayer.inventory.mainInventory) {
            if (stack != null && stack.getItem() == target) {
                total += stack.stackSize;
            }
        }
        return total;
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        int iron = preview ? 48 : countItem(Items.iron_ingot);
        int gold = preview ? 12 : countItem(Items.gold_ingot);
        int diamond = preview ? 4 : countItem(Items.diamond);
        int emerald = preview ? 2 : countItem(Items.emerald);

        HudPosition pos = getPosition();
        RenderUtils.drawHudCard(0, 0, getWidth(), getHeight(), pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);
        RenderUtils.drawString("Iron:    " + iron, 6, 5, 0xFFE2E8F0, pos.drawShadow);
        RenderUtils.drawString("Gold:    " + gold, 6, 15, 0xFFFACC15, pos.drawShadow);
        RenderUtils.drawString("Diamond: " + diamond, 6, 25, 0xFF38BDF8, pos.drawShadow);
        RenderUtils.drawString("Emerald: " + emerald, 6, 35, 0xFF4ADE80, pos.drawShadow);
    }
}
