package dev.kodin.one.gallery.chromegristle.biomass.entity;

import dev.kodin.one.gallery.chromegristle.biomass.infection.BiomassInfection;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class ParasiteCrawlerEntity extends AnimatedBiomassMonster {
    private int latchTicks;

    public ParasiteCrawlerEntity(EntityType<? extends ParasiteCrawlerEntity> type, Level level) {
        super(type, level);
        this.xpReward = 4;
    }

    @Override
    protected String idleAnimation() {
        return "animation.parasite_crawler.idle";
    }

    @Override
    protected String movementAnimation() {
        return "animation.parasite_crawler.attack";
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.35D, false));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 1.15D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Animal.class, true));
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt && target instanceof LivingEntity livingTarget) {
            BiomassInfection.infect(livingTarget);
            if (!isPassenger()) {
                startRiding(livingTarget, true, true);
                latchTicks = 0;
            }
        }
        return hurt;
    }

    @Override
    public void tick() {
        super.tick();

        if (isPassenger()) {
            latchTicks++;
            if (latchTicks >= 100 || getVehicle() == null || !getVehicle().isAlive()) {
                stopRiding();
                latchTicks = 0;
            }
        }
    }
}
