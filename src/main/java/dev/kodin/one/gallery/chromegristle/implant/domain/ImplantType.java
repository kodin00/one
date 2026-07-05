package dev.kodin.one.gallery.chromegristle.implant.domain;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

/**
 * The gameplay definition of an implant. Keeping these values out of the item
 * class makes rules and persistence testable without a running game.
 */
public enum ImplantType {
    // Corruption costs are FIXED: they are paid while the implant is
    // installed and vanish when it is removed. A fully-chromed body
    // (all five slots) totals exactly 100 and hits the MUTATED tier.
    OPTIC_LENS("optic_lens", 15, 1, EnumSet.of(ImplantSlot.EYES)),
    ARM_PISTON("arm_piston", 20, 0, EnumSet.of(ImplantSlot.ARM_LEFT, ImplantSlot.ARM_RIGHT)),
    SPINAL_BATTERY("spinal_battery", 20, 0, EnumSet.of(ImplantSlot.SPINE)),
    SUBDERMAL_PLATING("subdermal_plating", 25, 0, EnumSet.of(ImplantSlot.TORSO));

    private final String id;
    private final int corruption;
    private final int activeEnergyPerSecond;
    private final Set<ImplantSlot> supportedSlots;

    ImplantType(String id, int corruption, int activeEnergyPerSecond, Set<ImplantSlot> supportedSlots) {
        this.id = id;
        this.corruption = corruption;
        this.activeEnergyPerSecond = activeEnergyPerSecond;
        this.supportedSlots = Set.copyOf(supportedSlots);
    }

    public String id() {
        return id;
    }

    public int corruption() {
        return corruption;
    }

    public int activeEnergyPerSecond() {
        return activeEnergyPerSecond;
    }

    public Set<ImplantSlot> supportedSlots() {
        return supportedSlots;
    }

    public boolean supports(ImplantSlot slot) {
        return supportedSlots.contains(slot);
    }

    public static Optional<ImplantType> byId(String id) {
        for (ImplantType value : values()) {
            if (value.id.equals(id)) {
                return Optional.of(value);
            }
        }
        return Optional.empty();
    }
}
