package foundationgames.friendsbackport.api.data;

import com.google.gson.annotations.SerializedName;

public enum PlayerFilter {
    @SerializedName("ENABLED") EVERYONE,
    @SerializedName("FRIENDS_ONLY") FRIENDS,
    @SerializedName("DISABLED") NOBODY
}
