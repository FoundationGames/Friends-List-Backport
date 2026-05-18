package foundationgames.friendsbackport.mixin;

import foundationgames.friendsbackport.screen.FriendsScreen;
import net.minecraft.client.gui.components.CommonButtons;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Component component) {
        super(component);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void flb$addFriendsButtonToTitle(CallbackInfo ci) {
        // TODO: Proper button
        var button = this.addRenderableWidget(CommonButtons.language(20, b -> this.minecraft.setScreen(new FriendsScreen(this)), true));

        int l = this.height / 4;
        button.setPosition(this.width / 2 + 104, l + 72 + 12);
    }
}
