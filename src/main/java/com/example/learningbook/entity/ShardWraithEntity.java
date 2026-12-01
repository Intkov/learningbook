package com.example.learningbook.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Осколочный призрак — хранитель осколков, ближний бой. При уроне «мигает» на 3–4 блока (этап 5, см. docs/CREATURES.md). */
public class ShardWraithEntity extends HostileEntity {
    private int blinkCooldown;

    public ShardWraithEntity(EntityType<? extends ShardWraithEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 8;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(6, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.blinkCooldown > 0) {
            --this.blinkCooldown;
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && !this.getWorld().isClient && this.isAlive() && this.blinkCooldown <= 0 && this.blink()) {
            this.blinkCooldown = 60;
        }
        return hurt;
    }

    /** Короткий скачок на 3–4 блока в свободное место с опорой под ногами. */
    private boolean blink() {
        for (int i = 0; i < 10; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double dist = 3.0 + this.random.nextDouble();
            double dx = Math.cos(angle) * dist;
            double dz = Math.sin(angle) * dist;
            double x = this.getX() + dx;
            double z = this.getZ() + dz;
            BlockPos below = BlockPos.ofFloored(x, this.getY() - 1.0, z);
            if (!this.getWorld().getBlockState(below).isSolidBlock(this.getWorld(), below)) {
                continue;
            }
            if (!this.getWorld().isSpaceEmpty(this, this.getBoundingBox().offset(dx, 0.0, dz))) {
                continue;
            }
            ((ServerWorld) this.getWorld()).spawnParticles(ParticleTypes.END_ROD, this.getX(), this.getBodyY(0.5), this.getZ(), 12, 0.3, 0.5, 0.3, 0.05);
            this.refreshPositionAndAngles(x, this.getY(), z, this.getYaw(), this.getPitch());
            this.getNavigation().stop();
            this.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 0.6f, 1.7f);
            return true;
        }
        return false;
    }

    // Заглушки (ванильные звуки). Свои — «шёпот/звон стекла», см. docs/CREATURES.md.
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BLOCK_GLASS_BREAK;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_STEP, 0.15f, 1.0f);
    }
}
