package dev.kodin.one.core.data;

import dev.kodin.one.One;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.resources.Identifier;

public record GalleryDataContext(String namespace, FabricDataGenerator generator) {
	public GalleryDataContext {
		if (!One.MOD_ID.equals(namespace)) {
			throw new IllegalArgumentException("Gallery data modules must use the '" + One.MOD_ID + "' namespace");
		}
	}

	public Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(namespace, path);
	}

	public FabricDataGenerator.Pack createPack() {
		return generator.createPack();
	}
}
