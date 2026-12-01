package com.example.learningbook.entity;

import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.BirdNavigation;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.EnumSet;

/** Астральный скат — крупный мирный летун, «кит неба» (этап 5, см. docs/CREATURES.md). Медленно кружит высоко, не атакует. */
public class AstralRayEntity extends PathAwareEntity {
    /** Центр круга, вокруг которого скат кружит. */
    private Vec3d anchor;
    private double angle;

    public AstralRayEntity(EntityType<? extends AstralRayEntity> type, World world) {
        super(type, world);
        this.moveControl = new FlightMoveControl(this, 6, true);
        this.angle = world.getRandom().nextDouble() * Math.PI * 2.0;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
            .add(EntityAttributes.GENERIC_FLYING_SPEED, 0.10)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.10);
    }

    @Override
    protected EntityNavigation createNavigation(World world) {
        BirdNavigation nav = new BirdNavigation(this, world);
        nav.setCanPathThroughDoors(false);
        nav.setCanSwim(false);
        return nav;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new CircleSkyGoal(this));
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, net.minecraft.entity.damage.DamageSource source) {
        return false;
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return distanceSquared > 128.0 * 128.0;
    }

    // Заглушки: гул маяка (редко, ~1 из 6 «позывов») и ванильные звуки фантома. Свои звуки — см. docs/CREATURES.md.
    @Override
    protected SoundEvent getAmbientSound() {
        return this.random.nextInt(6) == 0 ? SoundEvents.BLOCK_BEACON_AMBIENT : null;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.entity.damage.DamageSource source) {
        return SoundEvents.ENTITY_PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PHANTOM_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.6f;
    }

    /** Кружит по большой окружности на высоте 10–18 блоков над поверхностью. */
    private static class CircleSkyGoal extends Goal {
        private final AstralRayEntity ray;
        private Vec3d target;
        private int ticks;

        CircleSkyGoal(AstralRayEntity ray) {
            this.ray = ray;
            this.setControls(EnumSet.of(Goal.Control.MOVE));
        }

        @Override
        public boolean canStart() {
            return true;
        }

        @Override
        public boolean shouldContinue() {
            return this.target != null && this.ticks < 160 && this.ray.squaredDistanceTo(this.target) > 4.0;
        }

        @Override
        public void start() {
            this.ticks = 0;
            if (this.ray.anchor == null || this.ray.squaredDistanceTo(this.ray.anchor) > 40.0 * 40.0) {
                this.ray.anchor = this.ray.getPos();
            }
            this.ray.angle += 0.55 + this.ray.getRandom().nextDouble() * 0.3;
            double radius = 12.0 + this.ray.getRandom().nextDouble() * 6.0;
            double x = this.ray.anchor.x + Math.cos(this.ray.angle) * radius;
            double z = this.ray.anchor.z + Math.sin(this.ray.angle) * radius;
            int ground = this.ray.getWorld().getTopY(Heightmap.Type.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
            double y = ground + 10.0 + this.ray.getRandom().nextDouble() * 8.0;
            this.target = new Vec3d(x, y, z);
        }

        @Override
        public void tick() {
            this.ticks++;
            if (this.target != null) {
                this.ray.getMoveControl().moveTo(this.target.x, this.target.y, this.target.z, 0.8);
            }
        }

        @Override
        public void stop() {
            this.target = null;
        }
    }
}
