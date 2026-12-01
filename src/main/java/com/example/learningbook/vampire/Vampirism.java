package com.example.learningbook.vampire;

/** Параметры зачарования «Слабый вампиризм». Сила зависит от уровня ИЗУЧЕНИЯ, а не зачарования. */
public final class Vampirism {
    public static final String STUDY_ID = "vampirism";
    public static final int MAX_LEVEL = 3;

    private Vampirism() {
    }

    /** Лечение за удар в половинках сердец: 1 ур. = 0.5 (четверть сердца), 2 = 1.0, 3 = 1.5. */
    public static float healFor(int studyLevel) {
        return 0.5f * Math.max(0, Math.min(MAX_LEVEL, studyLevel));
    }
}
