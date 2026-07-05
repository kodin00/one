package dev.kodin.one;

import dev.kodin.one.core.GalleryBootstrap;
import dev.kodin.one.core.catalog.OneCreativeTab;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class One implements ModInitializer {
	public static final String MOD_ID = "one";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		GalleryBootstrap.initialize();
		OneCreativeTab.initialize();
	}
}
