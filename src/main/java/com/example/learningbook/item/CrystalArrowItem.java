package com.example.learningbook.item;

import com.example.learningbook.entity.CrystalArrowEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Кристальная стрела. Класс ≠ ArrowItem.class, поэтому Бесконечность на неё не действует. */
public class CrystalArrowItem extends ArrowItem {
    public CrystalArrowItem(Settings settings) {
        super(settings);
    }

    @Override
    public PersistentProjectileEntity createArrow(World world, ItemStack stack, LivingEntity shooter) {
        return new CrystalArrowEntity(world, shooter);
    }
}
