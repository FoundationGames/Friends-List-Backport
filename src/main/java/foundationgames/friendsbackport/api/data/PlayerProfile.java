package foundationgames.friendsbackport.api.data;

import com.google.gson.annotations.SerializedName;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.level.block.entity.SkullBlockEntity;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

public record PlayerProfile(
        @SerializedName("name") String playerName,
        @SerializedName(value = "profileId", alternate = {"id"}) UUID playerUUID
) {
    public GameProfile toGameProfile() {
        return new GameProfile(this.playerUUID(), this.playerName());
    }

    public Supplier<PlayerSkin> skinGetter(Minecraft mc) {
        var skinless = toGameProfile();
        var future = SkullBlockEntity.fetchGameProfile(this.playerName());

        return () -> {
            var skinned = future.getNow(Optional.empty());
            GameProfile toLookup = skinless;

            if (skinned.isPresent()) {
                toLookup = skinned.get();
            }

            return mc.getSkinManager().lookupInsecure(toLookup).get();
        };
    }
}
