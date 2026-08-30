package ca.maximilian.deckcraft.huds;

import ca.maximilian.deckcraft.DeckCraftCommon;
import ca.maximilian.deckcraft.config.Config;
import ca.maximilian.deckcraft.config.ScreenCoords;
import ca.maximilian.deckcraft.config.WidgetPosition;
import ca.maximilian.deckcraft.impl.steam.FriendManager;
import ca.maximilian.deckcraft.impl.steam.FriendStatus;
import ca.maximilian.deckcraft.impl.steam.MockFriendManager;
import ca.maximilian.deckcraft.impl.steam.SteamFriendManager;
import ca.maximilian.deckcraft.stubs.Graphics;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class SteamFriends implements DeckcraftHud {
    private static FriendManager friendManager = null;
    private static final Minecraft mc = Minecraft.getInstance();

    public SteamFriends() {
        if (DeckCraftCommon.getSteamStatus().equals(DeckCraftCommon.SteamStatus.STARTED)) {
            friendManager = new SteamFriendManager();
        } else  {
            // This prevents minecraft crashing when trying to load the friend hud (this always has -1 friends)
            friendManager = new MockFriendManager();
        }
    }

    private HashMap<FriendStatus, Boolean> statusesToRender() {
        Config config = Config.HANDLER.instance();
        HashMap<FriendStatus, Boolean> statusesToRender = new HashMap<>();
        for (Map.Entry<FriendStatus, Integer> entry : friendManager.getStateMap().entrySet()) {
            FriendStatus status = entry.getKey();
            Integer count = entry.getValue();

            if (count > 0) {
                boolean state_enabled = switch (status) {
                    case Online -> config.online_friends;
                    case Away -> config.away_friends;
                    case Offline, Dead -> config.offline_friends;
                };

                statusesToRender.put(status, state_enabled);
            }
        }

        return statusesToRender;
    }

    @Override
    public void extractRenderState(Graphics graphics, float delta) {
        Minecraft mc = Minecraft.getInstance();

        ScreenCoords extractRenderStatePosition = getRenderPosition();

        var stateMap = friendManager.getStateMap();
        var statusesToRender = statusesToRender();

        AtomicInteger lastIconYOffset = new AtomicInteger();

        statusesToRender.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    FriendStatus status = entry.getKey();
                    int count = stateMap.getOrDefault(status, -1);
                    Boolean state_enabled = entry.getValue();

                    if (state_enabled) {
                        graphics.extractRenderStateFriendIndicator(extractRenderStatePosition.x(), extractRenderStatePosition.y() + (lastIconYOffset.get() * 16), status, delta);

                        graphics.text(
                                mc.font,
                                Component.literal(String.valueOf(count)),
                                extractRenderStatePosition.x() + 17, extractRenderStatePosition.y() + 4 + (lastIconYOffset.get() * 16), 0xFFFFFFFF, false
                        );

                        lastIconYOffset.getAndIncrement();
                    }
                });

        graphics.drawEditingBg(this);
    }

    @Override
    public boolean shouldRender() {
        return Config.HANDLER.instance().friend_counts;
    }

    @Override
    public int getWidth() {
        int widestString = 0;
        for (Map.Entry<FriendStatus, Boolean> entry : statusesToRender().entrySet()) {
            FriendStatus status = entry.getKey();
            int count = friendManager.getStateMap().getOrDefault(status, -1);

            int width = mc.font.width(String.valueOf(count));

            if (width > widestString) {
                widestString = width;
            }
        }

        return 18 + widestString;
    }

    @Override
    public int getHeight() {
        long trueCount = statusesToRender().values().stream()
                .filter(Boolean::booleanValue)
                .count();

        return 16 * (int) trueCount;
    }

    @Override
    public WidgetPosition getPosition() {
        return Config.HANDLER.instance().friend_counts_position;
    }

    @Override
    public void setPosition(WidgetPosition position) {
        Config.HANDLER.instance().friend_counts_position = position;
    }
}
