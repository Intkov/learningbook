package com.example.learningbook.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;

/** Кристальный меч: урон 7 (как у незерита минус 1), скорость 1.6, искры кристалла при ударе. */
public class CrystalSwordItem extends SwordItem {
    public CrystalSwordItem(Settings settings) {
        super(CrystalToolMaterial.INSTANCE, 3, -2.4f, settings);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.getWorld() instanceof ServerWorld) {
            ((ServerWorld)target.getWorld()).spawnParticles(ParticleTypes.END_ROD, target.getX(), target.getBodyY(0.5), target.getZ(), 6, 0.25, 0.3, 0.25, 0.05);
        }
        return super.postHit(stack, target, attacker);
    }
}
