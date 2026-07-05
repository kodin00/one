package dev.kodin.one.gallery.chromegristle.implant.domain;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Immutable, attachment-backed aggregate for every player implant decision.
 *
 * <p>Corruption is intentionally a <em>fixed</em> value: it is the sum of the
 * corruption costs of the implants currently installed. It never rises over
 * time and never has to be managed — removing an implant immediately lowers
 * it.</p>
 */
public record PlayerImplantState(
        Map<ImplantSlot, ImplantType> installed,
        int energy,
        boolean opticEnabled
) {
    public static final int MAX_ENERGY = 1_000;
    public static final int MAX_CORRUPTION = 100;
    public static final PlayerImplantState EMPTY =
            new PlayerImplantState(Map.of(), 0, false);

    private static final Codec<Map<ImplantSlot, ImplantType>> INSTALLED_CODEC =
            Codec.unboundedMap(ImplantSlot.CODEC, Codec.STRING.xmap(
                    id -> ImplantType.byId(id).orElseThrow(() -> new IllegalArgumentException("Unknown implant: " + id)),
                    ImplantType::id
            ));

    public static final Codec<PlayerImplantState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            INSTALLED_CODEC.optionalFieldOf("installed", Map.of()).forGetter(PlayerImplantState::installed),
            Codec.intRange(0, MAX_ENERGY).optionalFieldOf("energy", 0).forGetter(PlayerImplantState::energy),
            Codec.BOOL.optionalFieldOf("optic_enabled", false).forGetter(PlayerImplantState::opticEnabled)
    ).apply(instance, PlayerImplantState::new));

    public PlayerImplantState {
        EnumMap<ImplantSlot, ImplantType> copy = new EnumMap<>(ImplantSlot.class);
        copy.putAll(installed);
        for (Map.Entry<ImplantSlot, ImplantType> entry : copy.entrySet()) {
            if (!entry.getValue().supports(entry.getKey())) {
                throw new IllegalArgumentException(entry.getValue().id() + " cannot use " + entry.getKey());
            }
        }
        installed = Collections.unmodifiableMap(copy);
        energy = clamp(energy, 0, MAX_ENERGY);
        opticEnabled = opticEnabled && copy.get(ImplantSlot.EYES) == ImplantType.OPTIC_LENS;
    }

    public Optional<ImplantType> in(ImplantSlot slot) {
        return Optional.ofNullable(installed.get(slot));
    }

    public boolean has(ImplantType type) {
        return installed.containsValue(type);
    }

    public PlayerImplantState install(ImplantSlot slot, ImplantType type) {
        if (installed.containsKey(slot) || !type.supports(slot)) {
            return this;
        }
        EnumMap<ImplantSlot, ImplantType> next = new EnumMap<>(ImplantSlot.class);
        next.putAll(installed);
        next.put(slot, type);
        return new PlayerImplantState(next, energy, opticEnabled);
    }

    public PlayerImplantState remove(ImplantSlot slot) {
        if (!installed.containsKey(slot)) {
            return this;
        }
        EnumMap<ImplantSlot, ImplantType> next = new EnumMap<>(ImplantSlot.class);
        next.putAll(installed);
        next.remove(slot);
        return new PlayerImplantState(next, energy, opticEnabled);
    }

    public PlayerImplantState withEnergy(int value) {
        return new PlayerImplantState(installed, value, opticEnabled);
    }

    public PlayerImplantState addEnergy(int amount) {
        return withEnergy(energy + amount);
    }

    public PlayerImplantState consumeEnergy(int amount) {
        if (amount < 0 || energy < amount) {
            return this;
        }
        return withEnergy(energy - amount);
    }

    public PlayerImplantState withOpticEnabled(boolean enabled) {
        return new PlayerImplantState(installed, energy, enabled);
    }

    /**
     * The fixed corruption load: the sum of every installed implant's
     * corruption cost. This is the only source of corruption.
     */
    public int totalCorruption() {
        int sum = 0;
        for (ImplantType type : installed.values()) {
            sum += type.corruption();
        }
        return clamp(sum, 0, MAX_CORRUPTION);
    }

    public CorruptionTier tier() {
        return CorruptionTier.forLevel(totalCorruption());
    }

    /**
     * A fully-chromed body visibly mutates. Purely derived from the fixed
     * corruption value — uninstalling implants reverts it.
     */
    public boolean mutated() {
        return tier() == CorruptionTier.MUTATED;
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
