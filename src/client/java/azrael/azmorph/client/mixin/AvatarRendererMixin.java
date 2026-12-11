package azrael.azmorph.client.mixin;

import azrael.azmorph.client.MorphRuntime;
import azrael.azmorph.client.config.Morph;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Overall size, and lifts the model so longer or shorter legs still stand on the ground. */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
	@Inject(method = "scale(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At("TAIL"))
	private void azmorph$scale(AvatarRenderState state, PoseStack poseStack, CallbackInfo ci) {
		if (!MorphRuntime.isLocal(state.id)) return;
		Morph m = MorphRuntime.morph();
		if (m.overallScale != 1.0f) poseStack.scale(m.overallScale, m.overallScale, m.overallScale);
		if (m.legLength != 1.0f) {
			// Model space is flipped (y down). Legs are 12px long; move the whole model so the feet stay on the floor.
			poseStack.translate(0.0f, -12.0f * (m.legLength - 1.0f) / 16.0f, 0.0f);
		}
	}
}
