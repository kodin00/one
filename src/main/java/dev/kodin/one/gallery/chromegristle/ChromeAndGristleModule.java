package dev.kodin.one.gallery.chromegristle;

import dev.kodin.one.core.GalleryContext;
import dev.kodin.one.core.GalleryModule;
import dev.kodin.one.gallery.chromegristle.biomass.BiomassFeature;
import dev.kodin.one.gallery.chromegristle.drone.DroneFeature;
import dev.kodin.one.gallery.chromegristle.implant.ImplantFeature;

/**
 * Composition root for the Chrome & Gristle gallery entry.
 *
 * <p>The three feature slices intentionally know nothing about the gallery
 * bootstrap or about future gallery modules.</p>
 */
public final class ChromeAndGristleModule implements GalleryModule {
	@Override
	public String id() {
		return "chrome_and_gristle";
	}

	@Override
	public void initialize(GalleryContext context) {
		ImplantFeature.initialize();
		BiomassFeature.initialize();
		DroneFeature.initialize();

		ImplantFeature.creativeEntries().forEach(item -> context.creativeTab().add(() -> item));
		BiomassFeature.creativeEntries().forEach(item -> context.creativeTab().add(() -> item));
		DroneFeature.creativeEntries().forEach(item -> context.creativeTab().add(() -> item));
		context.creativeTab().icon(() -> ImplantFeature.SURGERY_STATION_ITEM);
	}
}
