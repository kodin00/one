package dev.kodin.one.gallery.chromegristle.implant;

import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantType;
import dev.kodin.one.gallery.chromegristle.implant.domain.PlayerImplantState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Server-authoritative application service. Called once per player tick.
 *
 * <p>Corruption is a fixed value derived from installed implants (see
 * {@link PlayerImplantState#totalCorruption()}); this service only applies
 * its side effects. It never increments anything over time.</p>
 */
public final class CorruptionService {
    private static final Identifier ARM_DAMAGE_ID =
            Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/arm_piston_damage");
    private static final Identifier PLATING_ARMOR_ID =
            Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/subdermal_armor");
    private static final Identifier PLATING_TOUGHNESS_ID =
            Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/subdermal_toughness");

    private CorruptionService() {
    }

    public static void tick(ServerPlayer player) {
        PlayerImplantState state = ImplantStateAttachments.get(player);

        if (player.tickCount % 20 == 0) {
            state = tickPoweredImplants(player, state);
            applyCorruptionEffects(player, state);
        }

        applyAttributes(player, state);
        ImplantStateAttachments.set(player, state);
    }

    private static PlayerImplantState tickPoweredImplants(ServerPlayer player, PlayerImplantState state) {
        if (!state.opticEnabled()) {
            return state;
        }
        if (!state.has(ImplantType.OPTIC_LENS) || state.energy() < 1) {
            return state.withOpticEnabled(false);
        }
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false, false));
        return state.consumeEnergy(1);
    }

    /**
     * Fixed corruption trades power for chronic side effects — deliberately
     * uncomfortable, never lethal on its own:
     * <ul>
     *   <li>SICKENED (50+): the body resents the chrome — brief hunger pangs.</li>
     *   <li>BREAKING (75+): periodic weakness pulses.</li>
     *   <li>MUTATED (90+): flesh visibly mutates; short glitch-nausea episodes.</li>
     * </ul>
     */
    private static void applyCorruptionEffects(ServerPlayer player, PlayerImplantState state) {
        int corruption = state.totalCorruption();
        if (corruption >= 50 && player.tickCount % 600 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0, true, false));
        }
        if (corruption >= 75 && player.tickCount % 600 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0, true, false));
        }
        if (corruption >= 90 && player.tickCount % 900 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0, true, false));
        }
    }

    private static void applyAttributes(ServerPlayer player, PlayerImplantState state) {
        int pistonCount = 0;
        for (ImplantType type : state.installed().values()) {
            if (type == ImplantType.ARM_PISTON) {
                pistonCount++;
            }
        }
        setModifier(player.getAttribute(Attributes.ATTACK_DAMAGE), ARM_DAMAGE_ID, pistonCount * 2.0);
        boolean plating = state.has(ImplantType.SUBDERMAL_PLATING);
        setModifier(player.getAttribute(Attributes.ARMOR), PLATING_ARMOR_ID, plating ? 4.0 : 0.0);
        setModifier(player.getAttribute(Attributes.ARMOR_TOUGHNESS), PLATING_TOUGHNESS_ID, plating ? 1.0 : 0.0);
    }

    private static void setModifier(AttributeInstance attribute, Identifier id, double value) {
        if (attribute == null) {
            return;
        }
        attribute.removeModifier(id);
        if (value != 0.0) {
            attribute.addTransientModifier(new AttributeModifier(id, value, AttributeModifier.Operation.ADD_VALUE));
        }
    }
}
