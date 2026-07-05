package dev.kodin.one.gallery.chromegristle.drone;

import com.geckolib.renderer.GeoEntityRenderer;

import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public final class DroneClientFeature {
	private DroneClientFeature() {
	}

	public static void initialize() {
		EntityRenderers.register(
				DroneFeature.DRONE,
				context -> new GeoEntityRenderer<DroneEntity, LivingEntityRenderState>(context, DroneFeature.DRONE)
						.withScale(0.85F)
		);
	}
}
