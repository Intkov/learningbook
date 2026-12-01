package com.example.learningbook;

import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;


public final class AstralRealm {
    private AstralRealm() {
    }

    public static void ensureArrival(ServerWorld astral) {
        if (AstralPortals.exists((World)astral, PortalTravel.RETURN_TIP)) {
            return;
        }
        BlockPos c = PortalTravel.ARRIVAL;
        for (int x = -5; x <= 5; ++x) {
            for (int z = -5; z <= 5; ++z) {
                boolean edge = Math.max(Math.abs(x), Math.abs(z)) == 5;
                astral.setBlockState(c.add(x, -1, z), (edge ? LearningBookMod.STAR_CORE : LearningBookMod.METEORITE).getDefaultState(), 3);
                for (int y = 0; y <= 8; ++y) {
                    astral.setBlockState(c.add(x, y, z), Blocks.AIR.getDefaultState(), 2);
                }
            }
        }
        AstralPortals.build((World)astral, PortalTravel.RETURN_TIP, Direction.Axis.X);
    }
}

