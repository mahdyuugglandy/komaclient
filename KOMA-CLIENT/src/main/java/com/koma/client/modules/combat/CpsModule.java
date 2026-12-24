package com.koma.client.modules.combat;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;

import java.util.Iterator;
import java.util.LinkedList;

/**
 * Manual-only CPS display counter. Tracks real player clicks within the trailing 1000ms window.
 * Never generates, modifies, or automates clicks.
 */
public class CpsModule extends Module {

    private final Setting showRight = addSetting(Setting.bool("showRight", "Show Right CPS", "Display RMB clicks per second", true));
    private final Setting showPeak = addSetting(Setting.bool("showPeak", "Show Peak CPS", "Display session peak manual CPS", false));

    private final LinkedList<Long> leftClicks = new LinkedList<Long>();
    private final LinkedList<Long> rightClicks = new LinkedList<Long>();
    private int peakCps = 0;

    public CpsModule() {
        super("cps", "CPS Counter", "Manual-only Left, Right & Peak CPS display", ModuleCategory.COMBAT_HUD, true, new HudPosition(8, 48));
    }

    @Override
    public int getWidth() {
        return showRight.getBool() ? 78 : 56;
    }

    @Override
    public int getHeight() {
        return showPeak.getBool() ? 26 : 16;
    }

    @Override
    public void onLeftClick() {
        leftClicks.addLast(System.currentTimeMillis());
    }

    @Override
    public void onRightClick() {
        rightClicks.addLast(System.currentTimeMillis());
    }

    private int pruneAndCount(LinkedList<Long> list, long now) {
        Iterator<Long> it = list.iterator();
        while (it.hasNext()) {
            if (now - it.next() > 1000L) {
                it.remove();
            } else {
                break;
            }
        }
        return list.size();
    }

    public int getLeftCps() {
        return pruneAndCount(leftClicks, System.currentTimeMillis());
    }

    public int getRightCps() {
        return pruneAndCount(rightClicks, System.currentTimeMillis());
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        int l = preview ? 9 : getLeftCps();
        int r = preview ? 4 : getRightCps();
        if (Math.max(l, r) > peakCps) {
            peakCps = Math.max(l, r);
        }

        HudPosition pos = getPosition();
        RenderUtils.drawHudCard(0, 0, getWidth(), getHeight(), pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);
        String text = showRight.getBool() ? (l + " | " + r + " CPS") : (l + " CPS");
        RenderUtils.drawString(text, 6, 4, pos.textColor, pos.drawShadow);
        if (showPeak.getBool()) {
            RenderUtils.drawString("PEAK " + (preview ? 12 : peakCps), 6, 15, KomaConstants.COLOR_LIGHT_VIOLET, false);
        }
    }
}
