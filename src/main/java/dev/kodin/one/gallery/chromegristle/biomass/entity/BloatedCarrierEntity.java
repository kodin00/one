package dev.kodin.one.gallery.chromegristle.biomass.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class BloatedCarrierEntity extends AnimatedBiomassMonster {
    public BloatedCarrierEntity(EntityType<? extends BloatedCarrierEntity> type, Level level) {
        super(type, level);
        this.xpReward = 12;
    }

    @Override
    protected String idleAnimation() {
        return "animation.bloated_carrier.idle";
    }

    @Override
    protected String movementAnimation() {
        return "animation.bloated_carrier.walk";
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.72D, false));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.65D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        int crawlerCount = 2 + getRandom().nextInt(3);
        for (int index = 0; index < crawlerCount; index++) {
            BiomassEntities.PARASITE_CRAWLER.spawn(level, blockPosition(), EntitySpawnReason.TRIGGERED);
        }
    }
}
