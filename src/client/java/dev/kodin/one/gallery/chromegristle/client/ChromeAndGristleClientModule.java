package dev.kodin.one.gallery.chromegristle.client;

import dev.kodin.one.core.GalleryClientContext;
import dev.kodin.one.core.GalleryClientModule;
import dev.kodin.one.gallery.chromegristle.biomass.BiomassClientFeature;
import dev.kodin.one.gallery.chromegristle.drone.DroneClientFeature;
import dev.kodin.one.gallery.chromegristle.implant.ImplantClientFeature;

public final class ChromeAndGristleClientModule implements GalleryClientModule {
	@Override
	public String id() {
		return "chrome_and_gristle";
	}

	@Override
	public void initializeClient(GalleryClientContext context) {
		ImplantClientFeature.initialize();
		BiomassClientFeature.initialize();
		DroneClientFeature.initialize();
	}
}
