package ca.maximilian.deckcraft.impl.steam;

import com.codedisaster.steamworks.SteamFriends;

public enum FriendStatus {
    Online,
    Away,
    Offline,
    Dead; // Never used

    public static FriendStatus fromSteamState(SteamFriends.PersonaState steamState) {
        if (steamState == null) {
            return Offline;
        }

        return switch (steamState) {
            case Online, Busy, LookingToPlay, LookingToTrade -> Online;
            case Away, Snooze -> Away;
            case Offline, Invisible -> Offline;
        };
    }
}
