package com.koma.client.modules.combat;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;
import net.minecraft.client.Minecraft;

import java.util.LinkedList;

public class FpsModule extends Module {

    private final Setting showAverage = addSetting(Setting.bool("showAverage", "Show Average", "Display rolling average FPS", true));
    private final Setting showMin = addSetting(Setting.bool("showMin", "Show Minimum", "Display minimum FPS in window", false));
    private final Setting showGraph = addSetting(Setting.bool("showGraph", "FPS Graph", "Draw mini sparkline graph", false));

    private final LinkedList<Integer> samples = new LinkedList<Integer>();
    private long lastSampleTime = 0L;

    public FpsModule() {
        super("fps", "FPS Counter", "Real-time Current, Average & Minimum FPS display", ModuleCategory.COMBAT_HUD, true, new HudPosition(8, 8));
    }

    @Override
    public int getWidth() {
        return showGraph.getBool() ? 86 : 68;
    }

    @Override
    public int getHeight() {
        int h = 16;
        if (showAverage.getBool() || showMin.getBool()) h += 10;
        if (showGraph.getBool()) h += 20;
        return h;
    }

    @Override
    public void onTick() {
        long now = System.currentTimeMillis();
        if (now - lastSampleTime >= 250L) {
            lastSampleTime = now;
            samples.addLast(Minecraft.getDebugFPS());
            while (samples.size() > 40) {
                samples.removeFirst();
            }
        }
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        int currentFps = preview ? 144 : Minecraft.getDebugFPS();
        int avg = currentFps;
        int min = currentFps;
        if (!samples.isEmpty()) {
            long sum = 0;
            min = Integer.MAX_VALUE;
            for (int v : samples) {
                sum += v;
                if (v < min) min = v;
            }
            avg = (int) (sum / samples.size());
        }

        HudPosition pos = getPosition();
        float w = getWidth();
        float h = getHeight();
        RenderUtils.drawHudCard(0, 0, w, h, pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);
        RenderUtils.drawString(currentFps + " FPS", 6, 4, pos.textColor, pos.drawShadow);

        float nextY = 14;
        if (showAverage.getBool() || showMin.getBool()) {
            StringBuilder sb = new StringBuilder();
            if (showAverage.getBool()) sb.append("AVG ").append(avg);
            if (showAverage.getBool() && showMin.getBool()) sb.append(" ");
            if (showMin.getBool()) sb.append("MIN ").append(min);
            RenderUtils.drawString(sb.toString(), 6, nextY, KomaConstants.COLOR_LIGHT_VIOLET, false);
            nextY += 10;
        }

        if (showGraph.getBool() && samples.size() > 1) {
            float graphX = 6;
            float graphW = w - 12;
            float graphH = 15;
            int max = 60;
            for (int v : samples) {
                if (v > max) max = v;
            }
            RenderUtils.drawRect(graphX, nextY, graphX + graphW, nextY + graphH, 0x33090610);
            float step = graphW / (float) Math.max(1, samples.size() - 1);
            for (int i = 0; i < samples.size(); i++) {
                float barH = (samples.get(i) / (float) max) * (graphH - 2);
                float bx = graphX + i * step;
                RenderUtils.drawRect(bx, nextY + graphH - barH - 1, bx + 1.5F, nextY + graphH - 1, KomaConstants.COLOR_ELECTRIC);
            }
        }
    }
}
