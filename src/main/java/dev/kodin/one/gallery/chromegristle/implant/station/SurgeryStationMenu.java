package dev.kodin.one.gallery.chromegristle.implant.station;

import dev.kodin.one.gallery.chromegristle.implant.ImplantFeature;
import dev.kodin.one.gallery.chromegristle.implant.ImplantStateAttachments;
import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantSlot;
import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantType;
import dev.kodin.one.gallery.chromegristle.implant.domain.PlayerImplantState;
import dev.kodin.one.gallery.chromegristle.implant.item.ImplantItem;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The "operating table" view of the player's body: one slot per implant
 * location. The slots mirror {@code PlayerImplantState} — placing an implant
 * installs it, taking it out uninstalls it. There is no hidden inventory.
 */
public final class SurgeryStationMenu extends AbstractContainerMenu {
    /** Screen-space positions for each body slot (humanoid layout). */
    public static final Map<ImplantSlot, int[]> BODY_SLOT_POSITIONS = Map.of(
            ImplantSlot.EYES, new int[]{80, 18},
            ImplantSlot.ARM_RIGHT, new int[]{56, 40},
            ImplantSlot.TORSO, new int[]{80, 40},
            ImplantSlot.ARM_LEFT, new int[]{104, 40},
            ImplantSlot.SPINE, new int[]{80, 62}
    );
    private static final ImplantSlot[] BODY_ORDER = ImplantSlot.values();
    public static final int BODY_SLOT_COUNT = BODY_ORDER.length;

    private final Player player;
    private final BlockPos stationPos;
    private final SimpleContainer body;
    private boolean populating;

    public SurgeryStationMenu(int containerId, Inventory playerInventory, BlockPos stationPos) {
        super(ImplantFeature.SURGERY_STATION_MENU, containerId);
        this.player = playerInventory.player;
        this.stationPos = stationPos;
        this.body = new SimpleContainer(BODY_SLOT_COUNT) {
            @Override
            public void setChanged() {
                super.setChanged();
                syncBodyToState();
            }
        };

        populating = true;
        PlayerImplantState state = ImplantStateAttachments.get(player);
        for (int i = 0; i < BODY_ORDER.length; i++) {
            ImplantType installed = state.installed().get(BODY_ORDER[i]);
            body.setItem(i, installed == null ? ItemStack.EMPTY : new ItemStack(ImplantFeature.itemFor(installed)));
        }
        populating = false;

        for (int i = 0; i < BODY_ORDER.length; i++) {
            int[] at = BODY_SLOT_POSITIONS.get(BODY_ORDER[i]);
            addSlot(new BodySlot(body, i, at[0], at[1], BODY_ORDER[i]));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    public BlockPos stationPos() {
        return stationPos;
    }

    public ImplantSlot bodySlotAt(int index) {
        return BODY_ORDER[index];
    }

    private void syncBodyToState() {
        if (populating || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        PlayerImplantState current = ImplantStateAttachments.get(serverPlayer);
        EnumMap<ImplantSlot, ImplantType> installed = new EnumMap<>(ImplantSlot.class);
        for (int i = 0; i < BODY_ORDER.length; i++) {
            if (body.getItem(i).getItem() instanceof ImplantItem implantItem
                    && implantItem.implantType().supports(BODY_ORDER[i])) {
                installed.put(BODY_ORDER[i], implantItem.implantType());
            }
        }
        ImplantStateAttachments.set(serverPlayer, new PlayerImplantState(
                installed,
                current.energy(),
                current.opticEnabled()
        ));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index < BODY_SLOT_COUNT) {
            if (!moveItemStackTo(stack, BODY_SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.getItem() instanceof ImplantItem implantItem) {
            boolean moved = false;
            for (int i = 0; i < BODY_SLOT_COUNT && !moved; i++) {
                Slot bodySlot = slots.get(i);
                if (!bodySlot.hasItem() && implantItem.implantType().supports(BODY_ORDER[i])) {
                    moved = moveItemStackTo(stack, i, i + 1, false);
                }
            }
            if (!moved) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(
                stationPos.getX() + 0.5,
                stationPos.getY() + 0.5,
                stationPos.getZ() + 0.5
        ) <= 64.0;
    }

    private static final class BodySlot extends Slot {
        private final ImplantSlot bodySlot;

        BodySlot(SimpleContainer container, int index, int x, int y, ImplantSlot bodySlot) {
            super(container, index, x, y);
            this.bodySlot = bodySlot;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof ImplantItem implantItem
                    && implantItem.implantType().supports(bodySlot);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
