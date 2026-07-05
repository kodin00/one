package dev.kodin.one.gallery.chromegristle.biomass.world;

import com.mojang.serialization.Codec;

import dev.kodin.one.gallery.chromegristle.biomass.content.BiomassBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * The remains of something enormous, half-swallowed by the meat.
 *
 * <p>Rolls one of three skeleton shapes per placement — a rib cage, a snaking
 * spinal column, or a single curved talon — scatters gore between the bones,
 * and sometimes buries a loot chest where the heart would have been. Refuses
 * to generate over water so bones never float on lakes or rivers.</p>
 */
public final class RibcageFeature extends Feature<NoneFeatureConfiguration> {
    public static final ResourceKey<LootTable> RIBCAGE_CACHE = ResourceKey.create(
            Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath("one", "chests/chrome_and_gristle/ribcage_cache")
    );
    private static final int NO_GROUND = Integer.MIN_VALUE;

    public RibcageFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        if (dryGroundY(level, origin.getX(), origin.getZ()) == NO_GROUND) {
            return false;
        }

        boolean placed = switch (random.nextInt(3)) {
            case 0 -> placeRibcage(level, random, origin);
            case 1 -> placeSpinalColumn(level, random, origin);
            default -> placeTalon(level, random, origin);
        };

        if (placed && random.nextFloat() < 0.45F) {
            placeHeartCache(level, random, origin);
        }
        return placed;
    }

    /**
     * Solid ground height at the column, or {@link #NO_GROUND} when the
     * surface there is water/lava — callers skip those columns entirely.
     */
    private int dryGroundY(WorldGenLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
        BlockPos surface = new BlockPos(x, y, z);
        if (!level.getFluidState(surface).isEmpty() || !level.getFluidState(surface.below()).isEmpty()) {
            return NO_GROUND;
        }
        return y;
    }

    // ------------------------------------------------------------ variants

    private boolean placeRibcage(WorldGenLevel level, RandomSource random, BlockPos origin) {
        boolean alongX = random.nextBoolean();
        int ribCount = 3 + random.nextInt(3);
        int halfWidth = 3 + random.nextInt(2);
        int height = 5 + random.nextInt(4);
        BlockState bone = BiomassBlocks.BONE_SPIRE.defaultBlockState();
        boolean placedAny = false;

        for (int rib = 0; rib < ribCount; rib++) {
            int along = rib * 3 - (ribCount - 1) * 3 / 2;

            for (int step = 0; step <= 24; step++) {
                double angle = Math.PI * step / 24.0;
                int across = (int) Math.round(Math.cos(angle) * halfWidth);
                int rise = (int) Math.round(Math.sin(angle) * height);

                int x = origin.getX() + (alongX ? along : across);
                int z = origin.getZ() + (alongX ? across : along);
                int surface = dryGroundY(level, x, z);
                if (surface == NO_GROUND) {
                    continue;
                }
                BlockPos arcPos = new BlockPos(x, surface + rise, z);
                placedAny |= placeIfReplaceable(level, arcPos, bone);

                if (rise == 0) {
                    for (int depth = 1; depth <= 3; depth++) {
                        BlockPos rootPos = arcPos.below(depth);
                        if (level.getBlockState(rootPos).isAir()) {
                            placeIfReplaceable(level, rootPos, bone);
                        }
                    }
                }
            }
        }

        scatterGore(level, random, origin, (ribCount - 1) * 3 / 2 + 1, halfWidth - 1);
        return placedAny;
    }

    /** A half-buried vertebral column snaking across the surface. */
    private boolean placeSpinalColumn(WorldGenLevel level, RandomSource random, BlockPos origin) {
        boolean alongX = random.nextBoolean();
        int length = 10 + random.nextInt(9);
        BlockState bone = BiomassBlocks.BONE_SPIRE.defaultBlockState();
        boolean placedAny = false;
        int drift = 0;

        for (int i = -length / 2; i <= length / 2; i++) {
            if (random.nextFloat() < 0.35F) {
                drift += random.nextInt(3) - 1;
            }
            int x = origin.getX() + (alongX ? i : drift);
            int z = origin.getZ() + (alongX ? drift : i);
            int surface = dryGroundY(level, x, z);
            if (surface == NO_GROUND) {
                continue;
            }

            BlockPos segment = new BlockPos(x, surface, z);
            placedAny |= placeIfReplaceable(level, segment, bone);

            // vertebra bump with side processes every third segment
            if (Math.floorMod(i, 3) == 0) {
                placeIfReplaceable(level, segment.above(), bone);
                BlockPos left = alongX ? segment.offset(0, 0, 1) : segment.offset(1, 0, 0);
                BlockPos right = alongX ? segment.offset(0, 0, -1) : segment.offset(-1, 0, 0);
                placeIfReplaceable(level, left, bone);
                placeIfReplaceable(level, right, bone);
            }
        }

        scatterGore(level, random, origin, length / 2, 2);
        return placedAny;
    }

    /** A single curved talon clawing out of the ground. */
    private boolean placeTalon(WorldGenLevel level, RandomSource random, BlockPos origin) {
        int reach = 5 + random.nextInt(3);
        int height = 7 + random.nextInt(4);
        int dirX = random.nextBoolean() ? 1 : -1;
        boolean alongX = random.nextBoolean();
        BlockState bone = BiomassBlocks.BONE_SPIRE.defaultBlockState();
        boolean placedAny = false;

        int baseY = dryGroundY(level, origin.getX(), origin.getZ());
        if (baseY == NO_GROUND) {
            return false;
        }

        for (int step = 0; step <= 20; step++) {
            double t = step / 20.0;
            double angle = t * Math.PI * 0.45;
            int out = (int) Math.round(Math.sin(angle) * reach) * dirX;
            int up = (int) Math.round((1 - Math.cos(angle)) * height);

            int x = origin.getX() + (alongX ? out : 0);
            int z = origin.getZ() + (alongX ? 0 : out);
            BlockPos tip = new BlockPos(x, baseY + up, z);
            placedAny |= placeIfReplaceable(level, tip, bone);

            // thick at the base, tapering toward the tip
            if (t < 0.5) {
                placeIfReplaceable(level, tip.above(), bone);
                if (t < 0.25) {
                    placeIfReplaceable(level, alongX ? tip.offset(0, 0, 1) : tip.offset(1, 0, 0), bone);
                }
            }
        }

        scatterGore(level, random, origin, 3, 3);
        return placedAny;
    }

    // ---------------------------------------------------------------- gore

    private void scatterGore(
            WorldGenLevel level,
            RandomSource random,
            BlockPos origin,
            int reachA,
            int reachB
    ) {
        for (int a = -reachA; a <= reachA; a++) {
            for (int b = -reachB; b <= reachB; b++) {
                int x = origin.getX() + a;
                int z = origin.getZ() + b;
                int surface = dryGroundY(level, x, z);
                if (surface == NO_GROUND) {
                    continue;
                }
                BlockPos surfacePos = new BlockPos(x, surface, z);
                BlockPos groundPos = surfacePos.below();

                float roll = random.nextFloat();
                if (roll < 0.08F) {
                    placeIfReplaceable(level, surfacePos, BiomassBlocks.PULSE_SAC.defaultBlockState());
                } else if (roll < 0.30F && level.getBlockState(groundPos).is(BiomassBlocks.MUSCLE)) {
                    placeIfReplaceable(level, surfacePos, BiomassBlocks.FLESH_TENDRIL.defaultBlockState());
                } else if (roll < 0.42F && !level.getBlockState(groundPos).isAir()) {
                    setBlock(level, groundPos, BiomassBlocks.VEIN.defaultBlockState());
                }
            }
        }
    }

    private void placeHeartCache(WorldGenLevel level, RandomSource random, BlockPos origin) {
        int surface = dryGroundY(level, origin.getX(), origin.getZ());
        if (surface == NO_GROUND) {
            return;
        }
        BlockPos chestPos = new BlockPos(origin.getX(), surface, origin.getZ());
        setBlock(level, chestPos, Blocks.CHEST.defaultBlockState());
        RandomizableContainer.setBlockEntityLootTable(level, random, chestPos, RIBCAGE_CACHE);
    }

    private boolean placeIfReplaceable(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState existing = level.getBlockState(pos);
        if (existing.isAir() || existing.canBeReplaced()) {
            setBlock(level, pos, state);
            return true;
        }
        return false;
    }
}
