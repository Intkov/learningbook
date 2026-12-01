package com.example.learningbook.altar.env;

import com.example.learningbook.altar.AltarBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Scans a compact 11 x 7 x 11 volume (radius 5, from 2 below to 4 above the altar). ~850 block reads, server only,
 * run every {@code scanIntervalTicks} (default 40) and never loads chunks. A small, well built platform is enough
 * for GOOD; PERFECT needs variety (>= 4 categories) and a score of 40+.
 */
public final class EnvironmentScanner {
    public static final int RADIUS = 5, DOWN = 2, UP = 4;
    public static final int PARTIAL_SCORE = 6, GOOD_SCORE = 20, PERFECT_SCORE = 40;
    private static final int ACTIVE_CATEGORY_POINTS = 3;

    private EnvironmentScanner() {}

    public static EnvironmentReport scan(World world, BlockPos center) {
        EnvCategory[] cats = EnvCategory.values();
        int[] pts = new int[cats.length];
        BlockPos.Mutable m = new BlockPos.Mutable();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                int x = center.getX() + dx, z = center.getZ() + dz;
                if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
                for (int dy = -DOWN; dy <= UP; dy++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    m.set(x, center.getY() + dy, z);
                    BlockState s = world.getBlockState(m);
                    if (s.isAir()) continue;
                    AltarBlocks.EnvWeight w = AltarBlocks.weightOf(s);
                    if (w != null) pts[w.category().ordinal()] += w.points();
                }
            }
        }
        int total = 0, active = 0;
        int[] capped = new int[cats.length];
        for (EnvCategory c : cats) {
            int v = Math.min(pts[c.ordinal()], c.cap);
            capped[c.ordinal()] = v;
            total += v;
            if (v >= ACTIVE_CATEGORY_POINTS) active++;
        }
        EnvironmentTier tier = EnvironmentTier.UNPREPARED;
        if (total >= PERFECT_SCORE && active >= 4) tier = EnvironmentTier.PERFECT;
        else if (total >= GOOD_SCORE && active >= 3) tier = EnvironmentTier.GOOD;
        else if (total >= PARTIAL_SCORE) tier = EnvironmentTier.PARTIAL;
        return new EnvironmentReport(tier, total, capped);
    }
}
