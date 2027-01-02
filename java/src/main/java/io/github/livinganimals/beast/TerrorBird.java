package io.github.livinganimals.beast;

import io.github.livinganimals.AnimalConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Runs people down in the open by day. At night it is drowsy, and minds only who comes very close. */
public class TerrorBird extends Beast {
	public static final int NEAR = 24, NEAR_AT_NIGHT = 4;

	public TerrorBird(EntityType<? extends TerrorBird> type, Level level) {
		super(type, level, 8);
	}

	public static AttributeSupplier.Builder attributes() {
		return attributes(30, 7, 0.33, NEAR).add(Attributes.FALL_DAMAGE_MULTIPLIER, 0);
	}

	@Override
	protected double sees() {
		return NEAR;
	}

	@Override
	protected boolean allowed() {
		return AnimalConfig.INSTANCE.dangerousAnimals;
	}

	@Override
	public boolean dares(LivingEntity who, ServerLevel level) {
		if (who == getTarget()) return true;
		int near = Beasts.night(level) ? NEAR_AT_NIGHT : NEAR;
		return distanceToSqr(who) < near * near;
	}

	@Override
	public void setTarget(@Nullable LivingEntity who) {
		if (who != null && getTarget() == null && !level().isClientSide()) playSound(SoundEvents.PHANTOM_AMBIENT, 1.5F, 0.8F);
		super.setTarget(who);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.PARROT_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.PARROT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.PARROT_DEATH;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 200;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.5F;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState s) {
		playSound(SoundEvents.WOLF_STEP, 0.25F, 0.7F);
	}
}
