package com.koma.client.modules.bedwars;

import com.koma.client.utils.ChatColorUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Reads ONLY the visible sidebar scoreboard lines sent to the player by the server.
 * Configurable keyword matching keeps compatibility across different BedWars servers.
 */
public final class BedWarsScoreboardParser {

    public static class TeamEntry {
        public final String teamName;
        public final String status;
        public final int color;

        public TeamEntry(String teamName, String status, int color) {
            this.teamName = teamName;
            this.status = status;
            this.color = color;
        }
    }

    private BedWarsScoreboardParser() {
    }

    public static String getSidebarTitle() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) return "";
        Scoreboard sb = mc.theWorld.getScoreboard();
        if (sb == null) return "";
        ScoreObjective obj = sb.getObjectiveInDisplaySlot(1);
        return obj != null ? ChatColorUtils.stripColor(obj.getDisplayName()) : "";
    }

    public static List<String> getSidebarLines() {
        List<String> lines = new ArrayList<String>();
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) return lines;
        Scoreboard sb = mc.theWorld.getScoreboard();
        if (sb == null) return lines;
        ScoreObjective obj = sb.getObjectiveInDisplaySlot(1);
        if (obj == null) return lines;

        Collection<Score> scores = sb.getSortedScores(obj);
        List<Score> list = new ArrayList<Score>(scores);
        Collections.sort(list, new Comparator<Score>() {
            @Override
            public int compare(Score a, Score b) {
                return Integer.compare(b.getScorePoints(), a.getScorePoints());
            }
        });

        for (Score score : list) {
            String playerName = score.getPlayerName();
            if (playerName == null || playerName.startsWith("#")) continue;
            ScorePlayerTeam team = sb.getPlayersTeam(playerName);
            String full = ScorePlayerTeam.formatPlayerName(team, playerName);
            lines.add(ChatColorUtils.stripColor(full).trim());
        }
        return lines;
    }

    public static boolean isBedWarsMatch(String keyword) {
        String title = getSidebarTitle().toLowerCase();
        String kw = (keyword != null && keyword.trim().length() > 0) ? keyword.trim().toLowerCase() : "bed";
        return title.contains(kw);
    }

    public static List<TeamEntry> parseVisibleTeams(List<String> lines) {
        List<TeamEntry> teams = new ArrayList<TeamEntry>();
        String[][] defs = new String[][]{
                {"Red", "R "},
                {"Blue", "B "},
                {"Green", "G "},
                {"Yellow", "Y "},
                {"Aqua", "A "},
                {"White", "W "},
                {"Pink", "P "},
                {"Gray", "S "}
        };
        int[] colors = new int[]{
                0xFFEF4444, 0xFF3B82F6, 0xFF22C55E, 0xFFEAB308,
                0xFF06B6D4, 0xFFF8FAFC, 0xFFEC4899, 0xFF94A3B8
        };

        for (String line : lines) {
            for (int i = 0; i < defs.length; i++) {
                if (line.startsWith(defs[i][1]) || line.toLowerCase().contains(defs[i][0].toLowerCase())) {
                    String status = "ACTIVE";
                    if (line.contains("\u2717") || line.toLowerCase().contains("dead") || line.toLowerCase().contains("out")) {
                        status = "ELIM";
                    } else if (line.matches(".*\\b[1-4]\\b.*")) {
                        status = "NO BED";
                    }
                    teams.add(new TeamEntry(defs[i][0], status, colors[i]));
                    break;
                }
            }
        }
        return teams;
    }
}
