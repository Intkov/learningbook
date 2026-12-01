package com.example.learningbook.altar;

import com.example.learningbook.altar.soul.SoulEssenceItem;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class AltarItems {
    private AltarItems() {}

    /** Carrier of one soul type (NBT "Soul"). Implements SoulCarrier, accepted by the altar. */
    public static final Item SOUL_ESSENCE = new SoulEssenceItem(new FabricItemSettings().maxCount(64));
    /** Dropped by crystal growths; crafting material for ritual blocks and the altar. */
    public static final Item RESONANCE_CRYSTAL = new Item(new FabricItemSettings());

    public static void register() {
        Registry.register(Registries.ITEM, AltarModule.id("soul_essence"), SOUL_ESSENCE);
        Registry.register(Registries.ITEM, AltarModule.id("resonance_crystal"), RESONANCE_CRYSTAL);
    }
}
