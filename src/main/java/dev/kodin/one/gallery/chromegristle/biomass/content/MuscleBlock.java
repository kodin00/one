package dev.kodin.one.gallery.chromegristle.biomass.content;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Soft organic terrain that drags at entities walking through its collision.
 */
public final class MuscleBlock extends Block {
    public MuscleBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity,
            InsideBlockEffectApplier effectApplier,
            boolean intersects
    ) {
        entity.makeStuckInBlock(state, new Vec3(0.78D, 0.9D, 0.78D));
    }
}
