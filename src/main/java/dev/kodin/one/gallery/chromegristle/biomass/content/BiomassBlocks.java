package dev.kodin.one.gallery.chromegristle.biomass.content;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public final class BiomassBlocks {
    public static final Block MUSCLE = register(
            "muscle_block",
            MuscleBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(0.8F)
                    .sound(SoundType.SLIME_BLOCK)
    );
    public static final Block VEIN = register(
            "vein_block",
            Block::new,
            BlockBehaviour.Properties.of()
                    .strength(2.2F, 4.0F)
                    .sound(SoundType.NETHER_ORE)
                    .requiresCorrectToolForDrops()
    );
    public static final Block BONE_SPIRE = register(
            "bone_spire_block",
            Block::new,
            BlockBehaviour.Properties.of()
                    .strength(1.8F, 5.0F)
                    .sound(SoundType.BONE_BLOCK)
                    .requiresCorrectToolForDrops()
    );
    public static final Block PULSE_SAC = register(
            "pulse_sac_block",
            PulseSacBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(0.4F)
                    .sound(SoundType.HONEY_BLOCK)
                    .lightLevel(state -> 5)
    );
    public static final Block FLESH_TENDRIL = register(
            "flesh_tendril",
            FleshTendrilBlock::new,
            BlockBehaviour.Properties.of()
                    .instabreak()
                    .noCollision()
                    .noOcclusion()
                    .sound(SoundType.WET_GRASS)
                    .lightLevel(state -> 3)
    );

    private BiomassBlocks() {
    }

    public static void initialize() {
        // Class loading performs registration.
    }

    private static Block register(
            String path,
            Function<BlockBehaviour.Properties, Block> factory,
            BlockBehaviour.Properties properties
    ) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id(path));
        Block block = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/" + path);
    }
}
