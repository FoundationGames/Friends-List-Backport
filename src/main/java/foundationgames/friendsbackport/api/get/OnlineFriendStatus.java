package foundationgames.friendsbackport.api.get;

import com.google.gson.annotations.SerializedName;
import foundationgames.friendsbackport.api.data.Presence;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OnlineFriendStatus(
        @SerializedName("lastUpdated") Instant timestamp,
        @SerializedName("profileId") UUID playerUUID,
        @SerializedName("pmid") UUID peerID,
        @SerializedName("status") Presence presence,
        @Nullable @SerializedName("joinInfo") JoinableGame game
) {
    public record JoinableGame(
            @SerializedName("invited") boolean invited,
            @SerializedName("value") String metadata
    ) {}

    public record AllFriends(
            @SerializedName("presence") List<OnlineFriendStatus> statuses
    ) {}

    public static AllFriends noFriends() {
        return new AllFriends(List.of());
    }
}
