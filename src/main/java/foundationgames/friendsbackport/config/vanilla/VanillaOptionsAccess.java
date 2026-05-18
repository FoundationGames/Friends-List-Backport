package foundationgames.friendsbackport.config.vanilla;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;

/**
 * Directly backport the vanilla "sharePresence" option. This way, players who have set this
 * option in the newer version will still have it respected should they play an older version
 * in the same game directory.
 */
public interface VanillaOptionsAccess {
    OptionInstance<StatusVisibility> flb$getStatusVisibility();

    static OptionInstance<StatusVisibility> getStatusVisibilityOption(Options options) {
        return ((VanillaOptionsAccess) options).flb$getStatusVisibility();
    }
}
