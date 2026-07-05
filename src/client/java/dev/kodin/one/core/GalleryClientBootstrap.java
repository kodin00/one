package dev.kodin.one.core;

import dev.kodin.one.One;
import net.fabricmc.loader.api.FabricLoader;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class GalleryClientBootstrap {
	private static boolean initialized;

	private GalleryClientBootstrap() {
	}

	public static synchronized void initialize() {
		if (initialized) {
			return;
		}

		GalleryClientContext context = new GalleryClientContext(One.MOD_ID);
		List<GalleryClientModule> modules = FabricLoader.getInstance()
				.getEntrypoints(GalleryEntrypoints.CLIENT, GalleryClientModule.class)
				.stream()
				.sorted(Comparator.comparing(GalleryClientModule::id))
				.toList();
		Set<String> ids = new HashSet<>();

		for (GalleryClientModule module : modules) {
			if (!ids.add(module.id())) {
				throw new IllegalStateException("Duplicate gallery client module id: " + module.id());
			}

			One.LOGGER.info("Initializing gallery client module '{}'", module.id());
			module.initializeClient(context);
		}

		initialized = true;
	}
}
