package com.koma.client.modules.bedwars;

import com.koma.client.KomaClient;
import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;
import net.minecraft.init.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Read-only BedWars shopping planner. Compares desired item costs against player's real inventory.
 * Does NOT click menus, open shops, or purchase items automatically.
 */
public class QuickBuyPlannerModule extends Module {

    public static class PlanItem {
        public final String name;
        public final String category;
        public final String currency;
        public final int cost;
        public boolean selected;

        public PlanItem(String name, String category, String currency, int cost, boolean selected) {
            this.name = name;
            this.category = category;
            this.currency = currency;
            this.cost = cost;
            this.selected = selected;
        }
    }

    private final List<PlanItem> items = new ArrayList<PlanItem>();

    public QuickBuyPlannerModule() {
        super("bw_planner", "Quick Buy Planner", "Read-only BedWars resource goal calculator (no auto-buy)", ModuleCategory.BEDWARS, false, new HudPosition(8, 198));
        items.add(new PlanItem("Wool (16x)", "Blocks", "Iron", 4, true));
        items.add(new PlanItem("Stone Sword", "Melee", "Iron", 10, true));
        items.add(new PlanItem("Iron Armor", "Armor", "Gold", 12, true));
        items.add(new PlanItem("Golden Apple", "Utility", "Gold", 3, false));
        items.add(new PlanItem("Fireball", "Utility", "Iron", 40, false));
        items.add(new PlanItem("Ender Pearl", "Utility", "Emerald", 4, false));
        items.add(new PlanItem("Diamond Armor", "Armor", "Emerald", 6, false));
        items.add(new PlanItem("Sharpness I", "Upgrade", "Diamond", 4, false));
    }

    public List<PlanItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void toggleItem(String name) {
        for (PlanItem item : items) {
            if (item.name.equals(name)) {
                item.selected = !item.selected;
                break;
            }
        }
    }

    @Override
    public int getWidth() {
        return 118;
    }

    @Override
    public int getHeight() {
        return 48;
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        int needIron = 0, needGold = 0, needDia = 0, needEm = 0;
        for (PlanItem item : items) {
            if (!item.selected) continue;
            if ("Iron".equals(item.currency)) needIron += item.cost;
            else if ("Gold".equals(item.currency)) needGold += item.cost;
            else if ("Diamond".equals(item.currency)) needDia += item.cost;
            else if ("Emerald".equals(item.currency)) needEm += item.cost;
        }

        BedWarsResourceModule res = (BedWarsResourceModule) KomaClient.getInstance().getModuleManager().getById("bw_resources");
        int haveIron = preview || res == null ? 8 : res.countItem(Items.iron_ingot);
        int haveGold = preview || res == null ? 10 : res.countItem(Items.gold_ingot);
        int haveDia = preview || res == null ? 0 : res.countItem(Items.diamond);
        int haveEm = preview || res == null ? 0 : res.countItem(Items.emerald);

        HudPosition pos = getPosition();
        RenderUtils.drawHudCard(0, 0, getWidth(), getHeight(), pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);
        RenderUtils.drawString("BUY PLAN", 6, 4, KomaConstants.COLOR_LIGHT_VIOLET, true);
        RenderUtils.drawString("Iron: " + haveIron + "/" + needIron, 6, 15, haveIron >= needIron ? KomaConstants.COLOR_SUCCESS : pos.textColor, false);
        RenderUtils.drawString("Gold: " + haveGold + "/" + needGold, 6, 25, haveGold >= needGold ? KomaConstants.COLOR_SUCCESS : 0xFFFACC15, false);
        RenderUtils.drawString("Dia: " + haveDia + "/" + needDia + "  Em: " + haveEm + "/" + needEm, 6, 35, 0xFF38BDF8, false);
    }
}
