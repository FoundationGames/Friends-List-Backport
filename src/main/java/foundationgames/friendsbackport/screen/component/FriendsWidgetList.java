package foundationgames.friendsbackport.screen.component;

import com.mojang.authlib.GameProfile;
import foundationgames.friendsbackport.FriendsBackportMod;
import foundationgames.friendsbackport.api.data.Presence;
import foundationgames.friendsbackport.api.get.OnlineFriendStatus;
import foundationgames.friendsbackport.config.vanilla.VanillaOptionsAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class FriendsWidgetList extends ContainerObjectSelectionList<FriendsWidgetList.BaseEntry> {
    public static final boolean PRIVACY = false;

    public static final ResourceLocation SEARCH_SPRITE = ResourceLocation.withDefaultNamespace("icon/search");
    public static final ResourceLocation REMOVE_PLAYER_SPRITE = FriendsBackportMod.id("icon/remove_player");
    public static final ResourceLocation REMOVE_PLAYER_SEL_SPRITE = FriendsBackportMod.id("icon/remove_player_selected");
    public static final ResourceLocation CROSS_BUTTON_SPRITE = ResourceLocation.withDefaultNamespace("widget/cross_button");
    public static final ResourceLocation CROSS_BUTTON_HL_SPRITE = ResourceLocation.withDefaultNamespace("widget/cross_button_highlighted");
    public static final WidgetSprites CROSS_BUTTON_SPRITES = new WidgetSprites(CROSS_BUTTON_SPRITE, CROSS_BUTTON_SPRITE, CROSS_BUTTON_HL_SPRITE);

    private final int rowWidth;

    public FriendsWidgetList(Minecraft minecraft, int screenWidth, int listWidth, int listHeight, int y, int itemHeight) {
        super(minecraft, screenWidth, listHeight, y, itemHeight);

        this.rowWidth = listWidth;
    }

    @Override
    public int getRowWidth() {
        return rowWidth;
    }

    @Override
    protected int getScrollbarPosition() {
        return getWidth() - 4;
    }

    @Override
    public int addEntry(BaseEntry entry) {
        return super.addEntry(entry);
    }

    public static abstract class BaseEntry extends ContainerObjectSelectionList.Entry<BaseEntry> {
        protected final List<GuiEventListener> children = new ArrayList<>();

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of(); // TODO
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return children;
        }
    }

    public static class SpanButtonEntry extends BaseEntry {
        private final Button button;

        public SpanButtonEntry(Button button) {
            this.button = button;
            this.children.add(this.button);
        }

        @Override
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            button.setRectangle(width, 20, left, top + (height / 2) - 10);

            button.render(guiGraphics, mouseX, mouseY, partialTick);
        }
    }

    public static class LoadingEntry extends BaseEntry {
        protected final LoadingDotsWidget loadingDots;

        public LoadingEntry(Font font, Component label) {
            this.loadingDots = new LoadingDotsWidget(font, label);
        }

        @Override
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            this.loadingDots.setRectangle(width, height, left, top);
            this.loadingDots.render(guiGraphics, mouseX, mouseY, partialTick);
        }
    }

    public static class HeaderEntry extends BaseEntry {
        protected final Font font;
        protected final Component title;
        protected final int barColor;
        protected final boolean collapsed;

        private final Button button;

        public HeaderEntry(Font font, Component title, int barColor, Runnable onClick, boolean collapsed) {
            this.font = font;
            this.title = title;
            this.barColor = barColor;
            this.collapsed = collapsed;

            this.button = Button.builder(Component.empty(), b -> onClick.run()).build();
            this.button.setAlpha(0);
            this.children.add(this.button);
        }

        @Override
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            int bottom = top + height;
            int txtY = bottom - 10;

            this.button.render(guiGraphics, mouseX, mouseY, partialTick);
            this.button.setRectangle(width, 13, left, bottom - 13);
            boolean hovered = this.button.isHoveredOrFocused();

            guiGraphics.drawString(this.font, this.title, left + 1, txtY, 0xFFFFFFFF);

            if (collapsed) {
                guiGraphics.drawString(this.font, "+", left - 8, txtY, hovered ? 0xFFFFFFFF : 0xFF676767);
            } else if (hovered) {
                guiGraphics.drawString(this.font, "-", left - 8, txtY, 0xFFFFFFFF);
            }

            guiGraphics.hLine(left + font.width(this.title) + 6, left + width - 1, bottom - 7, this.barColor);
        }
    }

    public static class SearchEntry extends BaseEntry {
        protected final EditBox searchBox;
        protected final ImageButton clearButton;
        protected final String hintKey;

        public SearchEntry(Font font, String hintKey, Consumer<String> typed) {
            this.searchBox = new EditBox(font, 10, 10, Component.empty());
            this.clearButton = new ImageButton(14, 14, CROSS_BUTTON_SPRITES, b -> this.searchBox.setValue(""), Component.empty());
            this.hintKey = hintKey;
            this.searchBox.setResponder(typed);

            this.children.add(this.searchBox);
            this.children.add(this.clearButton);
        }

        @Override
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            this.searchBox.setRectangle(width - 32, 14, left + 16, top + height - 14);
            this.searchBox.setSuggestion(this.searchBox.getValue().isEmpty() ? I18n.get(hintKey) : "");
            this.searchBox.render(guiGraphics, mouseX, mouseY, partialTick);

            this.clearButton.setPosition(left + width - 14, top + height - 14);
            this.clearButton.render(guiGraphics, mouseX, mouseY, partialTick);

            guiGraphics.blitSprite(SEARCH_SPRITE, left + 1, top + height - 13, 12, 12);
        }

        public String search() {
            return this.searchBox.getValue();
        }
    }

    public static class PlayerEntry extends BaseEntry {
        protected final Font font;
        protected final GameProfile playerProfile;
        protected final int playerNameColor;
        private final Supplier<PlayerSkin> skinGetter;

        public PlayerEntry(Font font, GameProfile player, int playerNameColor, Supplier<PlayerSkin> skinGetter) {
            this.font = font;
            this.playerProfile = player;
            this.playerNameColor = playerNameColor;
            this.skinGetter = skinGetter;
        }

        protected @Nullable Component getDesc() {
            return null;
        }

        protected int avatarBorderColor() {
            return 0xFFFFFFFF;
        }

        protected String playerName() {
            return PRIVACY ? playerProfile.getName().charAt(0) + "..." : playerProfile.getName();
        }

        @Override
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            int half = (height / 2);

            guiGraphics.fill(left + half - 10, top + half - 10, left + half + 10, top + half + 10, avatarBorderColor());
            guiGraphics.fill(left + half - 9, top + half - 9, left + half + 9, top + half + 9, 0xFF000000);
            PlayerFaceRenderer.draw(guiGraphics, this.skinGetter.get(), left + half - 8, top + half - 8, 16);

            int txtX = left + height + 4;
            int txtYC = top + half;

            var desc = getDesc();
            int txtY = txtYC - (desc != null ? 8 : 4);

            guiGraphics.drawString(font, playerName(), txtX, txtY, playerNameColor);

            if (desc != null) {
                txtY += 10;
                guiGraphics.drawString(font, desc, txtX, txtY, 0xFFFFFF);
            }
        }
    }

    public static class PlayerStatusEntry extends PlayerEntry {
        private final Button removeButton;
        private final Component statusText;
        private final int borderColor;
        private final @Nullable OnlineFriendStatus.JoinableGame game;

        public PlayerStatusEntry(Minecraft mc, GameProfile player, Supplier<PlayerSkin> skinGetter, Presence presence, @Nullable OnlineFriendStatus.JoinableGame game) {
            super(mc.font, player, presence.color(), skinGetter);

            this.borderColor = presence.color();
            this.statusText = presence.getText();
            this.game = game;

            this.removeButton = Button.builder(Component.empty(), b -> {}).build();
            this.children.add(this.removeButton);
        }

        public PlayerStatusEntry(Minecraft mc, FriendsMenuState.ListFriend lf) {
            this(mc, lf.profile(), lf.skinGetter(), lf.presence(), lf.game());
        }

        @Override
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            super.render(guiGraphics, index, top, left, width, height, mouseX, mouseY, hovering, partialTick);

            int bx = left + width - 18;
            int by = top + (height / 2) - 9;
            this.removeButton.setRectangle(18, 18, bx, by);
            this.removeButton.render(guiGraphics, mouseX, mouseY, partialTick);

            guiGraphics.blitSprite(this.removeButton.isHoveredOrFocused() ? REMOVE_PLAYER_SEL_SPRITE : REMOVE_PLAYER_SPRITE,
                    bx + 1, by + 1, 16, 16);
        }

        @Override
        protected @Nullable Component getDesc() {
            return statusText;
        }

        @Override
        protected int avatarBorderColor() {
            return borderColor;
        }
    }

    public static class SelfStatusEntry extends PlayerStatusEntry {
        private final AbstractWidget optionButton;

        public SelfStatusEntry(Minecraft mc) {
            super(mc, mc.getGameProfile(), mc.getSkinManager().lookupInsecure(mc.getGameProfile()), Presence.forGame(mc), null);

            optionButton = VanillaOptionsAccess.getStatusVisibilityOption(mc.options).createButton(mc.options);
            this.children.add(optionButton);
        }

        @Override
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            super.render(guiGraphics, index, top, left, width, height, mouseX, mouseY, hovering, partialTick);

            int bwid = 100;
            optionButton.setRectangle(bwid, 18, left + width - bwid, top + (height / 2) - 9);

            optionButton.render(guiGraphics, mouseX, mouseY, partialTick);
        }

        @Override
        protected String playerName() {
            return this.playerProfile.getName();
        }
    }
}
