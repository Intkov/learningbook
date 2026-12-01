package com.example.learningbook.progress;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.vampire.BookRewards;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.item.Item;

/**
 * Изучения V главы «Искусство жертвоприношения». Все они требуют кристального оружия
 * (боевые искусства) и ресурсов, которые падают с мобов измерения Астрал.
 */
public final class SacrificeStudies {
    private SacrificeStudies() {
    }

    private static final Supplier<Item> DUST = () -> LearningBookMod.ASTRAL_DUST;
    private static final Supplier<Item> CORE = () -> LearningBookMod.STAR_CORE_ITEM;

    private static StudyDef.Task task(String weapon, String mob, int needed) {
        return new StudyDef.Task(Kills.key(weapon, mob), needed);
    }

    private static StudyDef.Cost cost(Supplier<Item> item, int count) {
        return new StudyDef.Cost(item, count);
    }

    private static StudyDef.Level lv(StudyDef.Task task, StudyDef.Cost... costs) {
        return StudyDef.Level.of(List.of(task), List.of(costs));
    }

    static void register() {
        // 1. Кровавая клятва — кристальный меч.
        StudyRegistry.register(new StudyDef("blood_oath", Branch.SACRIFICE, 0, 0)
            .icon(() -> LearningBookMod.CRYSTAL_SWORD)
            .level(lv(task("sword", "astral_stalker", 5), cost(DUST, 4))));

        // 2. Звёздная охота — кристальный лук.
        StudyRegistry.register(new StudyDef("star_hunt", Branch.SACRIFICE, 1, 0)
            .requires("blood_oath")
            .icon(() -> LearningBookMod.CRYSTAL_BOW)
            .level(lv(task("bow", "astral_archer", 6), cost(DUST, 6))));

        // 3. Хрустальный полёт — кристальные стрелы.
        StudyRegistry.register(new StudyDef("crystal_flight", Branch.SACRIFICE, 2, 0)
            .requires("star_hunt")
            .icon(() -> LearningBookMod.CRYSTAL_ARROW)
            .level(lv(task("arrow", "any", 8), cost(DUST, 8))));

        // 4. Обряд посоха — кристальный посох.
        StudyRegistry.register(new StudyDef("staff_rite", Branch.SACRIFICE, 3, 0)
            .requires("crystal_flight")
            .icon(() -> LearningBookMod.CRYSTAL_STAFF)
            .level(lv(task("staff", "any", 10), cost(DUST, 8))));

        // 5. Жатва звёзд (3 ур.) — больше астральной пыли с мобов Астрала.
        StudyRegistry.register(new StudyDef("harvest", Branch.SACRIFICE, 0, 1)
            .requires("blood_oath")
            .icon(() -> LearningBookMod.ASTRAL_DUST)
            .level(lv(task("any", "astral_stalker", 15), cost(DUST, 8)))
            .level(lv(task("any", "astral_stalker", 30), cost(DUST, 16)))
            .level(lv(task("any", "astral_stalker", 50), cost(DUST, 24))));

        // 6. Редкая добыча (3 ур.) — выше шанс звёздного ядра с мобов Астрала.
        StudyRegistry.register(new StudyDef("fortune", Branch.SACRIFICE, 1, 1)
            .requires("star_hunt")
            .icon(() -> LearningBookMod.STAR_CORE_ITEM)
            .level(lv(task("any", "astral_archer", 10), cost(DUST, 8), cost(CORE, 1)))
            .level(lv(task("any", "astral_archer", 20), cost(DUST, 12), cost(CORE, 2)))
            .level(lv(task("any", "astral_archer", 35), cost(DUST, 16), cost(CORE, 3))));

        // 7. Кровавый пир (2 ур.) — бонусы за убийство мобов Астрала.
        StudyRegistry.register(new StudyDef("bloodlust", Branch.SACRIFICE, 2, 1)
            .requires("vampirism")
            .icon(() -> LearningBookMod.CRYSTAL_STAFF)
            .level(lv(task("any", "any", 60), cost(CORE, 2)))
            .level(lv(task("any", "any", 120), cost(CORE, 4))));

        // 8. Слабый вампиризм (3 ур.) — зачарование-книга; сила растёт с уровнем изучения.
        StudyRegistry.register(new StudyDef("vampirism", Branch.SACRIFICE, 3, 1)
            .requires("staff_rite")
            .icon(() -> net.minecraft.item.Items.ENCHANTED_BOOK)
            .book(() -> LearningBookMod.WEAK_VAMPIRISM)
            .reward((player, level) -> {
                if (level == 1) {
                    BookRewards.give(player, LearningBookMod.WEAK_VAMPIRISM);
                }
            })
            .level(lv(task("sword", "any", 20), cost(DUST, 12)))
            .level(lv(task("sword", "any", 40), cost(DUST, 24)))
            .level(lv(task("sword", "any", 80), cost(DUST, 36))));
    }
}
