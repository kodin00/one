package dev.kodin.one.gallery.chromegristle.biomass.world;

import com.mojang.serialization.Codec;

import dev.kodin.one.gallery.chromegristle.biomass.content.BiomassBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Scatters flesh tendrils across the biomass surface around the origin.
 * (26.2 has no vanilla random_patch feature, so this stays hand-rolled.)
 */
public final class TendrilPatchFeature extends Feature<NoneFeatureConfiguration> {
    public TendrilPatchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        BlockState tendril = BiomassBlocks.FLESH_TENDRIL.defaultBlockState();

        boolean placedAny = false;
        int tries = 24 + random.nextInt(16);
        for (int i = 0; i < tries; i++) {
            int x = origin.getX() + random.nextInt(13) - 6;
            int z = origin.getZ() + random.nextInt(13) - 6;
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
            if (level.getBlockState(pos).isAir() && tendril.canSurvive(level, pos)) {
                setBlock(level, pos, tendril);
                placedAny = true;
            }
        }
        return placedAny;
    }
}
