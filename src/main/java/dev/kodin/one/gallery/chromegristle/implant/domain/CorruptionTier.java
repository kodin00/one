package dev.kodin.one.gallery.chromegristle.implant.domain;

public enum CorruptionTier {
    STABLE(0),
    GLITCHING(25),
    SICKENED(50),
    BREAKING(75),
    MUTATED(90);

    private final int minimum;

    CorruptionTier(int minimum) {
        this.minimum = minimum;
    }

    public int minimum() {
        return minimum;
    }

    public static CorruptionTier forLevel(int level) {
        CorruptionTier result = STABLE;
        for (CorruptionTier tier : values()) {
            if (level >= tier.minimum) {
                result = tier;
            }
        }
        return result;
    }
}
