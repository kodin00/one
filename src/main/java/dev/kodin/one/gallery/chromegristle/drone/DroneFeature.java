package dev.kodin.one.gallery.chromegristle.drone;

import java.util.List;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.ItemLike;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public final class DroneFeature {
	private static final Identifier DRONE_ID = id("drone");
	private static final ResourceKey<EntityType<?>> DRONE_KEY = ResourceKey.create(Registries.ENTITY_TYPE, DRONE_ID);
	private static final ResourceKey<Item> CHASSIS_KEY = ResourceKey.create(Registries.ITEM, id("drone_chassis"));
	private static final ResourceKey<Item> CONTROLLER_KEY = ResourceKey.create(Registries.ITEM, id("drone_controller"));
	private static final ResourceKey<Item> BLUEPRINT_KEY = ResourceKey.create(Registries.ITEM, id("drone_blueprint"));

	public static final EntityType<DroneEntity> DRONE = EntityType.Builder.of(DroneEntity::new, MobCategory.CREATURE)
			.sized(0.8F, 0.45F)
			.eyeHeight(0.25F)
			.clientTrackingRange(10)
			.build(DRONE_KEY);

	public static final Item DRONE_CHASSIS = new DroneChassisItem(new Item.Properties()
			.durability(64)
			.setId(CHASSIS_KEY));
	public static final Item DRONE_CONTROLLER = new DroneControllerItem(new Item.Properties()
			.stacksTo(1)
			.setId(CONTROLLER_KEY));
	public static final Item DRONE_BLUEPRINT = new Item(new Item.Properties()
			.stacksTo(1)
			.rarity(Rarity.RARE)
			.setId(BLUEPRINT_KEY));

	private DroneFeature() {
	}

	public static void initialize() {
		DroneAttachments.initialize();
		Registry.register(BuiltInRegistries.ENTITY_TYPE, DRONE_KEY, DRONE);
		FabricDefaultAttributeRegistry.register(DRONE, DroneEntity.createAttributes());
		Registry.register(BuiltInRegistries.ITEM, CHASSIS_KEY, DRONE_CHASSIS);
		Registry.register(BuiltInRegistries.ITEM, CONTROLLER_KEY, DRONE_CONTROLLER);
		Registry.register(BuiltInRegistries.ITEM, BLUEPRINT_KEY, DRONE_BLUEPRINT);
	}

	public static List<ItemLike> creativeEntries() {
		return List.of(DRONE_BLUEPRINT, DRONE_CHASSIS, DRONE_CONTROLLER);
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/" + path);
	}
}
