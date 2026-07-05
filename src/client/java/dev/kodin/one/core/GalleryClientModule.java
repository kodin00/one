package dev.kodin.one.core;

/**
 * Client-only contract for a gallery module's renderers, screens, and input.
 */
public interface GalleryClientModule {
	String id();

	void initializeClient(GalleryClientContext context);
}
