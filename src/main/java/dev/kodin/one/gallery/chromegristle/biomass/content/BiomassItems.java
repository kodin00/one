package dev.kodin.one.gallery.chromegristle.biomass.content;

import dev.kodin.one.gallery.chromegristle.biomass.entity.BiomassEntities;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;

import java.util.function.Function;

public final class BiomassItems {
    public static final Item MUSCLE_BLOCK = registerBlock("muscle_block", BiomassBlocks.MUSCLE);
    public static final Item VEIN_BLOCK = registerBlock("vein_block", BiomassBlocks.VEIN);
    public static final Item BONE_SPIRE_BLOCK = registerBlock("bone_spire_block", BiomassBlocks.BONE_SPIRE);
    public static final Item PULSE_SAC_BLOCK = registerBlock("pulse_sac_block", BiomassBlocks.PULSE_SAC);
    public static final Item FLESH_TENDRIL = registerBlock("flesh_tendril", BiomassBlocks.FLESH_TENDRIL);

    public static final Item RAW_BIOMASS = register("raw_biomass", Item::new, new Item.Properties());
    public static final Item WARDEN_CORE = register(
            "warden_core",
            Item::new,
            new Item.Properties().stacksTo(16).fireResistant()
    );

    public static final Item PARASITE_CRAWLER_SPAWN_EGG = register(
            "parasite_crawler_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(BiomassEntities.PARASITE_CRAWLER)),
            new Item.Properties()
    );
    public static final Item BLOATED_CARRIER_SPAWN_EGG = register(
            "bloated_carrier_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(BiomassEntities.BLOATED_CARRIER)),
            new Item.Properties()
    );
    public static final Item FLESH_WARDEN_SPAWN_EGG = register(
            "flesh_warden_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(BiomassEntities.FLESH_WARDEN)),
            new Item.Properties()
    );
    public static final Item FLESH_HUSK_SPAWN_EGG = register(
            "flesh_husk_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(BiomassEntities.FLESH_HUSK)),
            new Item.Properties()
    );

    private BiomassItems() {
    }

    public static void initialize() {
        // Class loading performs registration.
    }

    private static Item registerBlock(String path, Block block) {
        return register(
                path,
                properties -> new BlockItem(block, properties.useBlockDescriptionPrefix()),
                new Item.Properties()
        );
    }

    private static Item register(
            String path,
            Function<Item.Properties, Item> factory,
            Item.Properties properties
    ) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(path));
        Item item = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/" + path);
    }
}
