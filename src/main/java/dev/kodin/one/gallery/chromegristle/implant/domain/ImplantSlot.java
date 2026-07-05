package dev.kodin.one.gallery.chromegristle.implant.domain;

import com.mojang.serialization.Codec;
import java.util.Locale;

/**
 * A body location that can hold exactly one implant.
 */
public enum ImplantSlot {
    EYES,
    ARM_LEFT,
    ARM_RIGHT,
    SPINE,
    TORSO;

    public static final Codec<ImplantSlot> CODEC = Codec.STRING.xmap(
            value -> valueOf(value.toUpperCase(Locale.ROOT)),
            value -> value.name().toLowerCase(Locale.ROOT)
    );
}
