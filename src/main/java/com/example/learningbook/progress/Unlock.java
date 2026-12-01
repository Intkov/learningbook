package com.example.learningbook.progress;

import com.example.learningbook.LearningBookMod;
import java.util.function.Supplier;
import net.minecraft.item.Item;

/**
 * Именованные «флаги открытия» рецептов. Будущие изучения (например, в «Боевых искусствах»)
 * просто вызывают {@code Progress.grant(player, Unlock.CRYSTAL_SWORD)} в своей награде —
 * после этого верстак позволит скрафтить предмет.
 */
public enum Unlock {
    CRYSTAL_SWORD("crystal_sword", () -> LearningBookMod.CRYSTAL_SWORD),
    CRYSTAL_BOW("crystal_bow", () -> LearningBookMod.CRYSTAL_BOW),
    CRYSTAL_STAFF("crystal_staff", () -> LearningBookMod.CRYSTAL_STAFF),
    CRYSTAL_ARROW("crystal_arrow", () -> LearningBookMod.CRYSTAL_ARROW);

    public final String id;
    private final Supplier<Item> item;

    Unlock(String id, Supplier<Item> item) {
        this.id = id;
        this.item = item;
    }

    public Item item() {
        return this.item.get();
    }

    public String flag() {
        return "unlock:" + this.id;
    }

    public static Unlock byId(String id) {
        for (Unlock u : values()) {
            if (u.id.equals(id)) {
                return u;
            }
        }
        return null;
    }

    public static Unlock forItem(Item item) {
        for (Unlock u : values()) {
            if (u.item() == item) {
                return u;
            }
        }
        return null;
    }
}
