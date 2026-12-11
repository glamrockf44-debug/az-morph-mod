package azrael.azmorph.client.mixin;

import azrael.azmorph.client.MorphRuntime;
import azrael.azmorph.client.config.Morph;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the body sliders to the local player's model after vanilla animation. */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
	private void azmorph$applyMorph(AvatarRenderState state, CallbackInfo ci) {
		if (!MorphRuntime.isLocal(state.id)) return;
		Morph m = MorphRuntime.morph();
		if (m.isDefaultBody()) return;
		HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;

		scale(model.head, m.headSize, m.headSize, m.headSize);

		model.body.xScale *= m.bodyWidth;
		float shoulderShift = 4.0f * (m.bodyWidth - 1.0f) + 2.0f * (m.armSize - 1.0f) * 0.5f;
		model.rightArm.x -= shoulderShift;
		model.leftArm.x += shoulderShift;
		scale(model.rightArm, m.armSize, m.armLength, m.armSize);
		scale(model.leftArm, m.armSize, m.armLength, m.armSize);

		model.rightLeg.x *= m.bodyWidth;
		model.leftLeg.x *= m.bodyWidth;
		scale(model.rightLeg, m.bodyWidth, m.legLength, 1.0f);
		scale(model.leftLeg, m.bodyWidth, m.legLength, 1.0f);
	}

	private static void scale(ModelPart part, float x, float y, float z) {
		part.xScale *= x;
		part.yScale *= y;
		part.zScale *= z;
	}
}
