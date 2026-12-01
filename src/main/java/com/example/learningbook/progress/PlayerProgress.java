package com.example.learningbook.progress;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

/**
 * Сохраняемые данные прогресса игроков (уровни изучений, счётчики заданий, флаги открытия).
 * Хранятся в мире (как и {@link com.example.learningbook.PortalLinks}), поэтому сохраняются
 * после перезапуска игры. Достижения Minecraft по-прежнему используются там, где они нужны
 * (астральные изучения и открытие V главы).
 */
public class PlayerProgress extends PersistentState {
    public static final class Data {
        public final Map<String, Integer> levels = new HashMap<>();
        public final Map<String, Integer> counters = new HashMap<>();
        public final Set<String> flags = new HashSet<>();
    }

    private final Map<UUID, Data> players = new HashMap<>();

    public static PlayerProgress get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(PlayerProgress::load, PlayerProgress::new, "learningbook_progress");
    }

    public Data data(UUID id) {
        return this.players.computeIfAbsent(id, k -> new Data());
    }

    public static PlayerProgress load(NbtCompound tag) {
        PlayerProgress state = new PlayerProgress();
        NbtList list = tag.getList("Players", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); ++i) {
            NbtCompound t = list.getCompound(i);
            Data d = state.data(t.getUuid("Id"));
            NbtCompound levels = t.getCompound("Levels");
            for (String k : levels.getKeys()) {
                d.levels.put(k, levels.getInt(k));
            }
            NbtCompound counters = t.getCompound("Counters");
            for (String k : counters.getKeys()) {
                d.counters.put(k, counters.getInt(k));
            }
            NbtList flags = t.getList("Flags", NbtElement.STRING_TYPE);
            for (int j = 0; j < flags.size(); ++j) {
                d.flags.add(flags.getString(j));
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound tag) {
        NbtList list = new NbtList();
        for (Map.Entry<UUID, Data> e : this.players.entrySet()) {
            NbtCompound t = new NbtCompound();
            t.putUuid("Id", e.getKey());
            NbtCompound levels = new NbtCompound();
            for (Map.Entry<String, Integer> l : e.getValue().levels.entrySet()) {
                levels.putInt(l.getKey(), l.getValue());
            }
            t.put("Levels", levels);
            NbtCompound counters = new NbtCompound();
            for (Map.Entry<String, Integer> c : e.getValue().counters.entrySet()) {
                counters.putInt(c.getKey(), c.getValue());
            }
            t.put("Counters", counters);
            NbtList flags = new NbtList();
            for (String f : e.getValue().flags) {
                flags.add(NbtString.of(f));
            }
            t.put("Flags", flags);
            list.add(t);
        }
        tag.put("Players", list);
        return tag;
    }
}
