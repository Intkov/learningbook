package com.example.learningbook.altar.soul;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Persistent per-type soul counters (NBT compound: "namespace:path" -> int). */
public final class SoulStorage {
    private final Map<Identifier, Integer> counts = new LinkedHashMap<>();

    public int get(Identifier type) { return counts.getOrDefault(type, 0); }

    public int total() {
        int n = 0;
        for (int v : counts.values()) n += v;
        return n;
    }

    /** @return how many souls were actually stored (limited by {@code capacityPerType}). */
    public int add(Identifier type, int amount, int capacityPerType) {
        if (amount <= 0) return 0;
        int cur = get(type);
        int accepted = Math.max(0, Math.min(amount, capacityPerType - cur));
        if (accepted > 0) counts.put(type, cur + accepted);
        return accepted;
    }

    /** @return how many souls were actually removed. */
    public int remove(Identifier type, int amount) {
        int cur = get(type);
        int removed = Math.max(0, Math.min(cur, amount));
        if (removed > 0) {
            if (cur - removed == 0) counts.remove(type); else counts.put(type, cur - removed);
        }
        return removed;
    }

    public Map<Identifier, Integer> view() { return Collections.unmodifiableMap(counts); }

    public void write(NbtCompound nbt) {
        NbtCompound c = new NbtCompound();
        counts.forEach((k, v) -> c.putInt(k.toString(), v));
        nbt.put("Souls", c);
    }

    public void read(NbtCompound nbt) {
        counts.clear();
        NbtCompound c = nbt.getCompound("Souls");
        for (String key : c.getKeys()) {
            Identifier id = Identifier.tryParse(key);
            int v = c.getInt(key);
            if (id != null && v > 0) counts.put(id, v);
        }
    }
}
