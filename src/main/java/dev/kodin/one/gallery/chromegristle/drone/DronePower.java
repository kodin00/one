package dev.kodin.one.gallery.chromegristle.drone;

public final class DronePower {
	private DronePower() {
	}

	public static int drainPerSecond(DroneMode mode) {
		return switch (mode) {
			case FOLLOW -> 1;
			case GUARD -> 2;
			case MINE -> 5;
		};
	}

	public static DroneState tickSecond(DroneState state) {
		return state.withBattery(state.battery() - drainPerSecond(state.mode()));
	}

	public static DroneState rechargeAtStationTick(DroneState state) {
		return state.withBattery(state.battery() + 5);
	}

	public static DroneState trickleCharge(DroneState state) {
		return state.withBattery(state.battery() + 1);
	}
}
