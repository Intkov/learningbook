package com.example.learningbook.altar.soul;

import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.util.Map;

/**
 * Implemented by items that hold souls and can empty them into an altar by right-clicking it.
 * {@link SoulEssenceItem} is the built-in carrier. If the base mod's soul weapon stores souls inside itself,
 * make it implement this interface and the altar will accept souls from it with no further changes.
 */
public interface SoulCarrier {
    /** Souls currently held by the stack (type id -> count). Must not be mutated by the caller. */
    Map<Identifier, Integer> getSouls(ItemStack stack);

    /** Removes up to {@code amount} souls of the type from the stack. @return the number actually removed. */
    int removeSouls(ItemStack stack, Identifier type, int amount);
}
