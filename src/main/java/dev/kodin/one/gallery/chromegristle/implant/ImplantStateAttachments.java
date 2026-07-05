package dev.kodin.one.gallery.chromegristle.implant;

import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantSlot;
import dev.kodin.one.gallery.chromegristle.implant.domain.ImplantType;
import dev.kodin.one.gallery.chromegristle.implant.domain.PlayerImplantState;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public final class ImplantStateAttachments {
    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerImplantState> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public PlayerImplantState decode(RegistryFriendlyByteBuf buffer) {
                    int count = buffer.readVarInt();
                    Map<ImplantSlot, ImplantType> installed = new EnumMap<>(ImplantSlot.class);
                    for (int i = 0; i < count; i++) {
                        ImplantSlot slot = buffer.readEnum(ImplantSlot.class);
                        ImplantType type = buffer.readEnum(ImplantType.class);
                        if (type.supports(slot)) {
                            installed.put(slot, type);
                        }
                    }
                    return new PlayerImplantState(
                            installed,
                            buffer.readVarInt(),
                            buffer.readBoolean()
                    );
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buffer, PlayerImplantState state) {
                    buffer.writeVarInt(state.installed().size());
                    state.installed().forEach((slot, type) -> {
                        buffer.writeEnum(slot);
                        buffer.writeEnum(type);
                    });
                    buffer.writeVarInt(state.energy());
                    buffer.writeBoolean(state.opticEnabled());
                }
            };

    public static final AttachmentType<PlayerImplantState> PLAYER_IMPLANTS = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/player_implants"),
            builder -> builder
                    .initializer(() -> PlayerImplantState.EMPTY)
                    .persistent(PlayerImplantState.CODEC)
                    .copyOnDeath()
                    .syncWith(STREAM_CODEC, AttachmentSyncPredicate.all())
    );

    private ImplantStateAttachments() {
    }

    public static PlayerImplantState get(Player player) {
        return player.getAttachedOrCreate(PLAYER_IMPLANTS);
    }

    public static void set(Player player, PlayerImplantState state) {
        player.setAttached(PLAYER_IMPLANTS, state);
    }
}
