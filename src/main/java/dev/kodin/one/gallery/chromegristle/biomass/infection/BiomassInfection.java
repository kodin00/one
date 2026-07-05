package dev.kodin.one.gallery.chromegristle.biomass.infection;

import com.mojang.serialization.Codec;
import dev.kodin.one.gallery.chromegristle.biomass.entity.BiomassEntities;
import dev.kodin.one.gallery.chromegristle.biomass.entity.FleshHuskEntity;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;

public final class BiomassInfection {
    public static final AttachmentType<Boolean> INFECTED = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("one", "chrome_and_gristle/infected"),
            builder -> builder
                    .initializer(() -> false)
                    .persistent(Codec.BOOL)
                    .syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all())
    );

    private BiomassInfection() {
    }

    public static void initialize() {
        ServerTickEvents.END_LEVEL_TICK.register(BiomassInfection::tick);
        ServerLivingEntityEvents.AFTER_DEATH.register(BiomassInfection::onDeath);
    }

    /**
     * An infected animal does not stay dead — the parasite walks the corpse
     * back out as a Flesh Husk.
     */
    private static void onDeath(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof Animal) || !isInfected(entity)) {
            return;
        }
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }

        FleshHuskEntity husk = BiomassEntities.FLESH_HUSK.create(level, EntitySpawnReason.CONVERSION);
        if (husk == null) {
            return;
        }
        husk.snapTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), 0.0F);
        level.addFreshEntity(husk);

        level.sendParticles(
                ParticleTypes.DAMAGE_INDICATOR,
                entity.getX(),
                entity.getY(0.5),
                entity.getZ(),
                12,
                0.4,
                0.4,
                0.4,
                0.1
        );
        level.playSound(
                null,
                entity.blockPosition(),
                SoundEvents.ZOMBIE_VILLAGER_CONVERTED,
                SoundSource.HOSTILE,
                0.8F,
                0.6F
        );
    }

    public static boolean isInfected(LivingEntity entity) {
        return entity.getAttachedOrElse(INFECTED, false);
    }

    public static void infect(LivingEntity entity) {
        entity.setAttached(INFECTED, true);
        entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0, true, false, true));
        entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 12_000, 0, true, false, false));
    }

    public static void cure(LivingEntity entity) {
        entity.setAttached(INFECTED, false);
    }

    private static void tick(ServerLevel level) {
        if (level.getGameTime() % 40L != 0L) {
            return;
        }

        for (var player : level.players()) {
            if (isInfected(player)) {
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0, true, false, true));
            }
        }
    }
}
