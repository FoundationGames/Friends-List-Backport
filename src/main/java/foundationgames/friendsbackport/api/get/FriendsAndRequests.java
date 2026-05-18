package foundationgames.friendsbackport.api.get;

import com.google.gson.annotations.SerializedName;
import foundationgames.friendsbackport.api.data.PlayerProfile;

import java.util.List;

public record FriendsAndRequests(
        @SerializedName("friends") List<PlayerProfile> friends,
        @SerializedName("incomingRequests") List<PlayerProfile> receivedFriendRequests,
        @SerializedName("outgoingRequests") List<PlayerProfile> sentFriendRequests
) {}
