package dev.kodin.one.gallery.chromegristle.biomass.world;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class BiomassWorldgen {
    public static final ResourceKey<Biome> BIOMASS = ResourceKey.create(
            Registries.BIOME,
            Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/biomass")
    );
    public static final Feature<NoneFeatureConfiguration> RIBCAGE_FEATURE =
            new RibcageFeature(NoneFeatureConfiguration.CODEC);
    public static final Feature<NoneFeatureConfiguration> TENDRIL_PATCH_FEATURE =
            new TendrilPatchFeature(NoneFeatureConfiguration.CODEC);

    public static final ResourceKey<PlacedFeature> VEIN_PATCH = placed("biomass_vein_patch");
    public static final ResourceKey<PlacedFeature> BONE_SPIRE = placed("biomass_bone_spire");
    public static final ResourceKey<PlacedFeature> PULSE_SAC_PATCH = placed("biomass_pulse_sac_patch");
    public static final ResourceKey<PlacedFeature> TENDRIL_PATCH = placed("biomass_tendril_patch");
    public static final ResourceKey<PlacedFeature> RIBCAGE = placed("biomass_ribcage");

    private BiomassWorldgen() {
    }

    public static void initialize() {
        Registry.register(
                BuiltInRegistries.FEATURE,
                Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/ribcage"),
                RIBCAGE_FEATURE
        );
        Registry.register(
                BuiltInRegistries.FEATURE,
                Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/tendril_patch"),
                TENDRIL_PATCH_FEATURE
        );

        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(BIOMASS),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                VEIN_PATCH
        );
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(BIOMASS),
                GenerationStep.Decoration.SURFACE_STRUCTURES,
                BONE_SPIRE
        );
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(BIOMASS),
                GenerationStep.Decoration.SURFACE_STRUCTURES,
                RIBCAGE
        );
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(BIOMASS),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                PULSE_SAC_PATCH
        );
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(BIOMASS),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                TENDRIL_PATCH
        );
    }

    private static ResourceKey<PlacedFeature> placed(String path) {
        return ResourceKey.create(
                Registries.PLACED_FEATURE,
                Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/" + path)
        );
    }
}
