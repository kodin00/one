package dev.kodin.one.core;

/**
 * Common-side contract for a self-contained gallery module.
 *
 * <p>Implementations are discovered through {@value GalleryEntrypoints#MAIN}.
 * Modules may depend on core contracts, but must not depend on one another.</p>
 */
public interface GalleryModule {
	/**
	 * A stable, lowercase identifier used for diagnostics and deterministic ordering.
	 */
	String id();

	/**
	 * Registers this module's common content and behavior.
	 */
	void initialize(GalleryContext context);
}
