package dev.kodin.one.gallery.chromegristle.implant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.JsonOps;
import dev.kodin.one.gallery.chromegristle.implant.domain.CorruptionTier;
import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantSlot;
import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantType;
import dev.kodin.one.gallery.chromegristle.implant.domain.PlayerImplantState;

import org.junit.jupiter.api.Test;

class PlayerImplantStateTest {
	@Test
	void persistentCodecRoundTripsInstalledSlotsAndMutableMeters() {
		PlayerImplantState expected = PlayerImplantState.EMPTY
				.install(ImplantSlot.EYES, ImplantType.OPTIC_LENS)
				.install(ImplantSlot.SPINE, ImplantType.SPINAL_BATTERY)
				.withEnergy(640)
				.withOpticEnabled(true);

		var json = PlayerImplantState.CODEC.encodeStart(JsonOps.INSTANCE, expected).getOrThrow();
		PlayerImplantState decoded = PlayerImplantState.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
		assertEquals(expected, decoded);
	}

	@Test
	void rejectsAnImplantInAnUnsupportedSlot() {
		PlayerImplantState state = PlayerImplantState.EMPTY;
		assertSame(state, state.install(ImplantSlot.TORSO, ImplantType.OPTIC_LENS));
	}

	@Test
	void allowsIndependentLeftAndRightArmPistons() {
		PlayerImplantState state = PlayerImplantState.EMPTY
				.install(ImplantSlot.ARM_LEFT, ImplantType.ARM_PISTON)
				.install(ImplantSlot.ARM_RIGHT, ImplantType.ARM_PISTON);

		assertEquals(2, state.installed().size());
		assertEquals(40, state.totalCorruption());
	}

	@Test
	void opticCannotRemainEnabledAfterRemoval() {
		PlayerImplantState state = PlayerImplantState.EMPTY
				.install(ImplantSlot.EYES, ImplantType.OPTIC_LENS)
				.withOpticEnabled(true)
				.remove(ImplantSlot.EYES);

		assertFalse(state.opticEnabled());
	}

	@Test
	void corruptionIsFixedPerImplantAndRevertsOnRemoval() {
		PlayerImplantState state = PlayerImplantState.EMPTY
				.install(ImplantSlot.EYES, ImplantType.OPTIC_LENS);

		assertEquals(15, state.totalCorruption());
		assertEquals(CorruptionTier.STABLE, state.tier());

		state = state.install(ImplantSlot.TORSO, ImplantType.SUBDERMAL_PLATING);
		assertEquals(40, state.totalCorruption());
		assertEquals(CorruptionTier.GLITCHING, state.tier());

		state = state.remove(ImplantSlot.TORSO);
		assertEquals(15, state.totalCorruption());
	}

	@Test
	void fullyChromedBodyMutatesAndRecoversWhenStripped() {
		PlayerImplantState state = PlayerImplantState.EMPTY
				.install(ImplantSlot.EYES, ImplantType.OPTIC_LENS)
				.install(ImplantSlot.ARM_LEFT, ImplantType.ARM_PISTON)
				.install(ImplantSlot.ARM_RIGHT, ImplantType.ARM_PISTON)
				.install(ImplantSlot.SPINE, ImplantType.SPINAL_BATTERY)
				.install(ImplantSlot.TORSO, ImplantType.SUBDERMAL_PLATING);

		assertEquals(100, state.totalCorruption());
		assertEquals(CorruptionTier.MUTATED, state.tier());
		assertTrue(state.mutated());

		state = state.remove(ImplantSlot.TORSO);
		assertFalse(state.mutated());
	}
}
