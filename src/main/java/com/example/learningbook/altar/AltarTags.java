package com.example.learningbook.altar;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

/** Tags that let the integrating session plug existing crystals / blocks / weapons into the altar without code changes. */
public final class AltarTags {
    private AltarTags() {}

    /** Natural ground that the altar influence may turn into distorted earth (default: end_stone). */
    public static final TagKey<Block> INFLUENCE_GROUND = TagKey.of(RegistryKeys.BLOCK, AltarModule.id("altar_influence_ground"));
    /** Items that can harvest souls from killed mobs (the base mod's soul weapon goes here). */
    public static final TagKey<Item> SOUL_HARVESTERS = TagKey.of(RegistryKeys.ITEM, AltarModule.id("soul_harvesters"));

    public static TagKey<Block> env(String category) {
        return TagKey.of(RegistryKeys.BLOCK, AltarModule.id("altar_env/" + category));
    }
}
