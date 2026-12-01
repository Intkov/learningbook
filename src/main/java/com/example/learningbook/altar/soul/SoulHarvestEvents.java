package com.example.learningbook.altar.soul;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

public final class SoulHarvestEvents {
    private SoulHarvestEvents() {}

    public record Result(SoulType type, int amount) {}

    @FunctionalInterface
    public interface Modify {
        /** Return the (possibly changed) result, or {@code null} to cancel the harvest. */
        Result modify(ServerPlayerEntity player, LivingEntity victim, ItemStack tool, Result result);
    }

    /** Fired after the chance roll succeeded, before the essence is given. Use it to change type/amount or cancel. */
    public static final Event<Modify> MODIFY = EventFactory.createArrayBacked(Modify.class, listeners -> (p, v, t, r) -> {
        for (Modify l : listeners) {
            r = l.modify(p, v, t, r);
            if (r == null) return null;
        }
        return r;
    });
}
