package dev.kodin.one.mixin.client;

import dev.kodin.one.gallery.chromegristle.implant.ImplantStateAttachments;
import dev.kodin.one.gallery.chromegristle.implant.domain.PlayerImplantState;
import dev.kodin.one.gallery.chromegristle.implant.render.ImplantPlayerRenderLayer;

import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin<AvatarlikeEntity extends Avatar & ClientAvatarEntity> {
	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
			at = @At("RETURN")
	)
	private void one$copyImplantsToRenderState(
			AvatarlikeEntity entity,
			AvatarRenderState renderState,
			float partialTicks,
			CallbackInfo callbackInfo
	) {
		renderState.setData(
				ImplantPlayerRenderLayer.IMPLANTS,
				entity.getAttachedOrElse(ImplantStateAttachments.PLAYER_IMPLANTS, PlayerImplantState.EMPTY)
		);
	}
}
