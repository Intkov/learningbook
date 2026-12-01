package com.example.learningbook.altar.env;

import com.example.learningbook.altar.AltarTags;
import net.minecraft.block.Block;
import net.minecraft.registry.tag.TagKey;

/** Categories scored by the environment scan. Each is capped, so variety (not a single block spam) is rewarded. */
public enum EnvCategory {
    ROCK("rock", 14),
    CRYSTAL("crystal", 12),
    FLORA("flora", 14),
    EARTH("earth", 8),
    RITUAL("ritual", 8);

    public final String key;
    public final int cap;
    /** Blocks in this tag count 1 point (extension point for the base mod's own crystals / blocks). */
    public final TagKey<Block> tag;

    EnvCategory(String key, int cap) {
        this.key = key;
        this.cap = cap;
        this.tag = AltarTags.env(key);
    }

    public String translationKey() { return "altar.learningbook.cat." + key; }
}
