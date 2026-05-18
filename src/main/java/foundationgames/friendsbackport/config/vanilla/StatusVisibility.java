package foundationgames.friendsbackport.config.vanilla;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum StatusVisibility implements StringRepresentable {
    EVERYTHING("all", "everything"),
    ONLINE_ONLY("limited", "online_only"),
    OFFLINE("none", "always_offline");

    public static final Codec<StatusVisibility> CODEC = StringRepresentable.fromEnum(StatusVisibility::values);

    public final String vanillaName;
    public final Component label;
    public final Component tooltip;

    StatusVisibility(String vanillaName, String tlKey) {
        this.vanillaName = vanillaName;
        this.label = Component.translatable("options.friendsbackport.status." + tlKey);
        this.tooltip = Component.translatable("options.friendsbackport.status." + tlKey + ".tooltip");
    }

    @Override
    public String getSerializedName() {
        return this.vanillaName;
    }
}
