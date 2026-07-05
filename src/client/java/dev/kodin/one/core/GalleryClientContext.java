package dev.kodin.one.core;

import dev.kodin.one.One;
import net.minecraft.resources.Identifier;

public record GalleryClientContext(String namespace) {
	public GalleryClientContext {
		if (!One.MOD_ID.equals(namespace)) {
			throw new IllegalArgumentException("Gallery client modules must use the '" + One.MOD_ID + "' namespace");
		}
	}

	public Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(namespace, path);
	}
}
