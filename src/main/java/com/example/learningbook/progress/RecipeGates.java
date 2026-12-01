package com.example.learningbook.progress;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.Research;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Единая проверка «можно ли скрафтить этот предмет». Используется миксином верстака
 * (и для сетки 3×3, и для сетки 2×2 в инвентаре).
 * Чтобы закрыть рецепт новым изучением — добавьте предмет в {@link Unlock} и вызовите
 * {@code Progress.grant(player, Unlock.X)} в награде изучения.
 */
public final class RecipeGates {
    private RecipeGates() {
    }

    public static boolean blocked(ServerPlayerEntity player, ItemStack result) {
        if (result.isOf(LearningBookMod.PORTAL_PEDESTAL_ITEM)) {
            return !Research.studied(player, 1);
        }
        Unlock unlock = Unlock.forItem(result.getItem());
        return unlock != null && !Progress.has(player, unlock);
    }
}
