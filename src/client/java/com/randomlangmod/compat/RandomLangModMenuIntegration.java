package com.randomlangmod.compat;

import com.randomlangmod.gui.RandomLangConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public final class RandomLangModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return RandomLangConfigScreen::new;
    }
}
