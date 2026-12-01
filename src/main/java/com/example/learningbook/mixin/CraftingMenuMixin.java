package com.example.learningbook.mixin;

import com.example.learningbook.progress.RecipeGates;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(value={CraftingScreenHandler.class})
public abstract class CraftingMenuMixin {
    @Inject(method={"updateResult"}, at={@At(value="RETURN")})
    private static void learningbook$gatePedestal(ScreenHandler menu, World level, PlayerEntity player, RecipeInputInventory container, CraftingResultInventory result, CallbackInfo ci) {
        if (level.isClient || !(player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity serverPlayer = (ServerPlayerEntity)player;
        ItemStack out = result.getStack(0);
        if (!out.isEmpty() && RecipeGates.blocked(serverPlayer, out)) {
            result.setStack(0, ItemStack.EMPTY);
            menu.setPreviousTrackedSlot(0, ItemStack.EMPTY);
            serverPlayer.networkHandler.sendPacket((Packet)new ScreenHandlerSlotUpdateS2CPacket(menu.syncId, menu.nextRevision(), 0, ItemStack.EMPTY));
        }
    }
}

