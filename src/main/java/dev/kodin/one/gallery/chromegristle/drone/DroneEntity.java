package dev.kodin.one.gallery.chromegristle.drone;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class DroneEntity extends PathfinderMob implements GeoEntity {
	private static final RawAnimation HOVER = RawAnimation.begin().thenLoop("animation.drone.hover");
	private static final RawAnimation MOVE = RawAnimation.begin().thenLoop("animation.drone.move");

	/** Guard mode keeps the drone inside this shooting envelope. */
	private static final double GUARD_MIN_RANGE = 5.0;
	private static final double GUARD_MAX_RANGE = 12.0;
	private static final double GUARD_FIRE_RANGE = 16.0;
	private static final int CARGO_SLOTS = 9;

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
	private boolean warnedBatteryEmpty;
	private long lastCargoWarning = Long.MIN_VALUE;

	public DroneEntity(EntityType<? extends DroneEntity> type, Level level) {
		super(type, level);
		setNoGravity(true);
		// A hovering drone needs a flying move controller — the default
		// ground controller only walks, so a no-gravity mob would never
		// actually travel anywhere.
		moveControl = new FlyingMoveControl(this, 20, true);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		// Ground navigation cannot produce paths for an airborne mob; every
		// moveTo() silently failed with the inherited navigator.
		FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
		navigation.setCanFloat(true);
		return navigation;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return PathfinderMob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 20.0)
				.add(Attributes.MOVEMENT_SPEED, 0.32)
				.add(Attributes.FLYING_SPEED, 0.36)
				.add(Attributes.ATTACK_DAMAGE, 2.0)
				.add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
		// A machine on rotors does not break its legs — even when it powers
		// down mid-air and drops.
		return false;
	}

	@Override
	public void tick() {
		super.tick();

		if (!(level() instanceof ServerLevel serverLevel)) {
			return;
		}

		DroneState state = state();
		if (tickCount % 20 == 0 && state.battery() > 0) {
			state = DronePower.tickSecond(state);
			setState(state);
		}

		// A drained drone powers down and drops to the ground until it is
		// recharged (Surgery Station within 3 blocks, or the owner's
		// Spinal Battery nearby).
		setNoGravity(state.battery() > 0);

		ServerPlayer owner = state.owner()
				.map(id -> serverLevel.getServer().getPlayerList().getPlayer(id))
				.orElse(null);

		if (state.battery() == 0 || owner == null) {
			getNavigation().stop();
			if (owner != null && owner.level() == level()) {
				if (!warnedBatteryEmpty) {
					warnedBatteryEmpty = true;
					owner.sendOverlayMessage(Component.translatable("message.one.drone.battery_empty"));
				}
				recharge(serverLevel, owner);
			}
			return;
		}
		warnedBatteryEmpty = false;

		if (owner.level() != level()) {
			return;
		}

		switch (state.mode()) {
			case FOLLOW -> follow(owner, 3.0);
			case GUARD -> guard(serverLevel, owner);
			case MINE -> mineQuarry(serverLevel, owner, state);
		}

		collectNearbyItems(owner, state.mode());
		recharge(serverLevel, owner);
	}

	private void follow(ServerPlayer owner, double preferredDistance) {
		if (distanceToSqr(owner) > preferredDistance * preferredDistance) {
			getNavigation().moveTo(owner, 1.15);
		}
	}

	// ------------------------------------------------------------- guard

	private void guard(ServerLevel level, ServerPlayer owner) {
		LivingEntity threat = findGuardTarget(level, owner);
		if (threat == null) {
			follow(owner, 4.0);
			return;
		}

		// Keep a gunner's distance on its own: back off when the target
		// closes in, chase when it drifts out of range, hold otherwise.
		double distance = Math.sqrt(distanceToSqr(threat));
		if (distance > GUARD_MAX_RANGE) {
			getNavigation().moveTo(threat.getX(), threat.getY() + 2.0, threat.getZ(), 1.2);
		} else if (distance < GUARD_MIN_RANGE) {
			Vec3 away = position().subtract(threat.position());
			Vec3 retreat = away.lengthSqr() < 1.0E-4
					? position().add(0, 3, 0)
					: position().add(away.normalize().scale(GUARD_MAX_RANGE - distance)).add(0, 1.5, 0);
			getNavigation().moveTo(retreat.x, retreat.y, retreat.z, 1.25);
		} else if (getNavigation().isInProgress()) {
			getNavigation().stop();
		}

		getLookControl().setLookAt(threat, 30.0F, 30.0F);

		if (distance <= GUARD_FIRE_RANGE && tickCount % 40 == 0 && getSensing().hasLineOfSight(threat)) {
			shootArrowAt(level, threat);
		}
	}

	/**
	 * Guard is proactive: it opens fire on hostile mobs near the owner
	 * without waiting for anyone to take a hit first. Retaliation targets
	 * still take priority.
	 */
	private LivingEntity findGuardTarget(ServerLevel level, ServerPlayer owner) {
		LivingEntity retaliation = owner.getLastHurtByMob();
		if (retaliation != null && retaliation.isAlive() && retaliation != this) {
			return retaliation;
		}

		return level.getEntitiesOfClass(
						Mob.class,
						owner.getBoundingBox().inflate(12.0),
						mob -> mob instanceof Enemy && mob.isAlive() && getSensing().hasLineOfSight(mob))
				.stream()
				.min(Comparator.comparingDouble(owner::distanceToSqr))
				.orElse(null);
	}

	private void shootArrowAt(ServerLevel level, LivingEntity target) {
		Arrow arrow = new Arrow(level, this, new ItemStack(Items.ARROW), null);
		arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
		arrow.setBaseDamage(2.5);

		double dx = target.getX() - getX();
		double dy = target.getY(0.33) - arrow.getY();
		double dz = target.getZ() - getZ();
		double horizontal = Math.sqrt(dx * dx + dz * dz);
		arrow.shoot(dx, dy + horizontal * 0.15, dz, 1.6F, 4.0F);

		level.addFreshEntity(arrow);
		level.sendParticles(
				ParticleTypes.ELECTRIC_SPARK,
				getX(),
				getY(0.5),
				getZ(),
				4,
				0.15,
				0.15,
				0.15,
				0.02
		);
		playSound(SoundEvents.SKELETON_SHOOT, 0.8F, 1.4F);
	}

	// ------------------------------------------------------------- quarry

	private void mineQuarry(ServerLevel level, ServerPlayer owner, DroneState state) {
		if (!state.hasQuarry()) {
			setState(state.clearQuarry());
			return;
		}
		BlockPos min = state.quarryMin().orElseThrow();
		BlockPos max = state.quarryMax().orElseThrow();

		if (bufferedStacks() >= CARGO_SLOTS) {
			handleFullCargo(level, owner, state);
			return;
		}

		BlockPos target = findNextQuarryBlock(level, min, max);
		if (target == null) {
			finishQuarry(level, owner, state);
			return;
		}

		double targetX = target.getX() + 0.5;
		double targetY = target.getY() + 1.5;
		double targetZ = target.getZ() + 0.5;
		if (distanceToSqr(targetX, target.getY() + 0.5, targetZ) > 9.0) {
			if (tickCount % 10 == 0) {
				getNavigation().moveTo(targetX, targetY, targetZ, 1.2);
			}
			return;
		}

		if (tickCount % 10 == 0) {
			level.destroyBlock(target, true, this);
		}
	}

	/**
	 * Digs layer by layer: always the highest remaining breakable block in
	 * the marked rectangle, nearest column first, down to bedrock.
	 */
	private BlockPos findNextQuarryBlock(ServerLevel level, BlockPos min, BlockPos max) {
		for (int y = max.getY(); y >= level.getMinY(); y--) {
			BlockPos best = null;
			double bestDistance = Double.MAX_VALUE;
			for (int x = min.getX(); x <= max.getX(); x++) {
				for (int z = min.getZ(); z <= max.getZ(); z++) {
					BlockPos pos = new BlockPos(x, y, z);
					if (!isQuarryable(level, pos)) {
						continue;
					}
					double distance = distanceToSqr(x + 0.5, y + 0.5, z + 0.5);
					if (distance < bestDistance) {
						bestDistance = distance;
						best = pos;
					}
				}
			}
			if (best != null) {
				return best;
			}
		}
		return null;
	}

	private boolean isQuarryable(ServerLevel level, BlockPos pos) {
		BlockState blockState = level.getBlockState(pos);
		if (blockState.isAir() || !blockState.getFluidState().isEmpty()) {
			return false;
		}
		// unbreakables (bedrock etc.) end the column
		return blockState.getDestroySpeed(level, pos) >= 0.0F;
	}

	private void handleFullCargo(ServerLevel level, ServerPlayer owner, DroneState state) {
		Optional<BlockPos> storage = state.storage();
		Container container = storage
				.map(pos -> level.getBlockEntity(pos) instanceof Container c ? c : null)
				.orElse(null);

		if (container == null) {
			getNavigation().stop();
			warnCargoFull(owner, "message.one.drone.cargo_full_no_storage");
			return;
		}

		BlockPos storagePos = storage.orElseThrow();
		if (distanceToSqr(storagePos.getX() + 0.5, storagePos.getY() + 0.5, storagePos.getZ() + 0.5) > 9.0) {
			if (tickCount % 10 == 0) {
				getNavigation().moveTo(
						storagePos.getX() + 0.5,
						storagePos.getY() + 1.5,
						storagePos.getZ() + 0.5,
						1.2
				);
			}
			return;
		}

		depositBuffer(container);
		if (bufferedStacks() >= CARGO_SLOTS) {
			// storage is full too — hover and complain until space appears
			warnCargoFull(owner, "message.one.drone.storage_full");
		}
	}

	private void depositBuffer(Container container) {
		List<ItemStack> remaining = new ArrayList<>();
		for (ItemStack stored : getAttachedOrCreate(DroneAttachments.INVENTORY)) {
			ItemStack leftover = insertIntoContainer(container, stored.copy());
			if (!leftover.isEmpty()) {
				remaining.add(leftover);
			}
		}
		setAttached(DroneAttachments.INVENTORY, List.copyOf(remaining));
		container.setChanged();
		playSound(SoundEvents.ITEM_PICKUP, 0.6F, 0.8F);
	}

	private static ItemStack insertIntoContainer(Container container, ItemStack stack) {
		// first pass: top up matching stacks
		for (int slot = 0; slot < container.getContainerSize() && !stack.isEmpty(); slot++) {
			ItemStack existing = container.getItem(slot);
			if (ItemStack.isSameItemSameComponents(existing, stack)
					&& existing.getCount() < existing.getMaxStackSize()) {
				int moved = Math.min(stack.getCount(), existing.getMaxStackSize() - existing.getCount());
				existing.grow(moved);
				stack.shrink(moved);
			}
		}
		// second pass: empty slots
		for (int slot = 0; slot < container.getContainerSize() && !stack.isEmpty(); slot++) {
			if (container.getItem(slot).isEmpty()) {
				container.setItem(slot, stack.copy());
				stack = ItemStack.EMPTY;
			}
		}
		return stack;
	}

	private void finishQuarry(ServerLevel level, ServerPlayer owner, DroneState state) {
		// last delivery run before clocking out; anything the storage cannot
		// take stays on board for the owner to collect.
		if (bufferedStacks() > 0 && state.storage().isPresent()
				&& level.getBlockEntity(state.storage().orElseThrow()) instanceof Container container) {
			BlockPos storagePos = state.storage().orElseThrow();
			if (distanceToSqr(storagePos.getX() + 0.5, storagePos.getY() + 0.5, storagePos.getZ() + 0.5) > 9.0) {
				if (tickCount % 10 == 0) {
					getNavigation().moveTo(
							storagePos.getX() + 0.5,
							storagePos.getY() + 1.5,
							storagePos.getZ() + 0.5,
							1.2
					);
				}
				return;
			}
			depositBuffer(container);
		}
		setState(state.clearQuarry());
		owner.sendOverlayMessage(Component.translatable("message.one.drone.quarry_complete"));
	}

	private void warnCargoFull(ServerPlayer owner, String translationKey) {
		if (level().getGameTime() - lastCargoWarning >= 200) {
			lastCargoWarning = level().getGameTime();
			owner.sendOverlayMessage(Component.translatable(translationKey));
		}
	}

	// ------------------------------------------------------------- cargo

	private void collectNearbyItems(ServerPlayer owner, DroneMode mode) {
		double reach = mode == DroneMode.MINE ? 3.0 : 1.75;
		List<ItemEntity> drops = level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(reach), ItemEntity::isAlive);

		for (ItemEntity drop : drops) {
			ItemStack remainder = drop.getItem().copy();

			// While quarrying, everything goes to the drone's own cargo so
			// it can be delivered to the assigned storage; otherwise the
			// owner's pockets come first.
			if (mode != DroneMode.MINE && owner.getInventory().add(remainder)) {
				drop.discard();
				continue;
			}

			ItemStack afterBuffer = storeInBuffer(remainder);
			if (afterBuffer.isEmpty()) {
				drop.discard();
			} else {
				drop.setItem(afterBuffer);
			}
		}
	}

	private ItemStack storeInBuffer(ItemStack incoming) {
		List<ItemStack> next = new ArrayList<>();
		getAttachedOrCreate(DroneAttachments.INVENTORY).forEach(stack -> next.add(stack.copy()));
		ItemStack remainder = incoming.copy();

		for (ItemStack stored : next) {
			if (ItemStack.isSameItemSameComponents(stored, remainder) && stored.getCount() < stored.getMaxStackSize()) {
				int moved = Math.min(remainder.getCount(), stored.getMaxStackSize() - stored.getCount());
				stored.grow(moved);
				remainder.shrink(moved);

				if (remainder.isEmpty()) {
					break;
				}
			}
		}

		if (!remainder.isEmpty() && next.size() < CARGO_SLOTS) {
			next.add(remainder.copy());
			remainder = ItemStack.EMPTY;
		}

		setAttached(DroneAttachments.INVENTORY, List.copyOf(next));
		return remainder;
	}

	private void dumpBuffer(Player player) {
		List<ItemStack> remaining = new ArrayList<>();

		for (ItemStack stored : getAttachedOrCreate(DroneAttachments.INVENTORY)) {
			ItemStack remainder = stored.copy();
			player.getInventory().add(remainder);

			if (!remainder.isEmpty()) {
				remaining.add(remainder);
			}
		}

		setAttached(DroneAttachments.INVENTORY, List.copyOf(remaining));
	}

	@Override
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
		super.dropCustomDeathLoot(level, source, recentlyHit);
		ItemStack chassis = new ItemStack(DroneFeature.DRONE_CHASSIS);
		chassis.setDamageValue(48);
		spawnAtLocation(level, chassis);

		for (ItemStack stored : getAttachedOrCreate(DroneAttachments.INVENTORY)) {
			if (!stored.isEmpty()) {
				spawnAtLocation(level, stored.copy());
			}
		}
	}

	// ------------------------------------------------------------- power

	private void recharge(ServerLevel level, ServerPlayer owner) {
		DroneState current = state();

		if (current.battery() >= DroneState.MAX_BATTERY) {
			return;
		}

		boolean nearStation = BlockPos.betweenClosedStream(
						blockPosition().offset(-3, -3, -3),
						blockPosition().offset(3, 3, 3))
				.anyMatch(pos -> level.getBlockState(pos)
						.is(dev.kodin.one.gallery.chromegristle.implant.ImplantFeature.SURGERY_STATION));

		if (nearStation) {
			setState(DronePower.rechargeAtStationTick(current));
			return;
		}

		if (tickCount % 20 == 0 && distanceToSqr(owner) <= 64.0) {
			var implants = dev.kodin.one.gallery.chromegristle.implant.ImplantStateAttachments.get(owner);

			if (implants.has(dev.kodin.one.gallery.chromegristle.implant.domain.ImplantType.SPINAL_BATTERY)
					&& implants.energy() > 0) {
				setState(DronePower.trickleCharge(current));
				dev.kodin.one.gallery.chromegristle.implant.ImplantStateAttachments.set(
						owner,
						implants.consumeEnergy(1)
				);
			}
		}
	}

	// -------------------------------------------------------- interaction

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (level().isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		DroneState current = state();
		UUID playerId = player.getUUID();

		if (current.owner().isEmpty()) {
			setState(current.withOwner(playerId));
			player.sendOverlayMessage(Component.translatable("message.one.drone.bound"));
			return InteractionResult.SUCCESS;
		}

		if (!current.isOwnedBy(playerId)) {
			return InteractionResult.FAIL;
		}

		if (player.isShiftKeyDown()) {
			dumpBuffer(player);

			if (player.getItemInHand(hand).is(DroneFeature.DRONE_CONTROLLER)) {
				player.getInventory().placeItemBackInInventory(new ItemStack(DroneFeature.DRONE_CHASSIS));
				discard();
				player.sendOverlayMessage(Component.translatable("message.one.drone.recalled"));
				return InteractionResult.SUCCESS;
			}

			player.sendOverlayMessage(Component.translatable("message.one.drone.inventory_transferred"));
			return InteractionResult.SUCCESS;
		}

		player.sendOverlayMessage(Component.translatable("message.one.drone.mode", cycleMode().serializedName()));
		return InteractionResult.SUCCESS;
	}

	public DroneState state() {
		return getAttachedOrCreate(DroneAttachments.STATE);
	}

	public void setState(DroneState state) {
		setAttached(DroneAttachments.STATE, state);
	}

	public boolean isOwnedBy(Player player) {
		return state().isOwnedBy(player.getUUID());
	}

	public DroneMode cycleMode() {
		DroneState current = state();
		// Cycling out of an active quarry cancels the job and lands on
		// FOLLOW; otherwise flip between FOLLOW and GUARD.
		DroneState updated = current.mode() == DroneMode.MINE
				? current.clearQuarry()
				: current.withMode(current.mode().next());
		setState(updated);
		return updated.mode();
	}

	public int batteryPercent() {
		return state().battery() * 100 / DroneState.MAX_BATTERY;
	}

	public int bufferedStacks() {
		int used = 0;
		for (ItemStack stored : getAttachedOrCreate(DroneAttachments.INVENTORY)) {
			if (!stored.isEmpty()) {
				used++;
			}
		}
		return used;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>("movement", 4, animationState ->
				animationState.setAndContinue(animationState.isMoving() ? MOVE : HOVER)));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}
}
