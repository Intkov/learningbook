package com.example.learningbook.altar.soul;

import com.example.learningbook.altar.AltarModule;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Extensible registry of soul types. The four built-in types are registered in {@code AltarModule.init()};
 * other mods / the integrating session may call {@link #register} during their own init to add more.
 * Counts in altars are stored by identifier string, so a type that disappears later does not delete saved souls.
 */
public final class SoulTypes {
    private static final Map<Identifier, SoulType> TYPES = new LinkedHashMap<>();

    public static SoulType EMBER, FURY, VEIL, TITAN;
    private static SoulType unknown;

    private SoulTypes() {}

    public static synchronized SoulType register(Identifier id, int color, int depositEnergy) {
        SoulType t = new SoulType(id, color, depositEnergy);
        TYPES.put(id, t);
        return t;
    }

    public static void registerBuiltins() {
        EMBER = register(AltarModule.id("ember"), 0xA8C8FF, 4);   // weak: animals, ambient, aquatic
        FURY = register(AltarModule.id("fury"), 0xFF4A6E, 10);    // hostile mobs
        VEIL = register(AltarModule.id("veil"), 0xB070FF, 30);    // elite / rare mobs
        TITAN = register(AltarModule.id("titan"), 0xFFE0F0, 150); // bosses
        unknown = new SoulType(AltarModule.id("unknown"), 0x888899, 1);
    }

    public static SoulType get(Identifier id) { return TYPES.get(id); }

    /** Never null: unknown / removed ids map to a neutral placeholder type. */
    public static SoulType getOrUnknown(Identifier id) {
        SoulType t = TYPES.get(id);
        return t != null ? t : unknown;
    }

    public static Collection<SoulType> all() { return Collections.unmodifiableCollection(TYPES.values()); }
}
