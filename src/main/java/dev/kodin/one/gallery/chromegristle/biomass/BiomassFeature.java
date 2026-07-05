package dev.kodin.one.gallery.chromegristle.biomass;

import dev.kodin.one.gallery.chromegristle.biomass.content.BiomassBlocks;
import dev.kodin.one.gallery.chromegristle.biomass.content.BiomassItems;
import dev.kodin.one.gallery.chromegristle.biomass.entity.BiomassEntities;
import dev.kodin.one.gallery.chromegristle.biomass.infection.BiomassInfection;
import dev.kodin.one.gallery.chromegristle.biomass.world.BiomassWorldgen;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * Common bootstrap for the Biomass slice of Chrome & Gristle.
 *
 * <p>The gallery's composition root only needs to call {@link #initialize()} and
 * add {@link #creativeEntries()} to its creative tab. TerraBlender has a separate
 * lifecycle and is deliberately isolated in {@code BiomassTerraBlender}.</p>
 */
public final class BiomassFeature {
    private static boolean initialized;

    private BiomassFeature() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        initialized = true;
        BiomassBlocks.initialize();
        BiomassItems.initialize();
        BiomassEntities.initialize();
        BiomassInfection.initialize();
        BiomassWorldgen.initialize();
    }

    public static List<Item> creativeEntries() {
        return List.of(
                BiomassItems.MUSCLE_BLOCK,
                BiomassItems.VEIN_BLOCK,
                BiomassItems.BONE_SPIRE_BLOCK,
                BiomassItems.PULSE_SAC_BLOCK,
                BiomassItems.FLESH_TENDRIL,
                BiomassItems.RAW_BIOMASS,
                BiomassItems.WARDEN_CORE,
                BiomassItems.PARASITE_CRAWLER_SPAWN_EGG,
                BiomassItems.BLOATED_CARRIER_SPAWN_EGG,
                BiomassItems.FLESH_WARDEN_SPAWN_EGG,
                BiomassItems.FLESH_HUSK_SPAWN_EGG
        );
    }
}
