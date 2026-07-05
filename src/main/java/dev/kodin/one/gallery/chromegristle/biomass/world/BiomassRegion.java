package dev.kodin.one.gallery.chromegristle.biomass.world;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.ParameterUtils.Continentalness;
import terrablender.api.ParameterUtils.Depth;
import terrablender.api.ParameterUtils.Erosion;
import terrablender.api.ParameterUtils.Humidity;
import terrablender.api.ParameterUtils.ParameterPointListBuilder;
import terrablender.api.ParameterUtils.Temperature;
import terrablender.api.ParameterUtils.Weirdness;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

public final class BiomassRegion extends Region {
    public BiomassRegion(Identifier name, int weight) {
        super(name, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(
            Registry<Biome> registry,
            Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper
    ) {
        new ParameterPointListBuilder()
                .temperature(Temperature.NEUTRAL, Temperature.WARM)
                .humidity(Humidity.HUMID, Humidity.WET)
                .continentalness(Continentalness.INLAND, Continentalness.MID_INLAND)
                .erosion(Erosion.EROSION_2, Erosion.EROSION_3)
                .depth(Depth.SURFACE)
                // VALLEY weirdness maps onto river channels, which put the
                // biome (and its bone structures) on open water — keep the
                // biome on dry slices only.
                .weirdness(Weirdness.LOW_SLICE_NORMAL_DESCENDING, Weirdness.MID_SLICE_NORMAL_ASCENDING)
                .build()
                .forEach(point -> addBiome(mapper, point, BiomassWorldgen.BIOMASS));
    }
}
