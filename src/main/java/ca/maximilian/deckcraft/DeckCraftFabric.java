//? if fabric {
package ca.maximilian.deckcraft;

import com.codedisaster.steamworks.SteamAPI;import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class DeckCraftFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DeckCraftCommon.init();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (SteamAPI.isSteamRunning()) {
                SteamAPI.runCallbacks();
            }
        });
    }
}
//? }