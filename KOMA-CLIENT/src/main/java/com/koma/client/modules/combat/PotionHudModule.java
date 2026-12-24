package com.koma.client.modules.combat;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.StatCollector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class PotionHudModule extends Module {

    public PotionHudModule() {
        super("potions", "Potion HUD", "Active potion effects with name, amplifier & remaining time", ModuleCategory.COMBAT_HUD, true, new HudPosition(8, 140));
    }

    @Override
    public int getWidth() {
        return 108;
    }

    @Override
    public int getHeight() {
        if (mc.thePlayer == null) return 38;
        int count = mc.thePlayer.getActivePotionEffects().size();
        return Math.max(22, count * 19 + 8);
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        List<String[]> rows = new ArrayList<String[]>();
        if (preview || mc.thePlayer == null || mc.thePlayer.getActivePotionEffects().isEmpty()) {
            if (!preview) return;
            rows.add(new String[]{"Speed II", "0:42"});
            rows.add(new String[]{"Strength II", "0:18"});
        } else {
            Collection<PotionEffect> effects = mc.thePlayer.getActivePotionEffects();
            for (PotionEffect effect : effects) {
                Potion potion = Potion.potionTypes[effect.getPotionID()];
                String name = StatCollector.translateToLocal(potion != null ? potion.getName() : effect.getEffectName());
                if (effect.getAmplifier() == 1) name += " II";
                else if (effect.getAmplifier() == 2) name += " III";
                else if (effect.getAmplifier() > 2) name += " " + (effect.getAmplifier() + 1);
                String duration = Potion.getDurationString(effect);
                rows.add(new String[]{name, duration});
            }
        }

        HudPosition pos = getPosition();
        float h = Math.max(22, rows.size() * 18 + 8);
        RenderUtils.drawHudCard(0, 0, getWidth(), h, pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);

        float y = 5;
        for (String[] row : rows) {
            RenderUtils.drawString(row[0], 6, y, pos.textColor, pos.drawShadow);
            RenderUtils.drawString(row[1], 6, y + 9, KomaConstants.COLOR_LIGHT_VIOLET, false);
            y += 18;
        }
    }
}
