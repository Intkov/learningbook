package com.example.learningbook.entity;

import com.example.learningbook.LearningBookMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;

/**
 * Снаряд кристальной стрелы: +1.5 урона, пробивает одну цель, подсвечивает и замедляет поражённого.
 * Создаётся только {@link com.example.learningbook.item.CrystalArrowItem}, т.е. только кристальным луком.
 */
public class CrystalArrowEntity extends ArrowEntity {
    public CrystalArrowEntity(EntityType<? extends CrystalArrowEntity> type, World world) {
        super(type, world);
    }

    public CrystalArrowEntity(World world, LivingEntity owner) {
        this(LearningBookMod.CRYSTAL_ARROW_ENTITY, world);
        this.setPosition(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
        this.setOwner(owner);
        this.setDamage(this.getDamage() + 1.5);
        this.setPierceLevel((byte)1);
    }

    @Override
    protected void onEntityHit(EntityHitResult hit) {
        super.onEntityHit(hit);
        if (this.getWorld() instanceof ServerWorld && hit.getEntity() instanceof LivingEntity) {
            LivingEntity target = (LivingEntity)hit.getEntity();
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 160, 0), this.getEffectCause());
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1), this.getEffectCause());
            ((ServerWorld)this.getWorld()).spawnParticles(ParticleTypes.END_ROD, target.getX(), target.getBodyY(0.5), target.getZ(), 10, 0.3, 0.3, 0.3, 0.08);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient && !this.inGround) {
            this.getWorld().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected ItemStack asItemStack() {
        return new ItemStack(LearningBookMod.CRYSTAL_ARROW);
    }
}
