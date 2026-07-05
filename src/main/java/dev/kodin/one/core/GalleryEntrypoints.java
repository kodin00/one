package dev.kodin.one.core;

/**
 * Fabric Loader entrypoint keys used to discover independent gallery modules.
 */
public final class GalleryEntrypoints {
	public static final String MAIN = "one:gallery_module";
	public static final String CLIENT = "one:gallery_client_module";
	public static final String DATA = "one:gallery_data_module";

	private GalleryEntrypoints() {
	}
}
