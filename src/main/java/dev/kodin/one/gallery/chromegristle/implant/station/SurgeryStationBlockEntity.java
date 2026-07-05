package dev.kodin.one.gallery.chromegristle.implant.station;

import dev.kodin.one.gallery.chromegristle.implant.ImplantFeature;
import dev.kodin.one.gallery.chromegristle.implant.ImplantStateAttachments;
import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantType;
import dev.kodin.one.gallery.chromegristle.implant.domain.PlayerImplantState;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The station itself stores nothing — it is a menu provider for the body
 * screen and a passive charger for nearby Spinal Battery implants.
 */
public final class SurgeryStationBlockEntity extends BlockEntity implements ExtendedMenuProvider<BlockPos> {
    public SurgeryStationBlockEntity(BlockPos pos, BlockState state) {
        super(ImplantFeature.SURGERY_STATION_BLOCK_ENTITY, pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.one.chrome_and_gristle.surgery_station");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new SurgeryStationMenu(containerId, inventory, worldPosition);
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayer player) {
        return worldPosition;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SurgeryStationBlockEntity station) {
        if (level.isClientSide()) {
            return;
        }
        Player player = level.getNearestPlayer(
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                3.5,
                false
        );
        if (player == null) {
            return;
        }
        PlayerImplantState implants = ImplantStateAttachments.get(player);
        if (implants.has(ImplantType.SPINAL_BATTERY)
                && implants.energy() < PlayerImplantState.MAX_ENERGY) {
            ImplantStateAttachments.set(player, implants.addEnergy(5));
        }
    }
}
