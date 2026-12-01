package com.example.learningbook.progress;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Описание одного изучения. Изучение может иметь несколько уровней; для каждого уровня заданы
 * задания (счётчики) и стоимость (предметы, которые тратятся).
 *
 * Тексты берутся из lang-файлов по ключам:
 *   study.learningbook.&lt;id&gt;.title / .desc / .done, task.learningbook.&lt;counter&gt;
 */
public final class StudyDef {
    public final String id;
    public final Branch branch;
    /** Позиция в сетке страницы (колонка, строка). */
    public final int col;
    public final int row;
    public final List<String> requires = new ArrayList<>();
    public final List<Level> levels = new ArrayList<>();
    public Supplier<Item> icon = () -> net.minecraft.item.Items.BOOK;
    public Reward reward = (player, level) -> {};
    /** Если задано — после изучения можно получить книгу этого зачарования за {@link #bookCost} пыли. */
    public Supplier<Enchantment> book = null;
    public int bookCost = 2;

    public StudyDef(String id, Branch branch, int col, int row) {
        this.id = id;
        this.branch = branch;
        this.col = col;
        this.row = row;
    }

    public StudyDef requires(String... ids) {
        for (String s : ids) {
            this.requires.add(s);
        }
        return this;
    }

    public StudyDef icon(Supplier<Item> icon) {
        this.icon = icon;
        return this;
    }

    public StudyDef reward(Reward reward) {
        this.reward = reward;
        return this;
    }

    public StudyDef book(Supplier<Enchantment> book) {
        this.book = book;
        return this;
    }

    public StudyDef level(Level level) {
        this.levels.add(level);
        return this;
    }

    public int maxLevel() {
        return Math.max(1, this.levels.size());
    }

    @FunctionalInterface
    public interface Reward {
        /** Вызывается после получения уровня {@code level} (с единицы). */
        void give(ServerPlayerEntity player, int level);
    }

    /** Задание: счётчик {@code counter} должен достичь значения {@code needed}. */
    public record Task(String counter, int needed) {
    }

    /** Стоимость: предмет и количество (тратится из инвентаря). */
    public record Cost(Supplier<Item> item, int count) {
    }

    public record Level(List<Task> tasks, List<Cost> costs) {
        public static Level of(List<Task> tasks, List<Cost> costs) {
            return new Level(tasks, costs);
        }
    }
}
