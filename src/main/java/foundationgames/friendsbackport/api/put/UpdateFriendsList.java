package foundationgames.friendsbackport.api.put;

import com.google.gson.annotations.SerializedName;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public record UpdateFriendsList(
        @Nullable @SerializedName("name") String playerName,
        @Nullable @SerializedName("profileId") UUID playerUUID,
        @SerializedName("updateType") Action action
) {
    public enum Action {
        @SerializedName("ADD") ADD_FRIEND,
        @SerializedName("REMOVE") REMOVE_FRIEND
    }
}
