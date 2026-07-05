package dev.kodin.one.gallery.chromegristle.implant.render;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantSlot;
import dev.kodin.one.gallery.chromegristle.implant.domain.PlayerImplantState;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

public final class ImplantPlayerRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	public static final RenderStateDataKey<PlayerImplantState> IMPLANTS =
			RenderStateDataKey.create(() -> "one chrome and gristle implants");

	private static final Identifier TEXTURE =
			Identifier.fromNamespaceAndPath("one", "textures/entity/player/implants.png");

	private final PlayerModel implantModel;

	public ImplantPlayerRenderLayer(
			RenderLayerParent<AvatarRenderState, PlayerModel> parent,
			PlayerModel implantModel
	) {
		super(parent);
		this.implantModel = implantModel;
	}

	@Override
	public void submit(
			PoseStack poseStack,
			SubmitNodeCollector nodeCollector,
			int light,
			AvatarRenderState renderState,
			float limbAngle,
			float limbDistance
	) {
		PlayerImplantState implants = renderState.getData(IMPLANTS);

		if (implants == null || implants.installed().isEmpty()) {
			return;
		}

		implantModel.allParts().forEach(part -> part.visible = false);
		implantModel.head.visible = implants.in(ImplantSlot.EYES).isPresent() || implants.mutated();
		implantModel.leftArm.visible = implants.in(ImplantSlot.ARM_LEFT).isPresent() || implants.mutated();
		implantModel.rightArm.visible = implants.in(ImplantSlot.ARM_RIGHT).isPresent() || implants.mutated();
		implantModel.body.visible = implants.in(ImplantSlot.SPINE).isPresent()
				|| implants.in(ImplantSlot.TORSO).isPresent()
				|| implants.mutated();

		coloredCutoutModelCopyLayerRender(
				implantModel,
				TEXTURE,
				poseStack,
				nodeCollector,
				light,
				renderState,
				0xFFFFFFFF,
				OverlayTexture.NO_OVERLAY
		);
	}
}
