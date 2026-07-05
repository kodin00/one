package dev.kodin.one.gallery.chromegristle.biomass.world;

import dev.kodin.one.gallery.chromegristle.biomass.content.BiomassBlocks;
import net.minecraft.world.level.levelgen.SurfaceRules;
import terrablender.api.SurfaceRuleManager;

public final class BiomassSurfaceRules {
    private BiomassSurfaceRules() {
    }

    public static SurfaceRuleManager.RuleBuilder create() {
        return biomes -> {
            SurfaceRules.RuleSource muscle = SurfaceRules.state(BiomassBlocks.MUSCLE.defaultBlockState());
            SurfaceRules.RuleSource vein = SurfaceRules.state(BiomassBlocks.VEIN.defaultBlockState());

            return SurfaceRules.ifTrue(
                    SurfaceRules.isBiome(biomes, BiomassWorldgen.BIOMASS),
                    SurfaceRules.sequence(
                            SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, muscle),
                            SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, vein)
                    )
            );
        };
    }
}
