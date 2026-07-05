package dev.kodin.one;

import dev.kodin.one.core.GalleryClientBootstrap;
import net.fabricmc.api.ClientModInitializer;

public final class OneClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		GalleryClientBootstrap.initialize();
	}
}
