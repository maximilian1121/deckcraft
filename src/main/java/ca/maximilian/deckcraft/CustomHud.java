package ca.maximilian.deckcraft;

import ca.maximilian.deckcraft.huds.Battery;
import ca.maximilian.deckcraft.huds.DeckcraftHud;
import ca.maximilian.deckcraft.huds.SteamFriends;
import ca.maximilian.deckcraft.screens.WidgetPositionerScreen;
import ca.maximilian.deckcraft.stubs.Graphics;
import com.codedisaster.steamworks.SteamAPI;
import com.codedisaster.steamworks.SteamException;
import com.codedisaster.steamworks.SteamLibraryLoader;
import com.codedisaster.steamworks.SteamLibraryLoaderLwjgl3;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class CustomHud {
    private static final List<DeckcraftHud> WIDGETS = new ArrayList<>();
    private static boolean populated = false;

    public CustomHud() {
    }

    private void populateHuds() {
        WIDGETS.add(new Battery());
        WIDGETS.add(new SteamFriends());
    }

    public static List<DeckcraftHud> getWidgets() {
        return WIDGETS;
    }

    private void render(Graphics graphics, float delta) {
        if (!populated) {
            DeckCraftCommon.SteamStatus steamStatus = DeckCraftCommon.getSteamStatus();
            if (steamStatus == DeckCraftCommon.SteamStatus.STARTED || steamStatus == DeckCraftCommon.SteamStatus.FAILED) {
                populateHuds(); // Wait till steam is started or failed to populate huds
                populated = true; // Stop checking if the huds were populated
            }
        }
        for (DeckcraftHud widget : WIDGETS) {
            if (widget.shouldRender()) {
                widget.extractRenderState(graphics, delta);
            }
        }
    }

    public static boolean isEditing() {
        return Util.getCurrentScreen() instanceof WidgetPositionerScreen;
    }

    public void extractRenderStateHud(Graphics graphics, float delta) {
        if (isEditing()) return;
        this.render(graphics, delta);
    }

    public void extractRenderStateEditing(Graphics graphics, float delta) {
        if (!isEditing()) return;
        this.render(graphics, delta);
    }
}