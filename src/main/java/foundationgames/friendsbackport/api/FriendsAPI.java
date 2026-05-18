package foundationgames.friendsbackport.api;

import com.mojang.authlib.HttpAuthenticationService;
import com.mojang.authlib.minecraft.client.MinecraftClient;
import foundationgames.friendsbackport.api.data.Presence;
import foundationgames.friendsbackport.api.get.OnlineFriendStatus;
import foundationgames.friendsbackport.api.get.FriendsAndRequests;
import foundationgames.friendsbackport.api.put.UpdateFriendsList;
import foundationgames.friendsbackport.api.put.UpdateMyStatus;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

import java.net.Proxy;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class FriendsAPI {
    public static final long STATUS_UPDATE_INTERVAL_MS = 10_000L;

    private final Minecraft game;
    private final MinecraftClient client;

    private final URL friendsEndpoint;
    private final URL presenceEndpoint;
    private final URL attributesEndpoint;

    private boolean forceStatusUpdate = false;
    private long lastStatusUpdateMs = 0;
    public final Map<UUID, OnlineFriendStatus> friendStatuses = new HashMap<>();

    public boolean allowFriendsList = false;
    public boolean allowFriendRequests = false;

    public FriendsAPI(Minecraft game, String token, String host, Proxy proxy) {
        this.game = game;
        this.client = new MinecraftClient(token, proxy);

        this.friendsEndpoint = HttpAuthenticationService.constantURL(host + "/friends");
        this.presenceEndpoint = HttpAuthenticationService.constantURL(host + "/presence");
        this.attributesEndpoint = HttpAuthenticationService.constantURL(host + "/player/attributes");
    }

    public void tick() {
        long time = System.currentTimeMillis();

        if (forceStatusUpdate || time > lastStatusUpdateMs + STATUS_UPDATE_INTERVAL_MS) {
            updateMyStatus(Presence.forGame(game), null)
                    .orTimeout(STATUS_UPDATE_INTERVAL_MS - 500, TimeUnit.MILLISECONDS)
                    .thenAccept(allFriends -> {
                        friendStatuses.clear();
                        for (var status : allFriends.statuses()) {
                            friendStatuses.put(status.playerUUID(), status);
                        }
                    });
            lastStatusUpdateMs = time;
            forceStatusUpdate = false;
        }
    }

    public void addOrRemoveFriend(UpdateFriendsList update) {

    }

    public @Nullable OnlineFriendStatus getOnlineFriend(UUID friendUUID) {
        return this.friendStatuses.get(friendUUID);
    }

    public CompletableFuture<FriendsAndRequests> querySocialPlayersInfo() {
        return CompletableFuture.supplyAsync(() -> this.client.get(this.friendsEndpoint, FriendsAndRequests.class));
    }

    public CompletableFuture<OnlineFriendStatus.AllFriends> updateMyStatus(Presence presence, @Nullable Set<UUID> invitesToMyGame) {
        var statusUpdate = new UpdateMyStatus(presence,
                invitesToMyGame != null ? new UpdateMyStatus.GameAndInvitations(invitesToMyGame, null) : null);

        return CompletableFuture.supplyAsync(() -> this.client.post(this.presenceEndpoint, statusUpdate, OnlineFriendStatus.AllFriends.class));
    }

    public static FriendsAPI get(Minecraft mc) {
        return ((Access) mc).flb$getFriends();
    }

    public static FriendsAPI getInstance() {
        return get(Minecraft.getInstance());
    }

    public interface Access {
        FriendsAPI flb$getFriends();
    }

    public interface Result<T> {
        @Nullable T result();
        @Nullable String error();
    }

    public record ResultSuccess<T>(T result) implements Result<T> {
        @Override
        public @Nullable String error() {
            return "";
        }
    }
    public record ResultError<T>(String error) implements Result<T> {
        @Override
        public @Nullable T result() {
            return null;
        }
    }

    public enum QueryErrorType {
        RATE_LIMIT("High volume of requests"),
        SERVER_ERROR("Server is unavailable"),
        FORBIDDEN("Forbidden"),
        CANNOT_REACH_USER("Requested player is nonexistent or not open to invites");

        public final String error;

        QueryErrorType(String error) {
            this.error = error;
        }
    }
}
