package com.koma.client.modules.combat;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;
import com.koma.client.utils.MathUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;

/**
 * Displays info ONLY for the entity directly under the player's normal crosshair (mc.objectMouseOver).
 * Never scans hidden entities, walls, or out-of-sight players.
 */
public class TargetHudModule extends Module {

    private final Setting showDistance = addSetting(Setting.bool("showDistance", "Show Distance", "Approximate distance to crosshair target", true));

    public TargetHudModule() {
        super("target_hud", "Target HUD", "Shows visible entity directly under crosshair only", ModuleCategory.COMBAT_HUD, true, new HudPosition(180, 175));
    }

    @Override
    public int getWidth() {
        return 126;
    }

    @Override
    public int getHeight() {
        return 34;
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        String name = "TargetPlayer";
        float health = 16.0F;
        float maxHealth = 20.0F;
        float dist = 3.1F;

        if (!preview) {
            if (mc.objectMouseOver == null || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY) {
                return;
            }
            Entity target = mc.objectMouseOver.entityHit;
            if (!(target instanceof EntityLivingBase) || mc.thePlayer == null || !mc.thePlayer.canEntityBeSeen(target)) {
                return;
            }
            EntityLivingBase living = (EntityLivingBase) target;
            name = living.getName();
            health = Math.max(0.0F, living.getHealth());
            maxHealth = Math.max(1.0F, living.getMaxHealth());
            dist = mc.thePlayer.getDistanceToEntity(living);
        }

        HudPosition pos = getPosition();
        float w = getWidth();
        RenderUtils.drawHudCard(0, 0, w, getHeight(), pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);

        RenderUtils.drawString(name, 8, 5, pos.textColor, pos.drawShadow);
        if (showDistance.getBool()) {
            String ds = String.format("%.1fm", dist);
            RenderUtils.drawString(ds, w - RenderUtils.getStringWidth(ds) - 8, 5, KomaConstants.COLOR_MUTED, false);
        }

        float pct = MathUtils.clamp(health / maxHealth, 0.0F, 1.0F);
        float barX = 8;
        float barY = 19;
        float barW = w - 16;
        RenderUtils.drawRoundedRect(barX, barY, barW, 8, 2.5F, 0x66090610);
        RenderUtils.drawRoundedRect(barX, barY, Math.max(4, barW * pct), 8, 2.5F, KomaConstants.COLOR_ELECTRIC);
        String hpText = String.format("%.1f / %.0f HP", health, maxHealth);
        RenderUtils.drawString(hpText, barX + 4, barY, KomaConstants.COLOR_WHITE, true);
    }
}
