package com.example.learningbook;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;


public final class AstralPortals {
    private AstralPortals() {
    }

    public static void build(World level, BlockPos tip, Direction.Axis axis) {
        BlockState portal = (BlockState)LearningBookMod.ASTRAL_PORTAL.getDefaultState().with(AstralPortalBlock.AXIS, axis);
        BlockState frame = LearningBookMod.METEORITE.getDefaultState();
        BlockState frameTip = LearningBookMod.STAR_CORE.getDefaultState();
        for (int dy = -1; dy <= 7; ++dy) {
            for (int l = -4; l <= 4; ++l) {
                BlockPos p;
                int dist = Math.abs(l) + Math.abs(dy - 3);
                BlockPos bp = p = axis == Direction.Axis.X ? tip.add(l, dy, 0) : tip.add(0, dy, l);
                if (dist <= 3) {
                    level.setBlockState(p, portal, 3);
                    continue;
                }
                if (dist != 4) continue;
                boolean corner = Math.abs(l) == 4 || dy == -1 || dy == 7;
                level.setBlockState(p, corner ? frameTip : frame, 3);
            }
        }
    }

    public static boolean exists(World level, BlockPos tip) {
        return level.getBlockState(tip).isOf(LearningBookMod.ASTRAL_PORTAL);
    }
}

