package com.koma.client.core;

import com.koma.client.modules.bedwars.BedWarsResourceModule;
import com.koma.client.modules.bedwars.BedWarsStatusModule;
import com.koma.client.modules.bedwars.MatchNotificationsModule;
import com.koma.client.modules.bedwars.QuickBuyPlannerModule;
import com.koma.client.modules.bedwars.TeamStatusModule;
import com.koma.client.modules.combat.ArmorHudModule;
import com.koma.client.modules.combat.ComboCounterModule;
import com.koma.client.modules.combat.CoordinatesModule;
import com.koma.client.modules.combat.CpsModule;
import com.koma.client.modules.combat.DurabilityHudModule;
import com.koma.client.modules.combat.FpsModule;
import com.koma.client.modules.combat.KeystrokesModule;
import com.koma.client.modules.combat.PingModule;
import com.koma.client.modules.combat.PotionHudModule;
import com.koma.client.modules.combat.TargetHudModule;
import com.koma.client.modules.performance.PerformanceModule;
import com.koma.client.modules.visuals.AnimationVisualsModule;
import com.koma.client.modules.visuals.CustomCrosshairModule;
import com.koma.client.modules.visuals.CustomNameDisplayModule;
import com.koma.client.modules.visuals.HitFeedbackModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModuleManager {

    private final Map<String, Module> modules = new LinkedHashMap<String, Module>();

    public void registerDefaults() {
        register(new FpsModule());
        register(new CpsModule());
        register(new PingModule());
        register(new ArmorHudModule());
        register(new PotionHudModule());
        register(new DurabilityHudModule());
        register(new ComboCounterModule());
        register(new TargetHudModule());

        register(new KeystrokesModule());
        register(new CoordinatesModule());

        register(new BedWarsStatusModule());
        register(new BedWarsResourceModule());
        register(new TeamStatusModule());
        register(new QuickBuyPlannerModule());
        register(new MatchNotificationsModule());

        register(new CustomCrosshairModule());
        register(new AnimationVisualsModule());
        register(new HitFeedbackModule());
        register(new CustomNameDisplayModule());

        register(new PerformanceModule());
    }

    public void register(Module module) {
        modules.put(module.getId(), module);
    }

    public Module getById(String id) {
        return modules.get(id);
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(new ArrayList<Module>(modules.values()));
    }

    public List<Module> getEnabledModules() {
        List<Module> list = new ArrayList<Module>();
        for (Module m : modules.values()) {
            if (m.isEnabled()) {
                list.add(m);
            }
        }
        return list;
    }

    public List<Module> getByCategory(ModuleCategory category) {
        List<Module> list = new ArrayList<Module>();
        for (Module m : modules.values()) {
            if (m.getCategory() == category) {
                list.add(m);
            }
        }
        return list;
    }
}
