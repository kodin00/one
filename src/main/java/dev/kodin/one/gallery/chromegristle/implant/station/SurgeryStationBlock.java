package dev.kodin.one.gallery.chromegristle.implant.station;

import com.mojang.serialization.MapCodec;
import dev.kodin.one.gallery.chromegristle.implant.ImplantFeature;
import dev.kodin.one.gallery.chromegristle.implant.ImplantStateAttachments;
import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantSlot;
import dev.kodin.one.gallery.chromegristle.implant.domain.PlayerImplantState;
import dev.kodin.one.gallery.chromegristle.implant.item.ImplantItem;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class SurgeryStationBlock extends BaseEntityBlock {
    public SurgeryStationBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SurgeryStationBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SurgeryStationBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        return createTickerHelper(
                type,
                ImplantFeature.SURGERY_STATION_BLOCK_ENTITY,
                SurgeryStationBlockEntity::tick
        );
    }

    /**
     * The station only reacts to two things: an implant in hand (installs it
     * directly) or an empty hand (opens the body screen where installed
     * chrome can be inspected and removed). Any other held item passes
     * through, so the station never swallows an unrelated right-click.
     */
    @Override
    public InteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        if (!(stack.getItem() instanceof ImplantItem implantItem)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        PlayerImplantState current = ImplantStateAttachments.get(player);
        Optional<ImplantSlot> openSlot = implantItem.supportedSlots().stream()
                .filter(slot -> current.in(slot).isEmpty())
                .findFirst();
        if (openSlot.isEmpty()) {
            return InteractionResult.FAIL;
        }
        ImplantStateAttachments.set(player, current.install(openSlot.get(), implantItem.implantType()));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hit
    ) {
        if (!level.isClientSide()) {
            MenuProvider provider = state.getMenuProvider(level, pos);
            if (provider != null) {
                player.openMenu(provider);
            }
        }
        return InteractionResult.SUCCESS;
    }

}
