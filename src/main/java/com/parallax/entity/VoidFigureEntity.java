package com.parallax.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The Tall Figure. Fully black. Silent. Harmless.
 * It stands still and watches. If you look at it for too long, or walk too close, it is simply gone.
 */
public class VoidFigureEntity extends PathAwareEntity {
    private int watchedTicks = 0;

    public VoidFigureEntity(EntityType<? extends VoidFigureEntity> type, World world) {
        super(type, world);
        setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 64.0f));
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;

        PlayerEntity player = getWorld().getClosestPlayer(this, 48.0);
        if (player == null) {
            watchedTicks = 0;
            return;
        }
        if (squaredDistanceTo(player) < 25.0) {
            vanish();
            return;
        }
        if (isLookedAtBy(player)) {
            if (++watchedTicks > 70) vanish();
        } else {
            watchedTicks = Math.max(0, watchedTicks - 2);
        }
    }

    private boolean isLookedAtBy(PlayerEntity player) {
        Vec3d look = player.getRotationVec(1.0f).normalize();
        Vec3d to = new Vec3d(getX() - player.getX(), getEyeY() - player.getEyeY(), getZ() - player.getZ());
        double dist = to.length();
        if (dist < 0.001) return true;
        double dot = look.dotProduct(to.multiply(1.0 / dist));
        return dot > 1.0 - 0.03 / dist && player.canSee(this);
    }

    private void vanish() {
        if (getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.6, getZ(), 30, 0.3, 0.9, 0.3, 0.01);
        }
        discard();
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !(source.isOf(DamageTypes.GENERIC_KILL) || source.isOf(DamageTypes.OUT_OF_WORLD));
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}
