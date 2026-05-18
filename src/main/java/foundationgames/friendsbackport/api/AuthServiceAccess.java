package foundationgames.friendsbackport.api;

import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;

public interface AuthServiceAccess {
    String flb$getHostUri();

    static AuthServiceAccess of(YggdrasilAuthenticationService authSvc) {
        return (AuthServiceAccess) authSvc;
    }
}
