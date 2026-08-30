package ca.maximilian.deckcraft.impl.steam;

import com.codedisaster.steamworks.SteamFriends;

import java.util.HashMap;

public class MockFriendManager implements FriendManager {

    private final HashMap<FriendStatus, Integer> stateMap;

    public MockFriendManager() {
        this.stateMap = new HashMap<>();
        for (FriendStatus state : FriendStatus.values()) {
            this.stateMap.put(state, -1);
        }
    }

    @Override
    public HashMap<FriendStatus, Integer> getStateMap() {
        return this.stateMap;
    }
}
