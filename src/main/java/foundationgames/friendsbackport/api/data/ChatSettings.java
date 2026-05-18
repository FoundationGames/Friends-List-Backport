package foundationgames.friendsbackport.api.data;

import com.google.gson.annotations.SerializedName;

public record ChatSettings(
        @SerializedName("textCommunication") PlayerFilter allowedToChat
) {}
