package foundationgames.friendsbackport.api.put;

import com.google.gson.annotations.SerializedName;
import foundationgames.friendsbackport.api.data.Presence;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

public record UpdateMyStatus(
        @SerializedName("status") Presence presence,
        @SerializedName("joinInfo") GameAndInvitations game
) {
    public record GameAndInvitations(
            @Nullable @SerializedName("invites") Set<UUID> invitedPlayers,
            @SerializedName("value") String metadata
    ) {}

}
