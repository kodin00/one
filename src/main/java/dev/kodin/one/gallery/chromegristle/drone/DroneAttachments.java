package dev.kodin.one.gallery.chromegristle.drone;

import java.util.List;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public final class DroneAttachments {
	public static final AttachmentType<DroneState> STATE = AttachmentRegistry.create(
			Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/drone_state"),
			builder -> builder
					.initializer(DroneState::unowned)
					.persistent(DroneState.CODEC)
					.syncWith(DroneState.STREAM_CODEC, AttachmentSyncPredicate.all())
	);
	public static final AttachmentType<List<ItemStack>> INVENTORY = AttachmentRegistry.create(
			Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/drone_inventory"),
			builder -> builder
					.initializer(List::of)
					.persistent(ItemStack.CODEC.listOf())
					.syncWith(
							ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()),
							AttachmentSyncPredicate.all()
					)
	);

	private DroneAttachments() {
	}

	public static void initialize() {
		// Loading this class registers the attachment type.
	}
}
