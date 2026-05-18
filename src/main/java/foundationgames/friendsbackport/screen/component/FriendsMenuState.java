package foundationgames.friendsbackport.screen.component;

import com.mojang.authlib.GameProfile;
import foundationgames.friendsbackport.api.FriendsAPI;
import foundationgames.friendsbackport.api.data.Presence;
import foundationgames.friendsbackport.api.get.OnlineFriendStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class FriendsMenuState {
    private static FriendsMenuState instance = null;

    private boolean loading = false;

    public boolean showInGame = true;
    public boolean showOnline = true;
    public boolean showOffline = true;
    public boolean showSentReqs = true;
    public boolean showReceivedReqs = true;

    public final TreeSet<ListFriend> friendsInGame = new TreeSet<>();
    public final TreeSet<ListFriend> friendsOnline = new TreeSet<>();
    public final TreeSet<ListFriend> friendsOffline = new TreeSet<>();

    public final FriendsWidgetList.SearchEntry friendsSearch;

    public boolean dirty = true;

    private FriendsMenuState(Minecraft mc) {
        this.friendsSearch = new FriendsWidgetList.SearchEntry(mc.font, "hint.friendsbackport.search_friends", s -> dirty = true);
        this.refresh(mc, 4);
    }

    public static FriendsMenuState getInstance(Minecraft mc) {
        if (instance == null) {
            instance = new FriendsMenuState(mc);
        }

        return instance;
    }

    private void refresh(Minecraft mc, int timeoutSec) {
        var socials = FriendsAPI.get(mc);

        loading = true;
        dirty = true;
        poll(mc, socials, timeoutSec);
    }

    public void poll(Minecraft mc, FriendsAPI friends, int timeoutSec) {
        friends.querySocialPlayersInfo().orTimeout(timeoutSec, TimeUnit.SECONDS).thenAccept(
                players -> mc.execute(() -> {
                    var oldInGame = new TreeSet<>(this.friendsInGame);
                    var oldOnline = new TreeSet<>(this.friendsOnline);
                    var oldOffline = new TreeSet<>(this.friendsOffline);
                    this.friendsInGame.clear();
                    this.friendsOnline.clear();
                    this.friendsOffline.clear();

                    for (var friend : players.friends()) {
                        ListFriend lf;
                        var st = friends.friendStatuses.get(friend.playerUUID());

                        if (st != null) {
                            lf = new ListFriend(friend.toGameProfile(), friend.skinGetter(mc), st.presence(), st.game());
                        } else {
                            lf = new ListFriend(friend.toGameProfile(), friend.skinGetter(mc), Presence.OFFLINE, null);
                        }

                        var oldFrom = lf.presence().online ? (lf.presence().inGame ? oldInGame : oldOnline) : oldOffline;
                        var addTo = lf.presence().online ? (lf.presence().inGame ? this.friendsInGame : this.friendsOnline) : this.friendsOffline;
                        if (!oldFrom.contains(lf)) {
                            this.dirty = true;
                        }

                        addTo.add(lf);
                    }

                    if (this.friendsInGame.size() != oldInGame.size()) this.dirty = true;
                    if (this.friendsOnline.size() != oldOnline.size()) this.dirty = true;
                    if (this.friendsOffline.size() != oldOffline.size()) this.dirty = true;

                    if (this.loading) {
                        this.dirty = true;
                    }
                    this.loading = false;
                })
        );
    }

    public void buildFriendsList(Minecraft mc, @Nullable FriendsWidgetList old, FriendsWidgetList list) {
        list.addEntry(new FriendsWidgetList.SelfStatusEntry(mc));
        list.addEntry(this.friendsSearch);

        if (this.loading) {
            list.addEntry(new FriendsWidgetList.LoadingEntry(mc.font, Component.translatable("gui.friendsbackport.friends_loading")));
        } else {
            if (!friendsInGame.isEmpty()) {
                list.addEntry(new FriendsWidgetList.HeaderEntry(
                        mc.font,
                        Component.translatable("gui.friendsbackport.header.in_game", friendsInGame.size()),
                        0x7795A68A,
                        () -> {
                            this.showInGame = !this.showInGame;
                            this.dirty = true;
                        },
                        !this.showInGame
                ));
                if (showInGame) for (var lf : friendsInGame) if (lf.matches(friendsSearch.search())) {
                    list.addEntry(new FriendsWidgetList.PlayerStatusEntry(mc, lf));
                }
            }
            if (!friendsOnline.isEmpty()) {
                list.addEntry(new FriendsWidgetList.HeaderEntry(
                        mc.font,
                        Component.translatable("gui.friendsbackport.header.online", friendsOnline.size()),
                        0x778DA2B0,
                        () -> {
                            this.showOnline = !this.showOnline;
                            this.dirty = true;
                        },
                        !this.showOnline
                ));
                if (showOnline) for (var lf : friendsOnline) if (lf.matches(friendsSearch.search())) {
                    list.addEntry(new FriendsWidgetList.PlayerStatusEntry(mc, lf));
                }
            }
            if (!friendsOffline.isEmpty()) {
                list.addEntry(new FriendsWidgetList.HeaderEntry(
                        mc.font,
                        Component.translatable("gui.friendsbackport.header.offline", friendsOffline.size()),
                        0x44BBBBBB,
                        () -> {
                            this.showOffline = !this.showOffline;
                            this.dirty = true;
                        },
                        !this.showOffline
                ));
                if (showOffline) for (var lf : friendsOffline) if (lf.matches(friendsSearch.search())) {
                    list.addEntry(new FriendsWidgetList.PlayerStatusEntry(mc, lf));
                }
            }
        }

        if (old != null) {
            list.setScrollAmount(old.getScrollAmount());
        }
    }

    public record ListFriend(GameProfile profile, Supplier<PlayerSkin> skinGetter, Presence presence, @Nullable OnlineFriendStatus.JoinableGame game) implements Comparable<ListFriend> {
        @Override
        public int compareTo(@NotNull FriendsMenuState.ListFriend o) {
            return this.profile.getName().compareTo(o.profile.getName());
        }

        public boolean matches(String search) {
            if (search.isEmpty()) return true;

            return profile.getName().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT));
        }
    }
}
