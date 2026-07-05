package dev.kodin.one.gallery.chromegristle.drone;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DroneModeTest {
	@Test
	void manualCycleOnlyFlipsBetweenFollowAndGuard() {
		assertEquals(DroneMode.GUARD, DroneMode.FOLLOW.next());
		assertEquals(DroneMode.FOLLOW, DroneMode.GUARD.next());
	}

	@Test
	void cyclingOutOfMineLandsOnFollow() {
		assertEquals(DroneMode.FOLLOW, DroneMode.MINE.next());
	}

	@Test
	void unknownSerializedModeFallsBackSafely() {
		assertEquals(DroneMode.FOLLOW, DroneMode.fromSerializedName("future_mode"));
	}
}
