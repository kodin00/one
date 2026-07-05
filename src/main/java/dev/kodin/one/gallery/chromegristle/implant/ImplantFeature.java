package dev.kodin.one.gallery.chromegristle.implant;

import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantType;
import dev.kodin.one.gallery.chromegristle.implant.item.ImplantItem;
import dev.kodin.one.gallery.chromegristle.implant.network.ToggleOpticPayload;
import dev.kodin.one.gallery.chromegristle.implant.station.SurgeryStationBlock;
import dev.kodin.one.gallery.chromegristle.implant.station.SurgeryStationBlockEntity;
import dev.kodin.one.gallery.chromegristle.implant.station.SurgeryStationMenu;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ImplantFeature {
    private static final String PREFIX = "chrome_and_gristle/";

    private static final ResourceKey<Block> STATION_BLOCK_KEY = blockKey("surgery_station");
    private static final ResourceKey<Item> STATION_ITEM_KEY = itemKey("surgery_station");

    public static final ImplantItem OPTIC_LENS =
            implant("optic_lens", ImplantType.OPTIC_LENS);
    public static final ImplantItem ARM_PISTON =
            implant("arm_piston", ImplantType.ARM_PISTON);
    public static final ImplantItem SPINAL_BATTERY =
            implant("spinal_battery", ImplantType.SPINAL_BATTERY);
    public static final ImplantItem SUBDERMAL_PLATING =
            implant("subdermal_plating", ImplantType.SUBDERMAL_PLATING);
    private static final ResourceKey<Item> IMPLANT_BLUEPRINT_KEY = itemKey("implant_blueprint");
    public static final Item IMPLANT_BLUEPRINT = new Item(
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE).setId(IMPLANT_BLUEPRINT_KEY)
    );

    public static final SurgeryStationBlock SURGERY_STATION = new SurgeryStationBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.0F).setId(STATION_BLOCK_KEY)
    );
    public static final BlockItem SURGERY_STATION_ITEM =
            new BlockItem(SURGERY_STATION, new Item.Properties().setId(STATION_ITEM_KEY));
    public static final BlockEntityType<SurgeryStationBlockEntity> SURGERY_STATION_BLOCK_ENTITY =
            FabricBlockEntityTypeBuilder.create(SurgeryStationBlockEntity::new, SURGERY_STATION).build();
    public static final MenuType<SurgeryStationMenu> SURGERY_STATION_MENU =
            new ExtendedMenuType<>(SurgeryStationMenu::new, BlockPos.STREAM_CODEC.cast());

    private static final Map<ImplantType, ImplantItem> ITEMS_BY_TYPE = Map.of(
            ImplantType.OPTIC_LENS, OPTIC_LENS,
            ImplantType.ARM_PISTON, ARM_PISTON,
            ImplantType.SPINAL_BATTERY, SPINAL_BATTERY,
            ImplantType.SUBDERMAL_PLATING, SUBDERMAL_PLATING
    );
    private static boolean initialized;

    private ImplantFeature() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        registerItem("optic_lens", OPTIC_LENS);
        registerItem("arm_piston", ARM_PISTON);
        registerItem("spinal_battery", SPINAL_BATTERY);
        registerItem("subdermal_plating", SUBDERMAL_PLATING);
        Registry.register(BuiltInRegistries.ITEM, IMPLANT_BLUEPRINT_KEY, IMPLANT_BLUEPRINT);
        Registry.register(BuiltInRegistries.BLOCK, STATION_BLOCK_KEY, SURGERY_STATION);
        Registry.register(BuiltInRegistries.ITEM, STATION_ITEM_KEY, SURGERY_STATION_ITEM);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("surgery_station"), SURGERY_STATION_BLOCK_ENTITY);
        Registry.register(BuiltInRegistries.MENU, id("surgery_station"), SURGERY_STATION_MENU);

        // Class initialization registers the attachment before any player can exist.
        @SuppressWarnings("unused")
        var attachment = ImplantStateAttachments.PLAYER_IMPLANTS;

        PayloadTypeRegistry.serverboundPlay().register(ToggleOpticPayload.TYPE, ToggleOpticPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ToggleOpticPayload.TYPE, (payload, context) -> {
            var player = context.player();
            var state = ImplantStateAttachments.get(player);
            if (state.has(ImplantType.OPTIC_LENS)) {
                ImplantStateAttachments.set(player, state.withOpticEnabled(payload.enabled()));
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server ->
                server.getPlayerList().getPlayers().forEach(CorruptionService::tick)
        );
    }

    public static List<Item> creativeEntries() {
        return List.of(
                SURGERY_STATION_ITEM,
                IMPLANT_BLUEPRINT,
                OPTIC_LENS,
                ARM_PISTON,
                SPINAL_BATTERY,
                SUBDERMAL_PLATING
        );
    }

    public static Item itemFor(ImplantType type) {
        return ITEMS_BY_TYPE.get(type);
    }

    private static ImplantItem implant(String path, ImplantType type) {
        return new ImplantItem(type, new Item.Properties().setId(itemKey(path)));
    }

    private static void registerItem(String path, Item item) {
        Registry.register(BuiltInRegistries.ITEM, itemKey(path), item);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("one", PREFIX + path);
    }

    private static ResourceKey<Item> itemKey(String path) {
        return ResourceKey.create(Registries.ITEM, id(path));
    }

    private static ResourceKey<Block> blockKey(String path) {
        return ResourceKey.create(Registries.BLOCK, id(path));
    }
}
