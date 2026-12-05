package ru.zclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.zclient.modules.render.NoHurtCam;

/**
 * Cancels the hurt camera bob while the NoHurtCam module is enabled.
 * The mixins config uses required=false, so even if the target method
 * signature ever changes the game still starts normally.
 */
@Mixin(GameRenderer.class)
public class NoHurtCamMixin {
	@Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
	private void zclient$bobHurt(PoseStack matrices, float partialTick, CallbackInfo ci) {
		if (NoHurtCam.isActive()) {
			ci.cancel();
		}
	}
}
