package com.example.learningbook.altar.env;

/**
 * Quality of the area around the altar. Even UNPREPARED altars work (deposit souls, hold energy, run basic rituals);
 * better tiers scale capacity, passive regeneration and the reach / speed of the world influence.
 */
public enum EnvironmentTier {
    //          capMul regen soulCap radius interval attempts changes stage depositMul
    UNPREPARED(1, 0, 0, 4, 80, 6, 1, 1, 1.00f),
    PARTIAL(2, 1, 64, 6, 60, 8, 1, 2, 1.00f),
    GOOD(4, 3, 128, 8, 50, 10, 2, 3, 1.25f),
    PERFECT(8, 6, 192, 10, 40, 14, 3, 3, 1.50f);

    /** Multiplier of config.baseEnergyCapacity. */
    public final int energyCapacityMul;
    /** Passive energy per second. */
    public final int regenPerSecond;
    /** Added to config.baseSoulCapacity (per soul type). */
    public final int soulCapacityBonus;
    public final int influenceRadius;
    /** Ticks between influence steps. */
    public final int influenceInterval;
    public final int attemptsPerStep;
    public final int maxChangesPerStep;
    /** Highest influence stage available (1 = soil/roots, 2 = + blooms/attuned earth/rock, 3 = + crystal growths). */
    public final int maxStage;
    public final float depositEnergyMul;

    EnvironmentTier(int capMul, int regen, int soulCap, int radius, int interval, int attempts, int changes, int stage, float depositMul) {
        this.energyCapacityMul = capMul;
        this.regenPerSecond = regen;
        this.soulCapacityBonus = soulCap;
        this.influenceRadius = radius;
        this.influenceInterval = interval;
        this.attemptsPerStep = attempts;
        this.maxChangesPerStep = changes;
        this.maxStage = stage;
        this.depositEnergyMul = depositMul;
    }

    public String translationKey() { return "altar.learningbook.tier." + ordinal(); }

    public static EnvironmentTier of(int ordinal) {
        EnvironmentTier[] v = values();
        return v[Math.max(0, Math.min(v.length - 1, ordinal))];
    }
}
