package ca.maximilian.deckcraft.impl.steam;

import com.codedisaster.steamworks.SteamFriends;

import java.util.HashMap;

public interface FriendManager {
    HashMap<FriendStatus, Integer> getStateMap();
}
