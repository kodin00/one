package dev.kodin.one.gallery.chromegristle.drone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.JsonOps;

import java.util.Optional;
import java.util.UUID;

import net.minecraft.core.BlockPos;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class DronePowerTest {
	@Test
	void persistentCodecRoundTripsOwnerModeBatteryAndQuarry() {
		DroneState expected = DroneState.unowned()
				.withOwner(UUID.fromString("7f91eb9f-ec4a-45c1-a4fd-8d7fe94981f2"))
				.withBattery(413)
				.withStorage(new BlockPos(3, 70, 3))
				.withQuarry(new BlockPos(12, 64, -9), new BlockPos(4, 70, 2));

		var json = DroneState.CODEC.encodeStart(JsonOps.INSTANCE, expected).getOrThrow();
		DroneState decoded = DroneState.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
		assertEquals(expected, decoded);
	}

	@Test
	void markingAQuarryNormalizesCornersAndEntersMineMode() {
		DroneState state = DroneState.unowned()
				.withQuarry(new BlockPos(12, 64, -9), new BlockPos(4, 70, 2));

		assertEquals(DroneMode.MINE, state.mode());
		assertTrue(state.hasQuarry());
		assertEquals(new BlockPos(4, 64, -9), state.quarryMin().orElseThrow());
		assertEquals(new BlockPos(12, 70, 2), state.quarryMax().orElseThrow());
		assertEquals(Optional.empty(), state.markA());
	}

	@Test
	void clearingTheQuarryLeavesMineModeAndKeepsStorage() {
		BlockPos storage = new BlockPos(3, 70, 3);
		DroneState state = DroneState.unowned()
				.withStorage(storage)
				.withQuarry(new BlockPos(0, 60, 0), new BlockPos(5, 64, 5))
				.clearQuarry();

		assertEquals(DroneMode.FOLLOW, state.mode());
		assertFalse(state.hasQuarry());
		assertEquals(Optional.of(storage), state.storage());
	}

	@ParameterizedTest
	@EnumSource(DroneMode.class)
	void drainsExactlyTheConfiguredAmount(DroneMode mode) {
		DroneState before = DroneState.unowned().withMode(mode);
		DroneState after = DronePower.tickSecond(before);

		assertEquals(before.battery() - DronePower.drainPerSecond(mode), after.battery());
	}

	@ParameterizedTest
	@EnumSource(DroneMode.class)
	void batteryNeverDropsBelowZero(DroneMode mode) {
		DroneState empty = DroneState.unowned().withMode(mode).withBattery(0);
		assertEquals(0, DronePower.tickSecond(empty).battery());
	}
}
