package dev.kodin.one.gallery.chromegristle.implant;

import com.mojang.blaze3d.platform.InputConstants;
import dev.kodin.one.gallery.chromegristle.implant.network.ToggleOpticPayload;
import dev.kodin.one.gallery.chromegristle.implant.render.ImplantPlayerRenderLayer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class ImplantClientFeature {
    private static boolean initialized;
    private static KeyMapping toggleOptic;
    private static final ModelLayerLocation IMPLANT_MODEL = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/player_implants"),
            "main"
    );

    private ImplantClientFeature() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        ModelLayerRegistry.registerModelLayer(
                IMPLANT_MODEL,
                () -> LayerDefinition.create(
                        PlayerModel.createMesh(new CubeDeformation(0.18F), false),
                        64,
                        64
                )
        );
        LivingEntityRenderLayerRegistrationCallback.EVENT.register(
                (entityType, renderer, registrationHelper, context) -> {
                    if (renderer instanceof AvatarRenderer<?> avatarRenderer) {
                        registrationHelper.register(new ImplantPlayerRenderLayer(
                                avatarRenderer,
                                new PlayerModel(context.bakeLayer(IMPLANT_MODEL), false)
                        ));
                    }
                }
        );
        MenuScreens.register(ImplantFeature.SURGERY_STATION_MENU, SurgeryStationScreen::new);
        toggleOptic = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.one.chrome_and_gristle.toggle_optic",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                KeyMapping.Category.GAMEPLAY
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.getConnection() == null) {
                return;
            }
            while (toggleOptic.consumeClick()) {
                boolean current = ImplantStateAttachments.get(client.player).opticEnabled();
                ClientPlayNetworking.send(new ToggleOpticPayload(!current));
            }
        });
    }
}
