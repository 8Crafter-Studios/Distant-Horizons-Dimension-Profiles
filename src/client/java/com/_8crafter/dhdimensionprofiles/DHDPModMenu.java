package com._8crafter.dhdimensionprofiles;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class DHDPModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        DHDPState.load();
        return parent -> new DHDPConfigScreen(parent);
    }
}
