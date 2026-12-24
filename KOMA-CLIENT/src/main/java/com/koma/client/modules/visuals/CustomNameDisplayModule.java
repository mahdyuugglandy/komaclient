package com.koma.client.modules.visuals;

import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;

public class CustomNameDisplayModule extends Module {

    public final Setting showSelfTag = addSetting(Setting.bool("showSelfTag", "Show Own Nametag", "Display formatted tag above your own avatar in 3rd person", true));
    public final Setting prefixText = addSetting(Setting.string("prefixText", "Display Prefix", "Local-only cosmetic label prefix", "KOMA"));

    public CustomNameDisplayModule() {
        super("custom_names", "Custom Name Display", "Local cosmetic formatting for visible player names only", ModuleCategory.PVP_VISUALS, false, null);
    }

    @Override
    public boolean isHudElement() {
        return false;
    }
}
