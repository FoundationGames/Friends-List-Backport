package foundationgames.friendsbackport.screen;

import foundationgames.friendsbackport.screen.component.FriendsMenuState;
import foundationgames.friendsbackport.screen.component.FriendsWidgetList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class FriendsScreen extends Screen {
    private static final int POLL_SEC = 10;

    private static final Component TITLE = Component.translatable("gui.friendsbackport.friends.title");
    private static final ResourceLocation TEX_SEARCH = ResourceLocation.withDefaultNamespace("icon/search");

    private final Screen parent;

    private final FriendsMenuState menuState;
    private FriendsWidgetList friendsList;

    public FriendsScreen(Screen parent) {
        super(TITLE);

        this.parent = parent;
        this.menuState = FriendsMenuState.getInstance(Minecraft.getInstance());
    }

    @Override
    protected void init() {
        super.init();

        int mid = this.width / 2;
        int bottom = this.height - 24;

        this.addRenderableWidget(Button.builder(
                CommonComponents.GUI_BACK,
                button -> this.minecraft.setScreen(parent)
        ).bounds(mid - 60, bottom, 120, 20).build());

        buildFriendsList();
    }

    @Override
    public void tick() {
        super.tick();

        if (this.menuState.dirty) {
            buildFriendsList();

            this.menuState.dirty = false;
        }
    }

    public void buildFriendsList() {
        if (this.friendsList != null) this.removeWidget(this.friendsList);

        int yMargin = 30;
        var newList = this.addRenderableWidget(new FriendsWidgetList(
                this.minecraft, this.width,
                250, this.height - 2 * yMargin, yMargin,
                26));

        this.menuState.buildFriendsList(this.minecraft, this.friendsList, newList);
        this.friendsList = newList;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
}
