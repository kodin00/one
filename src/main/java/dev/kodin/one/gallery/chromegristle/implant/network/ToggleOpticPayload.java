package dev.kodin.one.gallery.chromegristle.implant.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ToggleOpticPayload(boolean enabled) implements CustomPacketPayload {
    public static final Type<ToggleOpticPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/toggle_optic")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleOpticPayload> CODEC =
            StreamCodec.of(
                    (buffer, payload) -> buffer.writeBoolean(payload.enabled),
                    buffer -> new ToggleOpticPayload(buffer.readBoolean())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
