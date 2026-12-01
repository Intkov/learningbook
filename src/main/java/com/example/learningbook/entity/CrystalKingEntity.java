package com.example.learningbook.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * Кристальный король — мини-босс Астрала (этап 6, см. docs/CREATURES.md).
 * Фаза 1: ближний бой + кристальный залп (5 лучей). Фаза 2 (ниже 50% здоровья): крылья раскрыты, залп из 9 лучей,
 * чаще и сильнее, король быстрее. Есть босс-бар. Не деспавнится. Появляется только из яйца призыва.
 */
public class CrystalKingEntity extends HostileEntity {
    private static final TrackedData<Boolean> ENRAGED = DataTracker.registerData(CrystalKingEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> CHARGING = DataTracker.registerData(CrystalKingEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private final ServerBossBar bossBar = new ServerBossBar(this.getDisplayName(), BossBar.Color.PURPLE, BossBar.Style.PROGRESS);
    private int volleyCooldown = 80;
    /** Раскрытие крыльев 0..1 (только для анимации на клиенте). */
    private float wingProgress;

    public CrystalKingEntity(EntityType<? extends CrystalKingEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 120;
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 150.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.26)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9.0)
            .add(EntityAttributes.GENERIC_ARMOR, 6.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.7)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(ENRAGED, false);
        this.dataTracker.startTracking(CHARGING, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new VolleyGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 10.0f));
        this.goalSelector.add(6, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    public boolean isEnraged() {
        return this.dataTracker.get(ENRAGED);
    }

    public boolean isCharging() {
        return this.dataTracker.get(CHARGING);
    }

    private void setCharging(boolean value) {
        this.dataTracker.set(CHARGING, value);
    }

    public float getWingProgress() {
        return this.wingProgress;
    }

    private void setEnraged(boolean value) {
        this.dataTracker.set(ENRAGED, value);
        this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(value ? 0.32 : 0.26);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.volleyCooldown > 0) {
            --this.volleyCooldown;
        }
        if (this.getWorld().isClient) {
            float target = (this.isEnraged() || this.isCharging()) ? 1.0f : 0.0f;
            this.wingProgress += MathHelper.clamp(target - this.wingProgress, -0.08f, 0.08f);
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());
        if (!this.isEnraged() && this.getHealth() <= this.getMaxHealth() * 0.5f) {
            this.setEnraged(true);
            this.enterPhaseTwo();
        }
    }

    /** Рык, вспышка и отбрасывание тех, кто рядом. Один раз при смене фазы. */
    private void enterPhaseTwo() {
        this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 2.0f, 0.6f);
        if (this.getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.END_ROD, this.getX(), this.getBodyY(0.5), this.getZ(), 60, 0.8, 1.0, 0.8, 0.15);
        }
        for (PlayerEntity p : this.getWorld().getEntitiesByClass(PlayerEntity.class, this.getBoundingBox().expand(6.0), e -> e.isAlive())) {
            p.takeKnockback(1.2, this.getX() - p.getX(), this.getZ() - p.getZ());
        }
        this.volleyCooldown = 30;
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, net.minecraft.block.BlockState state, BlockPos landedPosition) {
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    // ----- босс-бар -----
    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public void setCustomName(Text name) {
        super.setCustomName(name);
        this.bossBar.setName(this.getDisplayName());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (this.hasCustomName()) {
            this.bossBar.setName(this.getDisplayName());
        }
        this.setEnraged(nbt.getBoolean("Enraged"));
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Enraged", this.isEnraged());
    }

    // Заглушки (ванильные звуки). Свои — «глубокий звон кристалла, рык», см. docs/CREATURES.md.
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_RAVAGER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_STEP, 0.4f, 0.7f);
    }

    /** Кристальный залп: веер мгновенных лучей. Заряд 1 с (крылья раскрываются), затем выстрел. */
    private static class VolleyGoal extends Goal {
        private final CrystalKingEntity king;
        private int windup;
        private boolean done;

        VolleyGoal(CrystalKingEntity king) {
            this.king = king;
            this.setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
        }

        @Override
        public boolean canStart() {
            LivingEntity t = this.king.getTarget();
            if (t == null || !t.isAlive() || this.king.volleyCooldown > 0) {
                return false;
            }
            double d = this.king.squaredDistanceTo(t);
            return d >= 16.0 && d <= 24.0 * 24.0 && this.king.canSee(t);
        }

        @Override
        public boolean shouldContinue() {
            LivingEntity t = this.king.getTarget();
            return !this.done && t != null && t.isAlive();
        }

        @Override
        public void start() {
            this.windup = 20;
            this.done = false;
            this.king.setCharging(true);
            this.king.getNavigation().stop();
            this.king.playSound(SoundEvents.BLOCK_AMETHYST_CLUSTER_PLACE, 2.0f, 0.6f);
        }

        @Override
        public void tick() {
            LivingEntity t = this.king.getTarget();
            if (t == null) {
                return;
            }
            this.king.getLookControl().lookAt(t, 30.0f, 30.0f);
            if (--this.windup <= 0) {
                this.fire(t);
                this.done = true;
            }
        }

        @Override
        public void stop() {
            this.king.setCharging(false);
            this.king.volleyCooldown = this.king.isEnraged() ? 70 : 110;
        }

        private void fire(LivingEntity target) {
            if (!(this.king.getWorld() instanceof ServerWorld world)) {
                return;
            }
            boolean enraged = this.king.isEnraged();
            int count = enraged ? 9 : 5;
            float damage = enraged ? 8.0f : 6.0f;
            Vec3d from = this.king.getEyePos();
            Vec3d aim = target.getPos().add(0.0, target.getHeight() * 0.5, 0.0).subtract(from).normalize();
            double hor = Math.sqrt(aim.x * aim.x + aim.z * aim.z);
            double baseYaw = Math.atan2(aim.z, aim.x);
            Set<Entity> hit = new HashSet<>();
            this.king.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 2.0f, 0.5f);
            for (int i = 0; i < count; i++) {
                double yaw = baseYaw + (i - (count - 1) / 2.0) * 0.16;
                Vec3d dir = new Vec3d(Math.cos(yaw) * hor, aim.y, Math.sin(yaw) * hor).normalize();
                for (int step = 1; step <= 40; step++) {
                    Vec3d p = from.add(dir.multiply(step * 0.5));
                    BlockPos bp = BlockPos.ofFloored(p);
                    if (world.getBlockState(bp).isSolidBlock(world, bp)) {
                        break;
                    }
                    if (step % 2 == 0) {
                        world.spawnParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
                    }
                    Box box = new Box(p.x - 0.6, p.y - 0.6, p.z - 0.6, p.x + 0.6, p.y + 0.6, p.z + 0.6);
                    for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, box, e -> e != this.king && e.isAlive() && !(e instanceof HostileEntity))) {
                        if (hit.add(e)) {
                            e.damage(this.king.getDamageSources().mobAttack(this.king), damage);
                        }
                    }
                }
            }
        }
    }
}
