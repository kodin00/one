package dev.kodin.one.gallery.chromegristle.biomass.world;

import net.minecraft.resources.Identifier;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;
import terrablender.api.TerraBlenderApi;

/**
 * TerraBlender lifecycle adapter.
 *
 * <p>Register this class in Fabric metadata's {@code terrablender} entrypoint.</p>
 */
public final class BiomassTerraBlender implements TerraBlenderApi {
    private static final Identifier REGION_ID =
            Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/biomass_region");

    @Override
    public void onTerraBlenderInitialized() {
        Regions.register(REGION_ID, new BiomassRegion(REGION_ID, 1));
        SurfaceRuleManager.addSurfaceRules(
                SurfaceRuleManager.RuleCategory.OVERWORLD,
                "one",
                BiomassSurfaceRules.create()
        );
    }
}
