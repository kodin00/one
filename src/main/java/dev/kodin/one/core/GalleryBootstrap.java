package dev.kodin.one.core;

import dev.kodin.one.One;
import dev.kodin.one.core.catalog.OneCreativeTab;
import net.fabricmc.loader.api.FabricLoader;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Discovers and initializes common gallery modules without coupling core to
 * their implementation classes.
 */
public final class GalleryBootstrap {
	private static final Pattern MODULE_ID = Pattern.compile("[a-z0-9][a-z0-9_-]*");
	private static boolean initialized;

	private GalleryBootstrap() {
	}

	public static synchronized void initialize() {
		if (initialized) {
			return;
		}

		GalleryContext context = new GalleryContext(One.MOD_ID, OneCreativeTab.catalog());
		List<GalleryModule> modules = FabricLoader.getInstance()
				.getEntrypoints(GalleryEntrypoints.MAIN, GalleryModule.class)
				.stream()
				.sorted(Comparator.comparing(GalleryModule::id))
				.toList();

		Set<String> ids = new HashSet<>();

		for (GalleryModule module : modules) {
			validateId(module.id(), ids);
			One.LOGGER.info("Initializing gallery module '{}'", module.id());
			module.initialize(context);
		}

		initialized = true;
		One.LOGGER.info("Initialized {} gallery module(s)", modules.size());
	}

	private static void validateId(String id, Set<String> ids) {
		if (id == null || !MODULE_ID.matcher(id).matches()) {
			throw new IllegalStateException("Invalid gallery module id: " + id);
		}

		if (!ids.add(id)) {
			throw new IllegalStateException("Duplicate gallery module id: " + id);
		}
	}
}
