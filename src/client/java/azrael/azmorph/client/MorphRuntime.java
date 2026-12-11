package azrael.azmorph.client;

import azrael.azmorph.client.config.Morph;
import azrael.azmorph.client.config.MorphConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Small helpers shared by the mixins and render layer. */
public final class MorphRuntime {
	private MorphRuntime() {}

	/** True when a render state with this entity id belongs to the player using this client. */
	public static boolean isLocal(int entityId) {
		LocalPlayer p = Minecraft.getInstance().player;
		return p != null && p.getId() == entityId;
	}

	public static Morph morph() {
		return MorphConfig.get().current;
	}
}
