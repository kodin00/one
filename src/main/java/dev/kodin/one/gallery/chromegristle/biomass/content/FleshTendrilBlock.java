package dev.kodin.one.gallery.chromegristle.biomass.content;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A twitching strand of ligament that sprouts from biomass terrain. Purely
 * decorative gore — walk-through, breaks instantly, softly luminous.
 */
public final class FleshTendrilBlock extends VegetationBlock {
    private static final VoxelShape SHAPE = box(3.0, 0.0, 3.0, 13.0, 13.0, 13.0);

    public FleshTendrilBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() {
        return simpleCodec(FleshTendrilBlock::new);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BiomassBlocks.MUSCLE)
                || state.is(BiomassBlocks.VEIN)
                || state.is(BiomassBlocks.BONE_SPIRE)
                || state.is(BlockTags.DIRT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
