package com.example.learningbook.progress;

import com.example.learningbook.Research;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

/** Серверный фасад над {@link PlayerProgress}: уровни изучений, счётчики, флаги открытия, изучение. */
public final class Progress {
    private Progress() {
    }

    private static PlayerProgress.Data data(ServerPlayerEntity player) {
        return PlayerProgress.get(player.getServer()).data(player.getUuid());
    }

    private static void dirty(ServerPlayerEntity player) {
        PlayerProgress.get(player.getServer()).markDirty();
    }

    // ------------------------------------------------------------ уровни

    public static int level(ServerPlayerEntity player, String studyId) {
        return data(player).levels.getOrDefault(studyId, 0);
    }

    public static boolean studied(ServerPlayerEntity player, String studyId) {
        return level(player, studyId) >= 1;
    }

    public static boolean complete(ServerPlayerEntity player, String studyId) {
        StudyDef def = StudyRegistry.get(studyId);
        return def != null && level(player, studyId) >= def.maxLevel();
    }

    /**
     * Ветка завершена, когда в ней есть изучения и все они пройдены на максимальный уровень.
     * Пустая ветка НЕ считается завершённой — иначе V глава открылась бы раньше времени.
     */
    public static boolean branchComplete(ServerPlayerEntity player, Branch branch) {
        java.util.List<StudyDef> defs = StudyRegistry.of(branch);
        if (defs.isEmpty()) {
            return false;
        }
        for (StudyDef d : defs) {
            if (!complete(player, d.id)) {
                return false;
            }
        }
        return true;
    }

    public static boolean prerequisitesMet(ServerPlayerEntity player, StudyDef def) {
        for (String r : def.requires) {
            if (!studied(player, r)) {
                return false;
            }
        }
        return true;
    }

    public static void setLevel(ServerPlayerEntity player, String studyId, int level) {
        data(player).levels.put(studyId, level);
        dirty(player);
    }

    // ------------------------------------------------------------ счётчики

    public static int counter(ServerPlayerEntity player, String key) {
        return data(player).counters.getOrDefault(key, 0);
    }

    public static void addCounter(ServerPlayerEntity player, String key, int amount) {
        data(player).counters.merge(key, amount, Integer::sum);
        dirty(player);
    }

    // ------------------------------------------------------------ флаги / открытия рецептов

    public static boolean hasFlag(ServerPlayerEntity player, String flag) {
        return data(player).flags.contains(flag);
    }

    public static void addFlag(ServerPlayerEntity player, String flag) {
        if (data(player).flags.add(flag)) {
            dirty(player);
        }
    }

    public static void removeFlag(ServerPlayerEntity player, String flag) {
        if (data(player).flags.remove(flag)) {
            dirty(player);
        }
    }

    public static boolean has(ServerPlayerEntity player, Unlock unlock) {
        return hasFlag(player, unlock.flag());
    }

    /** Открывает рецепт. Будущие изучения вызывают это в своей награде. */
    public static void grant(ServerPlayerEntity player, Unlock unlock) {
        addFlag(player, unlock.flag());
        Research.sync(player);
    }

    // ------------------------------------------------------------ изучение

    public static int countItem(ServerPlayerEntity player, Item item) {
        PlayerInventory inv = player.getInventory();
        int n = 0;
        for (int i = 0; i < inv.size(); ++i) {
            ItemStack st = inv.getStack(i);
            if (st.isOf(item)) {
                n += st.getCount();
            }
        }
        return n;
    }

    private static void consume(ServerPlayerEntity player, Item item, int count) {
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < inv.size() && count > 0; ++i) {
            ItemStack st = inv.getStack(i);
            if (st.isOf(item)) {
                int take = Math.min(count, st.getCount());
                st.decrement(take);
                count -= take;
            }
        }
        inv.markDirty();
        player.currentScreenHandler.sendContentUpdates();
    }

    /** Попытка изучить следующий уровень. Все условия проверяются на сервере. */
    public static void tryStudy(ServerPlayerEntity player, String studyId) {
        StudyDef def = StudyRegistry.get(studyId);
        if (def == null || def.levels.isEmpty()) {
            return;
        }
        if (def.branch == Branch.SACRIFICE && !VChapter.unlocked(player)) {
            return;
        }
        int level = level(player, studyId);
        if (level >= def.maxLevel() || !prerequisitesMet(player, def)) {
            return;
        }
        StudyDef.Level lv = def.levels.get(level);
        for (StudyDef.Task t : lv.tasks()) {
            if (counter(player, t.counter()) < t.needed()) {
                player.sendMessage(Text.translatable("message.learningbook.study_tasks"), true);
                return;
            }
        }
        for (StudyDef.Cost c : lv.costs()) {
            if (countItem(player, c.item().get()) < c.count()) {
                player.sendMessage(Text.translatable("message.learningbook.study_cost"), true);
                return;
            }
        }
        for (StudyDef.Cost c : lv.costs()) {
            consume(player, c.item().get(), c.count());
        }
        setLevel(player, studyId, level + 1);
        def.reward.give(player, level + 1);
        player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.0f);
        Research.sync(player);
    }

    // ------------------------------------------------------------ синхронизация

    /** Дополнительная часть пакета синхронизации (после старого поля bits). */
    public static void write(ServerPlayerEntity player, PacketByteBuf buf) {
        buf.writeBoolean(VChapter.ready(player));
        buf.writeBoolean(VChapter.unlocked(player));
        PlayerProgress.Data d = data(player);
        buf.writeVarInt(d.levels.size());
        d.levels.forEach((k, v) -> {
            buf.writeString(k);
            buf.writeVarInt(v);
        });
        buf.writeVarInt(d.counters.size());
        d.counters.forEach((k, v) -> {
            buf.writeString(k);
            buf.writeVarInt(v);
        });
        buf.writeVarInt(d.flags.size());
        for (String f : d.flags) {
            buf.writeString(f);
        }
    }
}
