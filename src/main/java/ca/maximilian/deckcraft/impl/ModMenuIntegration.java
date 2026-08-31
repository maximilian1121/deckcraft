//? if fabric {
package ca.maximilian.deckcraft.impl;

import ca.maximilian.deckcraft.config.YACLScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return YACLScreen::generateScreen;
    }
}
//? }