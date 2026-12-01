package com.example.learningbook.altar.world;

import com.example.learningbook.altar.AltarBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/** Irregular patch (radius 3-5) of distorted earth on exposed end stone. Runs before vegetation so plants have soil. */
public class DistortedSoilFeature extends Feature<DefaultFeatureConfig> {
    public DistortedSoilFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> ctx) {
        StructureWorldAccess w = ctx.getWorld();
        BlockPos o = ctx.getOrigin();
        Random r = ctx.getRandom();
        int radius = 3 + r.nextInt(3), changed = 0;
        BlockState soil = AltarBlocks.DISTORTED_EARTH.getDefaultState();
        BlockPos.Mutable m = new BlockPos.Mutable();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (Math.sqrt(dx * dx + dz * dz) > radius * (0.65 + 0.35 * r.nextDouble())) continue;
                for (int y = o.getY() + 2; y >= o.getY() - 3; y--) {
                    m.set(o.getX() + dx, y, o.getZ() + dz);
                    BlockState s = w.getBlockState(m);
                    if (s.isAir()) continue;
                    if (s.isOf(Blocks.END_STONE) && w.getBlockState(m.up()).isAir()) {
                        w.setBlockState(m, soil, Block.NOTIFY_LISTENERS);
                        changed++;
                    }
                    break;
                }
            }
        }
        return changed > 0;
    }
}
