package ca.maximilian.deckcraft.impl.steam;

import com.codedisaster.steamworks.SteamFriends;
import com.codedisaster.steamworks.SteamFriendsCallback;
import com.codedisaster.steamworks.SteamID;

import java.util.HashMap;

public class SteamFriendManager implements FriendManager {

    private final SteamFriends steamFriends;

    private HashMap<FriendStatus, Integer> stateMap = new HashMap<>();

    public SteamFriendManager() {
        SteamFriendsCallback friendsCallback = new SteamFriendsCallback() {
            @Override
            public void onPersonaStateChange(SteamID steamID, SteamFriends.PersonaChange change) {
                if (change == SteamFriends.PersonaChange.Status) {
                    updateStateMap();
                }
            }
        };

        this.steamFriends = new SteamFriends(friendsCallback);

        updateStateMap();
    }

    private void updateStateMap() {
        int totalFriends = steamFriends.getFriendCount(SteamFriends.FriendFlags.Immediate);

        stateMap.clear();

        for (int i = 0; i < totalFriends; i++) {
            SteamID friendID = steamFriends.getFriendByIndex(i, SteamFriends.FriendFlags.Immediate);
            SteamFriends.PersonaState friendState = steamFriends.getFriendPersonaState(friendID);
            FriendStatus friendStatus = FriendStatus.fromSteamState(friendState);

            stateMap.put(friendStatus, stateMap.getOrDefault(friendStatus, 0) + 1);
        }
    }

    public HashMap<FriendStatus, Integer> getStateMap() {
        return stateMap;
    }
}
