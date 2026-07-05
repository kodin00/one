package dev.kodin.one.gallery.chromegristle.biomass.content;

import dev.kodin.one.gallery.chromegristle.biomass.entity.BiomassEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A fragile sac that releases a crawler when harvested.
 */
public final class PulseSacBlock extends Block {
    public PulseSacBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel serverLevel) {
            BiomassEntities.PARASITE_CRAWLER.spawn(serverLevel, pos.above(), EntitySpawnReason.TRIGGERED);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
