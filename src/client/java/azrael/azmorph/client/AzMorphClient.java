package azrael.azmorph.client;

import azrael.azmorph.client.config.MorphConfig;
import azrael.azmorph.client.render.CosmeticLayer;
import azrael.azmorph.client.screen.MorphScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

public class AzMorphClient implements ClientModInitializer {
	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("azmorph", "main"));
	public static KeyMapping openKey;

	@Override
	@SuppressWarnings("unchecked")
	public void onInitializeClient() {
		MorphConfig.load();
		openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.azmorph.open", InputConstants.Type.KEYBOARD, InputConstants.KEY_M, CATEGORY));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (openKey.consumeClick()) {
				if (mc.player != null && mc.gui.screen() == null) mc.gui.setScreen(new MorphScreen());
			}
		});

		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatar) {
				helper.register(new CosmeticLayer((RenderLayerParent<AvatarRenderState, PlayerModel>) (Object) avatar));
			}
		});
		MorphConfig.LOG.info("[AZ Morph] ready - press M to open the Morph screen");
	}
}
