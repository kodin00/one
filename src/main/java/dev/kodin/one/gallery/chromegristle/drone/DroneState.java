package dev.kodin.one.gallery.chromegristle.drone;

import java.util.Optional;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Persistent drone brain state.
 *
 * <p>{@code markA} is the first quarry corner while the owner is mid-marking;
 * {@code quarryMin}/{@code quarryMax} bound the active dig region (inclusive,
 * normalized); {@code storage} is the container the drone empties its cargo
 * into during a quarry job.</p>
 */
public record DroneState(
		Optional<UUID> owner,
		DroneMode mode,
		int battery,
		Optional<BlockPos> markA,
		Optional<BlockPos> quarryMin,
		Optional<BlockPos> quarryMax,
		Optional<BlockPos> storage
) {
	public static final int MAX_BATTERY = 1_000;

	private static final Codec<UUID> UUID_CODEC = Codec.STRING.xmap(UUID::fromString, UUID::toString);
	private static final Codec<DroneMode> MODE_CODEC = Codec.STRING.xmap(DroneMode::fromSerializedName, DroneMode::serializedName);

	public static final Codec<DroneState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			UUID_CODEC.optionalFieldOf("owner").forGetter(DroneState::owner),
			MODE_CODEC.optionalFieldOf("mode", DroneMode.FOLLOW).forGetter(DroneState::mode),
			Codec.intRange(0, MAX_BATTERY).optionalFieldOf("battery", MAX_BATTERY).forGetter(DroneState::battery),
			BlockPos.CODEC.optionalFieldOf("mark_a").forGetter(DroneState::markA),
			BlockPos.CODEC.optionalFieldOf("quarry_min").forGetter(DroneState::quarryMin),
			BlockPos.CODEC.optionalFieldOf("quarry_max").forGetter(DroneState::quarryMax),
			BlockPos.CODEC.optionalFieldOf("storage").forGetter(DroneState::storage)
	).apply(instance, DroneState::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, DroneState> STREAM_CODEC = StreamCodec.ofMember(
			DroneState::write,
			DroneState::read
	);

	public static DroneState unowned() {
		return new DroneState(
				Optional.empty(),
				DroneMode.FOLLOW,
				MAX_BATTERY,
				Optional.empty(),
				Optional.empty(),
				Optional.empty(),
				Optional.empty()
		);
	}

	public DroneState withOwner(UUID ownerId) {
		return new DroneState(Optional.of(ownerId), mode, battery, markA, quarryMin, quarryMax, storage);
	}

	public DroneState withMode(DroneMode newMode) {
		return new DroneState(owner, newMode, battery, markA, quarryMin, quarryMax, storage);
	}

	public DroneState withBattery(int newBattery) {
		return new DroneState(owner, mode, Math.clamp(newBattery, 0, MAX_BATTERY), markA, quarryMin, quarryMax, storage);
	}

	public DroneState withMarkA(BlockPos mark) {
		return new DroneState(owner, mode, battery, Optional.of(mark), quarryMin, quarryMax, storage);
	}

	/** Completes marking: normalizes both corners and enters MINE mode. */
	public DroneState withQuarry(BlockPos cornerA, BlockPos cornerB) {
		BlockPos min = new BlockPos(
				Math.min(cornerA.getX(), cornerB.getX()),
				Math.min(cornerA.getY(), cornerB.getY()),
				Math.min(cornerA.getZ(), cornerB.getZ())
		);
		BlockPos max = new BlockPos(
				Math.max(cornerA.getX(), cornerB.getX()),
				Math.max(cornerA.getY(), cornerB.getY()),
				Math.max(cornerA.getZ(), cornerB.getZ())
		);
		return new DroneState(
				owner,
				DroneMode.MINE,
				battery,
				Optional.empty(),
				Optional.of(min),
				Optional.of(max),
				storage
		);
	}

	public DroneState clearQuarry() {
		return new DroneState(
				owner,
				mode == DroneMode.MINE ? DroneMode.FOLLOW : mode,
				battery,
				Optional.empty(),
				Optional.empty(),
				Optional.empty(),
				storage
		);
	}

	public DroneState withStorage(BlockPos storagePos) {
		return new DroneState(owner, mode, battery, markA, quarryMin, quarryMax, Optional.of(storagePos));
	}

	public boolean hasQuarry() {
		return quarryMin.isPresent() && quarryMax.isPresent();
	}

	public boolean isOwnedBy(UUID playerId) {
		return owner.filter(playerId::equals).isPresent();
	}

	private void write(RegistryFriendlyByteBuf buffer) {
		writeOptionalUuid(buffer, owner);
		buffer.writeVarInt(mode.ordinal());
		buffer.writeVarInt(battery);
		writeOptionalPos(buffer, markA);
		writeOptionalPos(buffer, quarryMin);
		writeOptionalPos(buffer, quarryMax);
		writeOptionalPos(buffer, storage);
	}

	private static DroneState read(RegistryFriendlyByteBuf buffer) {
		Optional<UUID> owner = buffer.readBoolean() ? Optional.of(buffer.readUUID()) : Optional.empty();
		int ordinal = buffer.readVarInt();
		DroneMode[] values = DroneMode.values();
		DroneMode mode = ordinal >= 0 && ordinal < values.length ? values[ordinal] : DroneMode.FOLLOW;
		int battery = Math.clamp(buffer.readVarInt(), 0, MAX_BATTERY);
		Optional<BlockPos> markA = readOptionalPos(buffer);
		Optional<BlockPos> quarryMin = readOptionalPos(buffer);
		Optional<BlockPos> quarryMax = readOptionalPos(buffer);
		Optional<BlockPos> storage = readOptionalPos(buffer);
		return new DroneState(owner, mode, battery, markA, quarryMin, quarryMax, storage);
	}

	private static void writeOptionalUuid(RegistryFriendlyByteBuf buffer, Optional<UUID> value) {
		buffer.writeBoolean(value.isPresent());
		value.ifPresent(buffer::writeUUID);
	}

	private static void writeOptionalPos(RegistryFriendlyByteBuf buffer, Optional<BlockPos> value) {
		buffer.writeBoolean(value.isPresent());
		value.ifPresent(buffer::writeBlockPos);
	}

	private static Optional<BlockPos> readOptionalPos(RegistryFriendlyByteBuf buffer) {
		return buffer.readBoolean() ? Optional.of(buffer.readBlockPos()) : Optional.empty();
	}
}
