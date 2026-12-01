package com.example.learningbook;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;


public class ResearchBookItem
extends Item {
    public ResearchBookItem(Item.Settings properties) {
        super(properties);
    }

    public TypedActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (level.isClient && LearningBookMod.bookScreenOpener != null) {
            LearningBookMod.bookScreenOpener.run();
        }
        return TypedActionResult.success(stack, (boolean)level.isClient);
    }
}

