package azrael.azmorph.client.render;

import azrael.azmorph.client.MorphRuntime;
import azrael.azmorph.client.config.Morph;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Draws the cat ears, tail and wings (tinted cuboids) on the local player. */
public class CosmeticLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	public static final Identifier WHITE = Identifier.fromNamespaceAndPath("azmorph", "textures/entity/white.png");

	private final CosmeticModel ears = CosmeticModel.create(CosmeticModel.Kind.CAT_EARS);
	private final CosmeticModel tail = CosmeticModel.create(CosmeticModel.Kind.TAIL);
	private final CosmeticModel wings = CosmeticModel.create(CosmeticModel.Kind.WINGS);

	public CosmeticLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
		if (state.isInvisible || !MorphRuntime.isLocal(state.id)) return;
		Morph m = MorphRuntime.morph();
		if (!m.catEars && !m.tail && !m.wings) return;
		int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0f);
		RenderType type = RenderTypes.entityCutout(WHITE);
		if (m.catEars) collector.submitModel(ears, state, poseStack, type, light, overlay, argb(m.catEarsColor), null, state.outlineColor);
		if (m.tail) collector.submitModel(tail, state, poseStack, type, light, overlay, argb(m.tailColor), null, state.outlineColor);
		if (m.wings) collector.submitModel(wings, state, poseStack, type, light, overlay, argb(m.wingsColor), null, state.outlineColor);
	}

	private static int argb(int rgb) {
		return 0xFF000000 | (rgb & 0xFFFFFF);
	}
}
