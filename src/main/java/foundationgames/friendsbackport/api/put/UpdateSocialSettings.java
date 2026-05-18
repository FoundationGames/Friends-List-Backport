package foundationgames.friendsbackport.api.put;

import com.google.gson.annotations.SerializedName;
import com.mojang.authlib.yggdrasil.response.UserAttributesResponse.ProfanityFilterPreferences;
import foundationgames.friendsbackport.api.data.FriendSettings;

public record UpdateSocialSettings(
        @SerializedName("friendsPreferences") FriendSettings friends,
        @SerializedName("profanityFilterPreferences") ProfanityFilterPreferences profanity
) {}
