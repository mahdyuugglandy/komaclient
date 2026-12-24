package com.koma.client.modules.bedwars;

import com.koma.client.KomaClient;
import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;
import com.koma.client.hud.NotificationManager;

public class MatchNotificationsModule extends Module {

    private final Setting onStart = addSetting(Setting.bool("onStart", "Match Start", "Notify when a BedWars game starts", true));
    private final Setting onBed = addSetting(Setting.bool("onBed", "Bed Destroyed", "Notify when a bed is destroyed in chat", true));
    private final Setting onElim = addSetting(Setting.bool("onElim", "Team Eliminated", "Notify when a team is eliminated", true));
    private final Setting onEnd = addSetting(Setting.bool("onEnd", "Match End", "Notify when game ends", true));

    public MatchNotificationsModule() {
        super("bw_alerts", "Match Notifications", "Configurable purple alerts for visible BedWars chat events", ModuleCategory.BEDWARS, true, null);
    }

    @Override
    public boolean isHudElement() {
        return false;
    }

    @Override
    public void onChatMessage(String text) {
        String lower = text.toLowerCase();
        NotificationManager nm = KomaClient.getInstance().getNotificationManager();
        if (onBed.getBool() && lower.contains("bed destruction")) {
            nm.push("Bed Destroyed", text.length() > 36 ? text.substring(0, 36) : text, NotificationManager.Type.ERROR);
        } else if (onElim.getBool() && lower.contains("team eliminated")) {
            nm.push("Team Eliminated", text.length() > 36 ? text.substring(0, 36) : text, NotificationManager.Type.INFO);
        } else if (onStart.getBool() && lower.contains("protect your bed")) {
            nm.push("Match Started", "Good luck and have fun!", NotificationManager.Type.ENABLE);
        } else if (onEnd.getBool() && (lower.contains("victory!") || lower.contains("game over"))) {
            nm.push("Match Ended", text.length() > 36 ? text.substring(0, 36) : text, NotificationManager.Type.PROFILE);
        }
    }
}
