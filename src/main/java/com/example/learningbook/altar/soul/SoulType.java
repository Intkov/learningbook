package com.example.learningbook.altar.soul;

import net.minecraft.util.Identifier;

/** One kind of soul. Create new ones with {@link SoulTypes#register}. */
public final class SoulType {
    private final Identifier id;
    private final int color;
    private final int depositEnergy;

    SoulType(Identifier id, int color, int depositEnergy) {
        this.id = id;
        this.color = color;
        this.depositEnergy = depositEnergy;
    }

    public Identifier id() { return id; }
    /** 0xRRGGBB, used to tint the essence item, the altar orbs and the HUD. */
    public int color() { return color; }
    /** Base energy granted to the altar per soul when it is deposited (before the tier multiplier). */
    public int depositEnergy() { return depositEnergy; }
    public String translationKey() { return "soul." + id.getNamespace() + "." + id.getPath(); }
}
