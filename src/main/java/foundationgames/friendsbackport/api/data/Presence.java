package foundationgames.friendsbackport.api.data;

import com.google.gson.annotations.SerializedName;
import foundationgames.friendsbackport.config.vanilla.StatusVisibility;
import foundationgames.friendsbackport.config.vanilla.VanillaOptionsAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public enum Presence {
    @SerializedName("ONLINE") ONLINE(true, false, false, "online"),
    @SerializedName("OFFLINE") OFFLINE(false, false, false, "offline"),
    @SerializedName("PLAYING_OFFLINE") SINGLEPLAYER(true, true, false, "singleplayer"),
    @SerializedName("PLAYING_SERVER") MULTIPLAYER_SERVER(true, true, true, "multiplayer_server"),
    @SerializedName("PLAYING_HOSTED_SERVER") MULTIPLAYER_PEER(true, true, true, "multiplayer_peer"),
    @SerializedName("PLAYING_REALMS") MULTIPLAYER_REALM(true, true, true, "multiplayer_realm");

    public final boolean online;
    public final boolean inGame;
    public final boolean multiplayer;
    public final String key;

    Presence(boolean online, boolean inGame, boolean multiplayer, String key) {
        this.online = online;
        this.inGame = inGame;
        this.multiplayer = multiplayer;
        this.key = key;
    }

    public static Presence forGame(Minecraft game) {
        var visibility = VanillaOptionsAccess.getStatusVisibilityOption(game.options).get();

        if (visibility == StatusVisibility.OFFLINE) {
            return OFFLINE;
        }

        if (visibility == StatusVisibility.EVERYTHING) {
            var singleplayer = game.getSingleplayerServer();
            if (singleplayer != null) {
                return SINGLEPLAYER;
            }

            var server = game.getCurrentServer();
            if (server != null) {
                return MULTIPLAYER_SERVER;
            }
        }

        return ONLINE;
    }

    public int color() {
        if (this.online) {
            if (this.inGame) {
                return 0xFFE3FF7D;
            }

            return 0xFF87E9FF;
        }

        return 0xFF9E9E9E;
    }

    public Component getText() {
        int rgb = this.online ? (this.inGame ? 0x718C49 : 0x49668C) : 0x545454;

        return Component.translatable("presence.friendsbackport." + this.key).withStyle(s -> s.withColor(rgb).withItalic(true));
    }
}
