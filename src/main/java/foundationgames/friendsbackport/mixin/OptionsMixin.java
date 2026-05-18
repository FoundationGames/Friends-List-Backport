package foundationgames.friendsbackport.mixin;

import foundationgames.friendsbackport.config.vanilla.StatusVisibility;
import foundationgames.friendsbackport.config.vanilla.VanillaOptionsAccess;
import foundationgames.friendsbackport.screen.component.FriendsMenuState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Tooltip;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Options.class)
public class OptionsMixin implements VanillaOptionsAccess {
    private final OptionInstance<StatusVisibility> flb$statusVisibility = new OptionInstance<StatusVisibility>(
            "options.friendsbackport.status_visibility",
            status -> Tooltip.create(status.tooltip),
            (caption, status) -> status.label,
            new OptionInstance.Enum(List.of(StatusVisibility.values()), StatusVisibility.CODEC),
            StatusVisibility.CODEC,
            StatusVisibility.EVERYTHING,
            x -> FriendsMenuState.getInstance(Minecraft.getInstance()).dirty = true
    );

    @Override
    public OptionInstance<StatusVisibility> flb$getStatusVisibility() {
        return flb$statusVisibility;
    }

    @Inject(method = "processOptions", at = @At("TAIL"))
    private void flb$processBackportedOptions(Options.FieldAccess access, CallbackInfo ci) {
        access.process("sharePresence", flb$statusVisibility);
    }
}
