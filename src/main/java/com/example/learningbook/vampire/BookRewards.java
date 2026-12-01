package com.example.learningbook.vampire;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Выдача книг зачарований, получаемых за изучения. Книга работает со стандартным наковальнями Minecraft. */
public final class BookRewards {
    private BookRewards() {
    }

    public static void give(ServerPlayerEntity player, Enchantment enchantment) {
        ItemStack book = EnchantedBookItem.forEnchantment(new EnchantmentLevelEntry(enchantment, 1));
        if (!player.getInventory().insertStack(book)) {
            player.dropItem(book, false);
        }
        player.sendMessage(Text.translatable("message.learningbook.book_given"), true);
    }
}
