package dev.kodin.one.gallery.chromegristle.drone;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;

public final class DroneChassisItem extends Item {
	public DroneChassisItem(Properties properties) {
		super(properties);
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
		tooltip.accept(Component.translatable("tooltip.one.drone_chassis.1")
				.withStyle(ChatFormatting.GRAY));
		tooltip.accept(Component.translatable("tooltip.one.drone_chassis.2")
				.withStyle(ChatFormatting.DARK_GRAY));
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (!(context.getLevel() instanceof ServerLevel level)) {
			return InteractionResult.SUCCESS;
		}

		if (context.getPlayer() == null) {
			return InteractionResult.FAIL;
		}

		boolean alreadyDeployed = !level.getEntitiesOfClass(
				DroneEntity.class,
				new AABB(context.getPlayer().blockPosition()).inflate(128.0),
				drone -> drone.isOwnedBy(context.getPlayer())
		).isEmpty();

		if (alreadyDeployed) {
			context.getPlayer().sendSystemMessage(Component.translatable("message.one.drone.already_deployed"));
			return InteractionResult.FAIL;
		}

		DroneEntity drone = DroneFeature.DRONE.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
		if (drone == null) {
			return InteractionResult.FAIL;
		}

		Vec3 position = context.getClickLocation().add(0.0, 0.75, 0.0);
		drone.snapTo(position.x, position.y, position.z, context.getRotation(), 0.0F);
		drone.setState(drone.state().withOwner(context.getPlayer().getUUID()));
		level.addFreshEntity(drone);

		if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
			context.getItemInHand().shrink(1);
		}

		return InteractionResult.SUCCESS;
	}
}
