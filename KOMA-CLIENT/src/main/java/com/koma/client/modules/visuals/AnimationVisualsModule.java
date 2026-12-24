package com.koma.client.modules.visuals;

import com.koma.client.core.Module;
import com.koma.client.core.ModuleCategory;
import com.koma.client.core.Setting;

public class AnimationVisualsModule extends Module {

    public final Setting blockAnim = addSetting(Setting.bool("blockAnim", "Classic Block Animation", "Local visual style preference for sword blocking", true));
    public final Setting swingAnim = addSetting(Setting.bool("swingAnim", "Swing Animation", "Display smoother local arm swing curve", true));
    public final Setting itemAnim = addSetting(Setting.bool("itemAnim", "Item Animation", "Local item hold/equip transform preference", true));
    public final Setting bowAnim = addSetting(Setting.bool("bowAnim", "Bow Animation", "Local bow drawback visual cue", true));
    public final Setting eatingAnim = addSetting(Setting.bool("eatingAnim", "Eating Animation", "Local eating/drinking visual preference", true));
    public final Setting damageTint = addSetting(Setting.bool("damageTint", "Damage Tint Visual", "Subtle purple-tinted local hit flash", false));
    public final Setting guiAnims = addSetting(Setting.bool("guiAnims", "GUI Animations", "Smooth fade/scale transitions in KOMA ClickGUI", true));

    public AnimationVisualsModule() {
        super("animations", "Animation Settings", "Client-side local display animation preferences only", ModuleCategory.PVP_VISUALS, true, null);
    }

    @Override
    public boolean isHudElement() {
        return false;
    }
}
