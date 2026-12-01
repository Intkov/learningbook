package com.example.learningbook.client;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.network.PacketByteBuf;

/** Клиентское зеркало прогресса (приходит пакетом research_sync). */
public final class ClientResearch {
    public static final int LAST = 7;
    public static int bits = 0;
    /** Условия V главы выполнены (Боевые искусства + Ритуалы пройдены полностью). */
    public static boolean vReady = false;
    /** V глава открыта (анимация проиграна, достижение выдано). */
    public static boolean vUnlocked = false;
    public static Map<String, Integer> levels = new HashMap<>();
    public static Map<String, Integer> counters = new HashMap<>();
    public static Set<String> flags = new HashSet<>();

    private ClientResearch() {
    }

    public static void reset() {
        bits = 0;
        vReady = false;
        vUnlocked = false;
        levels = new HashMap<>();
        counters = new HashMap<>();
        flags = new HashSet<>();
    }

    /** Разбор пакета (вызывать в потоке клиента). */
    public static void read(PacketByteBuf buf) {
        bits = buf.readInt();
        vReady = buf.readBoolean();
        vUnlocked = buf.readBoolean();
        Map<String, Integer> lv = new HashMap<>();
        int n = buf.readVarInt();
        for (int i = 0; i < n; ++i) {
            lv.put(buf.readString(), buf.readVarInt());
        }
        Map<String, Integer> ct = new HashMap<>();
        n = buf.readVarInt();
        for (int i = 0; i < n; ++i) {
            ct.put(buf.readString(), buf.readVarInt());
        }
        Set<String> fl = new HashSet<>();
        n = buf.readVarInt();
        for (int i = 0; i < n; ++i) {
            fl.add(buf.readString());
        }
        levels = lv;
        counters = ct;
        flags = fl;
    }

    public static boolean found() {
        return (bits & 1) != 0;
    }

    public static boolean studied(int n) {
        return n >= 1 && n <= 7 && (bits & 1 << n) != 0;
    }

    public static boolean unlocked(int n) {
        return n == 1 || n >= 2 && n <= 7 && ClientResearch.studied(n - 1);
    }

    // ---- реестр изучений ----

    public static int level(String id) {
        return levels.getOrDefault(id, 0);
    }

    public static int counter(String key) {
        return counters.getOrDefault(key, 0);
    }

    public static boolean has(String flag) {
        return flags.contains(flag);
    }
}
