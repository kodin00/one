package dev.kodin.one.gallery.chromegristle.biomass.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

abstract class AnimatedBiomassMonster extends Monster implements GeoEntity {
	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

	protected AnimatedBiomassMonster(EntityType<? extends Monster> type, Level level) {
		super(type, level);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>("movement", 5, state ->
				state.setAndContinue(RawAnimation.begin().thenLoop(
						state.isMoving() ? movementAnimation() : idleAnimation()
				))));
	}

	protected abstract String idleAnimation();

	protected abstract String movementAnimation();

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}
}
