package com.example.learningbook.progress;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Единый реестр изучений. Чтобы добавить изучение в любую главу, достаточно вызвать
 * {@link #register(StudyDef)} (и добавить тексты в lang). Проверки прогрессии, разблокировка
 * V главы, синхронизация с клиентом и интерфейс подхватят его автоматически.
 */
public final class StudyRegistry {
    private static final Map<String, StudyDef> ALL = new LinkedHashMap<>();

    private StudyRegistry() {
    }

    public static StudyDef register(StudyDef def) {
        if (ALL.containsKey(def.id)) {
            throw new IllegalStateException("Duplicate study id: " + def.id);
        }
        ALL.put(def.id, def);
        return def;
    }

    public static StudyDef get(String id) {
        return ALL.get(id);
    }

    public static List<StudyDef> all() {
        return new ArrayList<>(ALL.values());
    }

    public static List<StudyDef> of(Branch branch) {
        List<StudyDef> out = new ArrayList<>();
        for (StudyDef d : ALL.values()) {
            if (d.branch == branch) {
                out.add(d);
            }
        }
        return out;
    }

    public static boolean hasAny(Branch branch) {
        return !of(branch).isEmpty();
    }

    /** Регистрация встроенных изучений. Изучения «Боевых искусств», «Ритуалов» и «Механизмов» добавятся позже. */
    public static void init() {
        SacrificeStudies.register();
        // Будущее: CombatStudies.register(); RitualStudies.register(); MechanismStudies.register();
    }
}
