package dev.kodin.one.gallery.chromegristle.biomass.entity;

import dev.kodin.one.gallery.chromegristle.biomass.world.BiomassWorldgen;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;

public final class BiomassEntities {
    public static final EntityType<ParasiteCrawlerEntity> PARASITE_CRAWLER = register(
            "parasite_crawler",
            EntityType.Builder.of(ParasiteCrawlerEntity::new, MobCategory.MONSTER)
                    .sized(0.55F, 0.35F)
                    .clientTrackingRange(8)
    );
    public static final EntityType<BloatedCarrierEntity> BLOATED_CARRIER = register(
            "bloated_carrier",
            EntityType.Builder.of(BloatedCarrierEntity::new, MobCategory.MONSTER)
                    .sized(1.1F, 1.9F)
                    .clientTrackingRange(10)
    );
    public static final EntityType<FleshWardenEntity> FLESH_WARDEN = register(
            "flesh_warden",
            EntityType.Builder.of(FleshWardenEntity::new, MobCategory.MONSTER)
                    .sized(1.25F, 2.7F)
                    .clientTrackingRange(12)
    );
    public static final EntityType<FleshHuskEntity> FLESH_HUSK = register(
            "flesh_husk",
            EntityType.Builder.of(FleshHuskEntity::new, MobCategory.MONSTER)
                    .sized(0.75F, 1.8F)
                    .clientTrackingRange(10)
    );

    private BiomassEntities() {
    }

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(
                PARASITE_CRAWLER,
                Monster.createMonsterAttributes()
                        .add(Attributes.MAX_HEALTH, 12.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.38D)
                        .add(Attributes.ATTACK_DAMAGE, 3.0D)
                        .add(Attributes.FOLLOW_RANGE, 24.0D)
        );
        FabricDefaultAttributeRegistry.register(
                BLOATED_CARRIER,
                Monster.createMonsterAttributes()
                        .add(Attributes.MAX_HEALTH, 48.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.17D)
                        .add(Attributes.ATTACK_DAMAGE, 7.0D)
                        .add(Attributes.ARMOR, 6.0D)
                        .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
        );
        FabricDefaultAttributeRegistry.register(
                FLESH_WARDEN,
                Monster.createMonsterAttributes()
                        .add(Attributes.MAX_HEALTH, 160.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.24D)
                        .add(Attributes.ATTACK_DAMAGE, 14.0D)
                        .add(Attributes.ARMOR, 10.0D)
                        .add(Attributes.FOLLOW_RANGE, 40.0D)
                        .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
        );

        FabricDefaultAttributeRegistry.register(
                FLESH_HUSK,
                Monster.createMonsterAttributes()
                        .add(Attributes.MAX_HEALTH, 20.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.23D)
                        .add(Attributes.ATTACK_DAMAGE, 3.0D)
                        .add(Attributes.FOLLOW_RANGE, 32.0D)
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomassWorldgen.BIOMASS),
                MobCategory.MONSTER,
                PARASITE_CRAWLER,
                70,
                2,
                5
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomassWorldgen.BIOMASS),
                MobCategory.MONSTER,
                FLESH_HUSK,
                30,
                1,
                3
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomassWorldgen.BIOMASS),
                MobCategory.MONSTER,
                BLOATED_CARRIER,
                18,
                1,
                2
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomassWorldgen.BIOMASS),
                MobCategory.MONSTER,
                FLESH_WARDEN,
                2,
                1,
                1
        );
    }

    private static <T extends Entity> EntityType<T> register(String path, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id(path));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/" + path);
    }
}
