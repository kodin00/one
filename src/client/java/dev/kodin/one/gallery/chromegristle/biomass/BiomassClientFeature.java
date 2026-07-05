package dev.kodin.one.gallery.chromegristle.biomass;

import dev.kodin.one.gallery.chromegristle.biomass.entity.BiomassEntities;
import dev.kodin.one.gallery.chromegristle.biomass.entity.BloatedCarrierEntity;
import dev.kodin.one.gallery.chromegristle.biomass.entity.FleshHuskEntity;
import dev.kodin.one.gallery.chromegristle.biomass.entity.FleshWardenEntity;
import dev.kodin.one.gallery.chromegristle.biomass.entity.ParasiteCrawlerEntity;
import dev.kodin.one.gallery.chromegristle.biomass.world.BiomassWorldgen;
import com.geckolib.renderer.GeoEntityRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.particles.ParticleTypes;

/**
 * Client bootstrap for Biomass.
 *
 * <p>All Biomass creatures use GeckoLib's defaulted entity asset convention,
 * keeping their Java render registration tiny and their geometry data-driven.</p>
 */
public final class BiomassClientFeature {
    private BiomassClientFeature() {
    }

    public static void initialize() {
        EntityRenderers.register(
                BiomassEntities.PARASITE_CRAWLER,
                context -> new GeoEntityRenderer<ParasiteCrawlerEntity, LivingEntityRenderState>(
                        context,
                        BiomassEntities.PARASITE_CRAWLER
                ).withScale(0.75F)
        );
        EntityRenderers.register(
                BiomassEntities.BLOATED_CARRIER,
                context -> new GeoEntityRenderer<BloatedCarrierEntity, LivingEntityRenderState>(
                        context,
                        BiomassEntities.BLOATED_CARRIER
                )
        );
        EntityRenderers.register(
                BiomassEntities.FLESH_WARDEN,
                context -> new GeoEntityRenderer<FleshWardenEntity, LivingEntityRenderState>(
                        context,
                        BiomassEntities.FLESH_WARDEN
                ).withScale(1.15F)
        );
        EntityRenderers.register(
                BiomassEntities.FLESH_HUSK,
                context -> new GeoEntityRenderer<FleshHuskEntity, LivingEntityRenderState>(
                        context,
                        BiomassEntities.FLESH_HUSK
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null || client.player.tickCount % 10 != 0) {
                return;
            }

            boolean biomass = client.level.getBiome(client.player.blockPosition())
                    .unwrapKey()
                    .map(BiomassWorldgen.BIOMASS::equals)
                    .orElse(false);

            if (biomass) {
                client.level.addParticle(
                        ParticleTypes.MYCELIUM,
                        client.player.getRandomX(6.0),
                        client.player.getY() + client.player.getRandom().nextDouble() * 2.0,
                        client.player.getRandomZ(6.0),
                        0.0,
                        0.01,
                        0.0
                );
            }
        });
    }
}
