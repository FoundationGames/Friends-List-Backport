package foundationgames.friendsbackport.mixin;

import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import foundationgames.friendsbackport.api.AuthServiceAccess;
import foundationgames.friendsbackport.api.FriendsAPI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.main.GameConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.net.Proxy;

@Mixin(Minecraft.class)
public class MinecraftMixin implements FriendsAPI.Access {
    @Shadow @Final private User user;
    @Shadow @Final private Proxy proxy;
    @Shadow @Final private YggdrasilAuthenticationService authenticationService;

    private FriendsAPI flb$friends;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void flb$initializeFriends(GameConfig gameConfig, CallbackInfo ci) {
        flb$friends = new FriendsAPI((Minecraft) (Object) this,
                this.user.getAccessToken(),
                AuthServiceAccess.of(this.authenticationService).flb$getHostUri(),
                this.proxy);
    }

    @Override
    public FriendsAPI flb$getFriends() {
        return flb$friends;
    }
}
