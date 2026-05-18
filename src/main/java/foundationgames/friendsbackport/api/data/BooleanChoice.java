package foundationgames.friendsbackport.api.data;

import com.google.gson.annotations.SerializedName;

public enum BooleanChoice {
    @SerializedName("ENABLED") ENABLED,
    @SerializedName("DISABLED") DISABLED;

    public boolean get() {
        return this == ENABLED;
    }
}
