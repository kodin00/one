package dev.kodin.one.core;

import dev.kodin.one.One;
import dev.kodin.one.core.catalog.CreativeTabCatalog;
import net.minecraft.resources.Identifier;

/**
 * Stable services shared with gallery modules during common initialization.
 */
public record GalleryContext(String namespace, CreativeTabCatalog creativeTab) {
	public GalleryContext {
		if (!One.MOD_ID.equals(namespace)) {
			throw new IllegalArgumentException("Gallery modules must register in the '" + One.MOD_ID + "' namespace");
		}
	}

	public Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(namespace, path);
	}
}
