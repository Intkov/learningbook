package com.example.learningbook.item;

import com.example.learningbook.LearningBookMod;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;

/** Материал кристального меча: чуть сильнее алмаза, чинится астральной пылью. */
public enum CrystalToolMaterial implements ToolMaterial {
    INSTANCE;

    @Override
    public int getDurability() {
        return 1800;
    }

    @Override
    public float getMiningSpeedMultiplier() {
        return 8.0f;
    }

    @Override
    public float getAttackDamage() {
        return 4.0f;
    }

    @Override
    public int getMiningLevel() {
        return 3;
    }

    @Override
    public int getEnchantability() {
        return 22;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.ofItems(LearningBookMod.ASTRAL_DUST);
    }
}
