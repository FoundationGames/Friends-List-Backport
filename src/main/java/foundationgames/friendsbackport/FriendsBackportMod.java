package foundationgames.friendsbackport;

import foundationgames.friendsbackport.api.FriendsAPI;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FriendsBackportMod implements ClientModInitializer {
	public static final String ID = "friendsbackport";
	public static final Logger LOG = LoggerFactory.getLogger(ID);

	@Override
	public void onInitializeClient() {
		ClientTickEvents.START_CLIENT_TICK.register(game -> FriendsAPI.get(game).tick());
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(ID, path);
	}
}