package dev.kodin.one.gallery.chromegristle.biomass.entity;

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

/**
 * What is left of an animal after the parasite finishes with it: a shambling
 * husk split open at the ribs, walking on the parasite's terms. Zombie-tier
 * threat — the horror is the look, not the stats.
 */
public final class FleshHuskEntity extends AnimatedBiomassMonster {
    public FleshHuskEntity(EntityType<? extends FleshHuskEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    @Override
    protected String idleAnimation() {
        return "animation.flesh_husk.idle";
    }

    @Override
    protected String movementAnimation() {
        return "animation.flesh_husk.walk";
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05D, false));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.85D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }
}
