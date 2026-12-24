package com.koma.client.modules.bedwars;

import com.koma.client.core.KomaConstants;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.hud.HudPosition;
import com.koma.client.render.RenderUtils;

import java.util.ArrayList;
import java.util.List;

public class TeamStatusModule extends Module {

    public TeamStatusModule() {
        super("bw_teams", "Team Status", "Shows visible BedWars team beds & status from scoreboard", ModuleCategory.BEDWARS, false, new HudPosition(365, 8));
    }

    @Override
    public int getWidth() {
        return 96;
    }

    @Override
    public int getHeight() {
        return 54;
    }

    @Override
    public void renderHud(float partialTicks, boolean preview) {
        List<BedWarsScoreboardParser.TeamEntry> entries;
        if (preview) {
            entries = new ArrayList<BedWarsScoreboardParser.TeamEntry>();
            entries.add(new BedWarsScoreboardParser.TeamEntry("Red", "BED", 0xFFEF4444));
            entries.add(new BedWarsScoreboardParser.TeamEntry("Blue", "BED", 0xFF3B82F6));
            entries.add(new BedWarsScoreboardParser.TeamEntry("Green", "NO BED", 0xFF22C55E));
            entries.add(new BedWarsScoreboardParser.TeamEntry("Yellow", "ELIM", 0xFFEAB308));
        } else {
            entries = BedWarsScoreboardParser.parseVisibleTeams(BedWarsScoreboardParser.getSidebarLines());
            if (entries.isEmpty()) return;
        }

        float h = Math.max(24, entries.size() * 11 + 16);
        HudPosition pos = getPosition();
        RenderUtils.drawHudCard(0, 0, getWidth(), h, pos.bgColor, pos.opacity, pos.drawBackground, pos.drawBorder, KomaConstants.COLOR_BORDER);
        RenderUtils.drawString("TEAMS", 6, 4, KomaConstants.COLOR_LIGHT_VIOLET, true);

        float y = 15;
        for (BedWarsScoreboardParser.TeamEntry entry : entries) {
            RenderUtils.drawRect(6, y + 1, 10, y + 7, entry.color);
            RenderUtils.drawString(entry.teamName, 14, y, pos.textColor, false);
            int sw = RenderUtils.getStringWidth(entry.status);
            int sc = "ELIM".equals(entry.status) ? KomaConstants.COLOR_DANGER : ("NO BED".equals(entry.status) ? KomaConstants.COLOR_WARNING : KomaConstants.COLOR_SUCCESS);
            RenderUtils.drawString(entry.status, getWidth() - sw - 6, y, sc, false);
            y += 11;
        }
    }
}
