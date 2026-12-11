package azrael.azmorph.client.mixin;

import azrael.azmorph.client.LocalSkins;
import azrael.azmorph.client.config.Morph;
import azrael.azmorph.client.config.MorphConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Swaps in the local skin file and the slim/classic arm choice, for the player on this client only. */
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
	@Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
	private void azmorph$localSkin(CallbackInfoReturnable<PlayerSkin> cir) {
		if ((Object) this != Minecraft.getInstance().player) return;
		Morph m = MorphConfig.get().current;
		PlayerSkin skin = cir.getReturnValue();
		if (skin == null) return;
		ClientAsset.Texture body = skin.body();
		ClientAsset.ResourceTexture local = LocalSkins.currentTexture();
		if (local != null) body = local;
		PlayerModelType model = skin.model();
		if (Morph.ARMS_SLIM.equals(m.armStyle)) model = PlayerModelType.SLIM;
		else if (Morph.ARMS_CLASSIC.equals(m.armStyle)) model = PlayerModelType.WIDE;
		if (body != skin.body() || model != skin.model()) {
			cir.setReturnValue(new PlayerSkin(body, skin.cape(), skin.elytra(), model, skin.secure()));
		}
	}
}
