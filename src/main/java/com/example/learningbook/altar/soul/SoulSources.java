package com.example.learningbook.altar.soul;

import com.example.learningbook.altar.AltarConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Which mob gives which soul with which chance. Defaults are below; config/learningbook_altar.json
 * ("soulSources", "excludedEntities") overrides them per entity id. Never guaranteed: all chances are &lt; 1.
 */
public final class SoulSources {
    private SoulSources() {}

    public record Entry(Identifier soul, double chance, int amount) {}

    private static final Map<Identifier, Entry> DEFAULTS = new HashMap<>();

    private static void def(String entity, Identifier soul, double chance, int amount) {
        DEFAULTS.put(new Identifier(entity), new Entry(soul, chance, amount));
    }

    public static void init() {
        Identifier veil = SoulTypes.VEIL.id(), titan = SoulTypes.TITAN.id();
        // bosses: valuable but still not guaranteed
        def("minecraft:wither", titan, 0.75, 2);
        def("minecraft:ender_dragon", titan, 0.75, 3);
        def("minecraft:warden", titan, 0.70, 2);
        def("minecraft:elder_guardian", titan, 0.60, 1);
        // elites / rare mobs
        def("minecraft:wither_skeleton", veil, 0.12, 1);
        def("minecraft:enderman", veil, 0.14, 1);
        def("minecraft:blaze", veil, 0.12, 1);
        def("minecraft:witch", veil, 0.12, 1);
        def("minecraft:evoker", veil, 0.25, 1);
        def("minecraft:vindicator", veil, 0.15, 1);
        def("minecraft:ravager", veil, 0.30, 1);
        def("minecraft:piglin_brute", veil, 0.20, 1);
        def("minecraft:shulker", veil, 0.15, 1);
        def("minecraft:guardian", veil, 0.10, 1);
        def("minecraft:hoglin", veil, 0.10, 1);
        def("minecraft:zoglin", veil, 0.10, 1);
        def("minecraft:phantom", veil, 0.10, 1);
        def("minecraft:vex", veil, 0.10, 1);
    }

    /** @return the soul entry for this victim or null if it never yields souls. */
    public static Entry lookup(LivingEntity victim) {
        Identifier id = Registries.ENTITY_TYPE.getId(victim.getType());
        AltarConfig cfg = AltarConfig.get();
        if (cfg.excludedEntities.contains(id.toString())) return null;
        AltarConfig.SourceOverride o = cfg.soulSources.get(id.toString());
        if (o != null) {
            Identifier soul = Identifier.tryParse(o.soul);
            return soul == null ? null : new Entry(soul, o.chance, Math.max(1, o.amount));
        }
        Entry e = DEFAULTS.get(id);
        if (e != null) return e;
        if (victim.isBaby()) return null; // no cheap farming of baby animals
        SpawnGroup g = victim.getType().getSpawnGroup();
        return switch (g) {
            case MONSTER -> new Entry(SoulTypes.FURY.id(), 0.15, 1);
            case CREATURE, AMBIENT, WATER_CREATURE, WATER_AMBIENT, UNDERGROUND_WATER_CREATURE, AXOLOTLS ->
                    new Entry(SoulTypes.EMBER.id(), 0.10, 1);
            default -> null;
        };
    }
}
