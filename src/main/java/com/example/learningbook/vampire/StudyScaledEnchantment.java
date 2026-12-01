package com.example.learningbook.vampire;

import com.example.learningbook.progress.Progress;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * База для будущих уникальных зачарований: сила эффекта берётся из уровня изучения носителя.
 * Такие зачарования выдаются только книгой (см. {@link BookRewards}).
 */
public abstract class StudyScaledEnchantment extends Enchantment {
    protected StudyScaledEnchantment(Rarity rarity, EnchantmentTarget target) {
        super(rarity, target, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    /** id изучения, уровень которого задаёт силу эффекта. */
    public abstract String studyId();

    protected int studyLevel(LivingEntity user) {
        if (user instanceof ServerPlayerEntity) {
            return Progress.level((ServerPlayerEntity)user, this.studyId());
        }
        return 0;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public boolean isTreasure() {
        return true;
    }

    @Override
    public boolean isAvailableForRandomSelection() {
        return false;
    }

    @Override
    public boolean isAvailableForEnchantedBookOffer() {
        return false;
    }
}
