package com.koma.client.modules.bedwars;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;

import java.util.List;

public class BedWarsStatusModule extends Module {

    private final Setting titleKeyword = addSetting(Setting.string("titleKeyword", "Scoreboard Keyword", "Word used to detect BedWars scoreboard", "BED"));
    private String matchState = "Waiting";
    private String ownTeam = "Unknown";
    private String timerText = "--:--";

    public BedWarsStatusModule() {
        super("bw_status", "BedWars Status HUD", "Visible match state, own team & timer from scoreboard", ModuleCategory.BEDWARS, true, new HudPosition(8, 30));
    }

    @Override
    public int getWidth() {
        return 116;
    }

    @Override
    public int getHeight() {
        return 46;
    }

    @Override
    public void onTick() {
        if (!BedWarsScoreboardParser.isBedWarsMatch(titleKeyword.getString())) {
            matchState = "Lobby";
            ownTeam = "-";
            timerText = "--:--";
            return;
        }
        matchState = "In Match";
        List<String> lines = BedWarsScoreboardParser.getSidebarLines();
        for (String line : lines) {
            if (line.toLowerCase().contains("you")) {
                ownTeam = line.replace("YOU", "").trim();
            }
            if (line.matches(".*\\d{1,2}:\\d{2}.*")) {
                timerText = line.replaceAll("[^0-9:]", "");
            }
        }
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        HudPosition pos = getPosition();
        RenderUtils.drawHudCard(0, 0, getWidth(), getHeight(), pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);
        RenderUtils.drawString("BEDWARS", 6, 4, KomaConstants.COLOR_LIGHT_VIOLET, true);
        RenderUtils.drawString("State: " + (preview ? "In Match" : matchState), 6, 15, pos.textColor, pos.drawShadow);
        RenderUtils.drawString("Team: " + (preview ? "Blue" : ownTeam), 6, 25, pos.textColor, false);
        RenderUtils.drawString("Next: " + (preview ? "02:45" : timerText), 6, 35, KomaConstants.COLOR_MUTED, false);
    }
}
