package dev.kodin.one.core.data;

import dev.kodin.one.One;
import dev.kodin.one.core.GalleryEntrypoints;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGeneratorEntrypoint;
import net.fabricmc.loader.api.FabricLoader;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class OneDataGenerator implements FabricDataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		GalleryDataContext context = new GalleryDataContext(One.MOD_ID, generator);
		List<GalleryDataModule> modules = FabricLoader.getInstance()
				.getEntrypoints(GalleryEntrypoints.DATA, GalleryDataModule.class)
				.stream()
				.sorted(Comparator.comparing(GalleryDataModule::id))
				.toList();
		Set<String> ids = new HashSet<>();

		for (GalleryDataModule module : modules) {
			if (!ids.add(module.id())) {
				throw new IllegalStateException("Duplicate gallery data module id: " + module.id());
			}

			One.LOGGER.info("Initializing gallery data module '{}'", module.id());
			module.initializeData(context);
		}
	}
}
