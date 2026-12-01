package com.example.learningbook.altar.altar;

import com.example.learningbook.altar.AltarSounds;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Registry + atomic execution of {@link AltarRitual}s. No concrete rituals ship with this module. */
public final class AltarRituals {
    private static final Map<Identifier, AltarRitual> RITUALS = new LinkedHashMap<>();

    private AltarRituals() {}

    public enum Result { OK, UNKNOWN, TIER_TOO_LOW, NOT_ENOUGH_SOULS, NOT_ENOUGH_ENERGY, CONDITION_FAILED }

    public static void register(AltarRitual ritual) { RITUALS.put(ritual.id(), ritual); }

    public static AltarRitual get(Identifier id) { return RITUALS.get(id); }

    public static Collection<AltarRitual> all() { return Collections.unmodifiableCollection(RITUALS.values()); }

    public static Result attempt(Identifier id, SacrificeAltarBlockEntity altar, ServerPlayerEntity player) {
        AltarRitual r = RITUALS.get(id);
        if (r == null || !(altar.getWorld() instanceof net.minecraft.server.world.ServerWorld sw)) return Result.UNKNOWN;
        if (altar.getTier().ordinal() < r.minTier().ordinal()) return Result.TIER_TOO_LOW;
        if (!altar.consumeSouls(r.soulCost(), true)) return Result.NOT_ENOUGH_SOULS;
        if (altar.getEnergy() < r.energyCost()) return Result.NOT_ENOUGH_ENERGY;
        AltarContext ctx = new AltarContext(sw, altar.getPos(), altar, player);
        if (!r.canStart(ctx)) return Result.CONDITION_FAILED;
        altar.consumeSouls(r.soulCost(), false);
        altar.consumeEnergy(r.energyCost());
        r.perform(ctx);
        sw.playSound(null, altar.getPos(), AltarSounds.ALTAR_TIER_UP, SoundCategory.BLOCKS, 0.8f, 1.2f);
        return Result.OK;
    }
}
