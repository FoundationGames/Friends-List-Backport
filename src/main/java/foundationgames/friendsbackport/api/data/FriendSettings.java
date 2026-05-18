package foundationgames.friendsbackport.api.data;

import com.google.gson.annotations.SerializedName;

public record FriendSettings(
        @SerializedName("friends") BooleanChoice allowFriendList,
        @SerializedName("acceptInvites") BooleanChoice allowFriendRequests
) {}
