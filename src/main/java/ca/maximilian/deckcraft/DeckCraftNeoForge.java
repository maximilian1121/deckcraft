//? if neoforge {
/*package ca.maximilian.deckcraft;

import ca.maximilian.deckcraft.config.YACLScreen;
import com.codedisaster.steamworks.SteamAPI;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod("deckcraft")
public class DeckCraftNeoForge {
    public DeckCraftNeoForge(IEventBus modEventBus) {
        ModLoadingContext.get().registerExtensionPoint(
                IConfigScreenFactory.class,
                () -> (client, parent) -> YACLScreen.generateScreen(parent)
        );

        modEventBus.addListener(this::onClientSetup);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    public void onClientSetup(FMLClientSetupEvent event) {
        DeckCraftCommon.init();
    }

    public void onClientTick(ClientTickEvent.Post event) {
        if (SteamAPI.isSteamRunning()) {
            SteamAPI.runCallbacks();
        }
    }
}
*///?}
