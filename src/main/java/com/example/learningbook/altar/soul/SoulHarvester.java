package com.example.learningbook.altar.soul;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Optional interface for the soul-extracting weapon. Either implement it on the item class, or just add the item
 * to the item tag {@code learningbook:soul_harvesters} (no code needed). Implementing it additionally lets the weapon
 * scale the chance and react to a successful harvest.
 */
public interface SoulHarvester {
    /** Multiplier applied to the per-entity soul chance (1.0 = unchanged). */
    default float soulChanceMultiplier(ItemStack tool) { return 1.0f; }

    default boolean canHarvest(ItemStack tool, LivingEntity victim) { return true; }

    default void onSoulsHarvested(ItemStack tool, ServerPlayerEntity player, LivingEntity victim, SoulType type, int amount) {}
}
