package com.example.learningbook.vampire;

import com.example.learningbook.item.CrystalStaffItem;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;

/** Слабый вампиризм: при нанесении урона носитель восстанавливает немного здоровья. */
public class WeakVampirismEnchantment extends StudyScaledEnchantment {
    public WeakVampirismEnchantment() {
        super(Rarity.RARE, EnchantmentTarget.WEAPON);
    }

    @Override
    public String studyId() {
        return Vampirism.STUDY_ID;
    }

    @Override
    public int getMinPower(int level) {
        return 25;
    }

    @Override
    public int getMaxPower(int level) {
        return 50;
    }

    @Override
    public boolean isAcceptableItem(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof SwordItem || item instanceof AxeItem || item instanceof BowItem
            || item instanceof CrossbowItem || item instanceof TridentItem || item instanceof CrystalStaffItem;
    }

    @Override
    public void onTargetDamaged(LivingEntity user, Entity target, int level) {
        if (user.getWorld().isClient || !(target instanceof LivingEntity)) {
            return;
        }
        float heal = Vampirism.healFor(this.studyLevel(user));
        if (heal <= 0.0f) {
            return;
        }
        user.heal(heal);
        if (user.getWorld() instanceof ServerWorld) {
            ((ServerWorld)user.getWorld()).spawnParticles(ParticleTypes.DAMAGE_INDICATOR, user.getX(), user.getBodyY(0.6), user.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
        }
    }
}
