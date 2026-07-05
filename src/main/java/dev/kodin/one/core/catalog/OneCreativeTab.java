package dev.kodin.one.core.catalog;

import dev.kodin.one.One;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;

/**
 * The single inventory category shared by every module in the gallery.
 */
public final class OneCreativeTab {
	public static final ResourceKey<CreativeModeTab> KEY = ResourceKey.create(
			Registries.CREATIVE_MODE_TAB,
			One.id("main")
	);

	private static final CreativeTabCatalog CATALOG = new CreativeTabCatalog();
	private static boolean initialized;

	private OneCreativeTab() {
	}

	public static CreativeTabCatalog catalog() {
		return CATALOG;
	}

	public static synchronized void initialize() {
		if (initialized) {
			return;
		}

		CATALOG.freeze();
		Registry.register(
				BuiltInRegistries.CREATIVE_MODE_TAB,
				KEY,
				FabricCreativeModeTab.builder()
						.title(Component.translatable("itemGroup.one"))
						.icon(CATALOG::createIcon)
						.displayItems((context, output) -> output.acceptAll(CATALOG.createEntries()))
						.build()
		);
		initialized = true;
	}
}
