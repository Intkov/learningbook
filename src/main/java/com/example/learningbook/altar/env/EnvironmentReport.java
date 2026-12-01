package com.example.learningbook.altar.env;

/** Result of one scan: tier, total (capped) score and the capped score per {@link EnvCategory}. */
public record EnvironmentReport(EnvironmentTier tier, int score, int[] categoryScores) {
    public static final int MAX_SCORE = maxScore();

    private static int maxScore() {
        int s = 0;
        for (EnvCategory c : EnvCategory.values()) s += c.cap;
        return s;
    }
}
