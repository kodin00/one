package dev.kodin.one.gallery.chromegristle.data;

import dev.kodin.one.core.data.GalleryDataContext;
import dev.kodin.one.core.data.GalleryDataModule;

/**
 * Datagen extension point for Chrome & Gristle. Static resources are checked
 * into the project for the first iteration; providers can be added here
 * without changing the core bootstrap.
 */
public final class ChromeAndGristleDataModule implements GalleryDataModule {
	@Override
	public String id() {
		return "chrome_and_gristle";
	}

	@Override
	public void initializeData(GalleryDataContext context) {
		// Intentionally empty until generated registries replace the checked-in JSON.
	}
}
