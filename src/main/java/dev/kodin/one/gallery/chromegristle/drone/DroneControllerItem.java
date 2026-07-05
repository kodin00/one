package dev.kodin.one.gallery.chromegristle.drone;

import java.util.Comparator;
import java.util.Optional;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Field remote for a bound drone.
 *
 * <ul>
 *   <li>Click a container (chest etc.): assign it as the drone's storage.</li>
 *   <li>Click any other block twice: mark two corners of a quarry rectangle —
 *       the drone digs the whole area down to bedrock, hauling cargo to the
 *       assigned storage whenever it fills up.</li>
 *   <li>Sneak + click a block: cancel marking / stop the quarry.</li>
 *   <li>Click the air: switch between Follow and Guard.</li>
 *   <li>Sneak + click the air: status readout.</li>
 * </ul>
 */
public final class DroneControllerItem extends Item {
	private static final double COMMAND_RANGE = 32.0;
	/** Largest allowed quarry footprint per axis. */
	private static final int MAX_QUARRY_SPAN = 16;

	public DroneControllerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (!(context.getLevel() instanceof ServerLevel level) || player == null) {
			return InteractionResult.SUCCESS;
		}

		Optional<DroneEntity> nearest = findNearestOwned(level, player);
		if (nearest.isEmpty()) {
			player.sendOverlayMessage(Component.translatable("message.one.drone.not_found"));
			return InteractionResult.FAIL;
		}
		DroneEntity drone = nearest.orElseThrow();
		BlockPos clicked = context.getClickedPos();

		if (player.isShiftKeyDown()) {
			drone.setState(drone.state().clearQuarry());
			player.sendOverlayMessage(Component.translatable("message.one.drone.quarry_cleared"));
			return InteractionResult.SUCCESS;
		}

		if (level.getBlockEntity(clicked) instanceof Container) {
			drone.setState(drone.state().withStorage(clicked));
			player.sendOverlayMessage(
					Component.translatable("message.one.drone.storage_assigned", clicked.toShortString()));
			return InteractionResult.SUCCESS;
		}

		DroneState state = drone.state();
		Optional<BlockPos> markA = state.markA();
		if (markA.isEmpty()) {
			drone.setState(state.withMarkA(clicked));
			player.sendOverlayMessage(
					Component.translatable("message.one.drone.corner_set", clicked.toShortString()));
			return InteractionResult.SUCCESS;
		}

		BlockPos first = markA.orElseThrow();
		if (Math.abs(first.getX() - clicked.getX()) + 1 > MAX_QUARRY_SPAN
				|| Math.abs(first.getZ() - clicked.getZ()) + 1 > MAX_QUARRY_SPAN) {
			drone.setState(state.clearQuarry());
			player.sendOverlayMessage(
					Component.translatable("message.one.drone.area_too_large", MAX_QUARRY_SPAN, MAX_QUARRY_SPAN));
			return InteractionResult.FAIL;
		}

		drone.setState(state.withQuarry(first, clicked));
		player.sendOverlayMessage(Component.translatable(
				"message.one.drone.quarry_set",
				first.toShortString(),
				clicked.toShortString()
		));
		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}

		Optional<DroneEntity> nearest = findNearestOwned(serverLevel, player);
		if (nearest.isEmpty()) {
			player.sendOverlayMessage(Component.translatable("message.one.drone.not_found"));
			return InteractionResult.FAIL;
		}

		DroneEntity drone = nearest.orElseThrow();
		if (player.isShiftKeyDown()) {
			player.sendOverlayMessage(Component.translatable(
							"message.one.drone.status",
							drone.state().mode().serializedName(),
							drone.batteryPercent(),
							drone.bufferedStacks()
					));
		} else {
			DroneMode mode = drone.cycleMode();
			player.sendOverlayMessage(Component.translatable("message.one.drone.mode", mode.serializedName()));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay display,
			Consumer<Component> tooltip,
			TooltipFlag flag
	) {
		super.appendHoverText(stack, context, display, tooltip, flag);
		for (int line = 1; line <= 5; line++) {
			tooltip.accept(Component.translatable("tooltip.one.drone_controller." + line)
					.withStyle(ChatFormatting.GRAY));
		}
	}

	private static Optional<DroneEntity> findNearestOwned(ServerLevel level, Player player) {
		AABB search = player.getBoundingBox().inflate(COMMAND_RANGE);
		return level.getEntitiesOfClass(DroneEntity.class, search, drone -> drone.isOwnedBy(player))
				.stream()
				.min(Comparator.comparingDouble(drone -> drone.distanceToSqr(player)));
	}
}
