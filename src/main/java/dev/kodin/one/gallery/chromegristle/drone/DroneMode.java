package dev.kodin.one.gallery.chromegristle.drone;

import java.util.Locale;

/**
 * FOLLOW and GUARD are the two manual modes the owner cycles between.
 * MINE is entered automatically when a quarry is marked with the Drone
 * Controller and exits back to FOLLOW when the quarry is finished or
 * cleared — it is never part of the manual cycle.
 */
public enum DroneMode {
	FOLLOW,
	GUARD,
	MINE;

	public DroneMode next() {
		return this == FOLLOW ? GUARD : FOLLOW;
	}

	public String serializedName() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static DroneMode fromSerializedName(String name) {
		for (DroneMode mode : values()) {
			if (mode.serializedName().equals(name)) {
				return mode;
			}
		}

		return FOLLOW;
	}
}
