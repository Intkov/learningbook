package com.example.learningbook.altar.world;

import com.example.learningbook.altar.AltarBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.block.AmethystClusterBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

import java.util.ArrayList;
import java.util.List;

/** Surface mound of crystal rock (1-2 radius, 2-5 high) with blue-red crystal growths on exposed faces. */
public class CrystalOutcropFeature extends Feature<DefaultFeatureConfig> {
    public CrystalOutcropFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> ctx) {
        StructureWorldAccess w = ctx.getWorld();
        BlockPos o = ctx.getOrigin();
        Random r = ctx.getRandom();
        if (!AltarBlocks.isSoil(w.getBlockState(o.down())) || !w.getBlockState(o).isAir()) return false;
        int radius = 1 + r.nextInt(2), height = 2 + r.nextInt(4);
        BlockState rock = AltarBlocks.CRYSTAL_ROCK.getDefaultState();
        List<BlockPos> placed = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > radius * radius + 1) continue;
                int h = Math.max(1, height - (int) Math.sqrt(d2) - r.nextInt(2));
                for (int y = 0; y < h; y++) {
                    BlockPos p = o.add(dx, y, dz);
                    if (!w.getBlockState(p).isAir()) break;
                    if (y == 0 && !AltarBlocks.isSoil(w.getBlockState(p.down()))) break;
                    w.setBlockState(p, rock, Block.NOTIFY_LISTENERS);
                    placed.add(p);
                }
                BlockPos g = o.add(dx, -1, dz);
                if (w.getBlockState(g).isOf(Blocks.END_STONE) && r.nextBoolean()) {
                    w.setBlockState(g, AltarBlocks.DISTORTED_EARTH.getDefaultState(), Block.NOTIFY_LISTENERS);
                }
            }
        }
        if (placed.isEmpty()) return false;
        int clusters = 0;
        for (BlockPos p : placed) {
            for (Direction d : new Direction[]{Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
                BlockPos n = p.offset(d);
                if (w.getBlockState(n).isAir() && (r.nextInt(4) == 0 || (d == Direction.UP && clusters == 0 && p.equals(placed.get(placed.size() - 1))))) {
                    w.setBlockState(n, AltarBlocks.CRYSTAL_CLUSTER.getDefaultState().with(AmethystClusterBlock.FACING, d), Block.NOTIFY_LISTENERS);
                    clusters++;
                }
            }
        }
        return true;
    }
}
