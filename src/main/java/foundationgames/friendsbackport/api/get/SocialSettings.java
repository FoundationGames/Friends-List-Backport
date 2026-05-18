package foundationgames.friendsbackport.api.get;

import com.google.gson.annotations.SerializedName;
import foundationgames.friendsbackport.api.data.ChatSettings;
import foundationgames.friendsbackport.api.data.FriendSettings;

public record SocialSettings(
        @SerializedName("chatPreferences") ChatSettings chat,
        @SerializedName("friendsPreferences") FriendSettings friends
) {}
