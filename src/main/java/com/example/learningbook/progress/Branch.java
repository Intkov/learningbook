package com.example.learningbook.progress;

/**
 * Ветки (главы) книги изучений. Астральная ветка использует старую систему на достижениях
 * (см. {@link com.example.learningbook.Research}), остальные ветки используют {@link StudyRegistry}.
 */
public enum Branch {
    ASTRAL("astral"),
    MECHANISMS("mechanisms"),
    RITUALS("rituals"),
    COMBAT("combat"),
    /** Секретная V глава «Искусство жертвоприношения». */
    SACRIFICE("sacrifice");

    public final String id;

    Branch(String id) {
        this.id = id;
    }

    public static Branch byId(String id) {
        for (Branch b : values()) {
            if (b.id.equals(id)) {
                return b;
            }
        }
        return null;
    }
}
