package foundationgames.friendsbackport.mixin.authlib;

import com.mojang.authlib.Environment;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import foundationgames.friendsbackport.api.AuthServiceAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(YggdrasilAuthenticationService.class)
public class YggdrasilAuthenticationServiceMixin implements AuthServiceAccess {
    @Shadow @Final private Environment environment;

    @Override
    public String flb$getHostUri() {
        return environment.servicesHost();
    }
}
