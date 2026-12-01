package com.example.learningbook.altar.altar;

import com.example.learningbook.altar.env.EnvironmentTier;
import net.minecraft.util.Identifier;

import java.util.Map;

/**
 * Extension point for future rituals (chapter V is implemented by another session).
 * Implement, then {@link AltarRituals#register(AltarRitual)}. The altar validates tier / souls / energy and consumes
 * them atomically before {@link #perform}; the ritual only needs to do its actual effect.
 */
public interface AltarRitual {
    Identifier id();

    /** Minimum environment quality (e.g. basic = UNPREPARED, strong = GOOD, mighty = PERFECT). */
    default EnvironmentTier minTier() { return EnvironmentTier.UNPREPARED; }

    /** Souls consumed (type id -> count). */
    default Map<Identifier, Integer> soulCost() { return Map.of(); }

    default int energyCost() { return 0; }

    /** Extra preconditions (items on the player, structure around, research...). Called before anything is consumed. */
    default boolean canStart(AltarContext ctx) { return true; }

    void perform(AltarContext ctx);
}
