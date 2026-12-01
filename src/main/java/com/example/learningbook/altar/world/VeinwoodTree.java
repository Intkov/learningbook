package com.example.learningbook.altar.world;

import com.example.learningbook.altar.AltarBlocks;
import net.minecraft.block.AmethystClusterBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Veinwood tree generator (shared by world generation and saplings). Shape: leaning twisted trunk with L-joints,
 * root flare of horizontal logs, two side branches, flat umbrella crown with hanging tendrils and crystal growths on the trunk.
 * Safe placement: the whole plan is built in memory first; logs must fit into air / replaceable / plant blocks, otherwise
 * nothing is written. Leaves never overwrite existing blocks. Footprint is limited to +-7 blocks around the origin
 * (inside the 3x3 chunk region guaranteed to world-gen features). Origin = first air block above the ground.
 */
public final class VeinwoodTree {
    private VeinwoodTree() {}

    private static boolean free(BlockState s) {
        return s.isAir() || s.isReplaceable() || s.getBlock() instanceof PlantBlock;
    }

    public static boolean generate(StructureWorldAccess w, Random r, BlockPos base) {
        if (!AltarBlocks.isSoil(w.getBlockState(base.down()))) return false;
        int height = 7 + r.nextInt(5);
        if (base.getY() + height + 3 >= w.getTopY() || base.getY() < w.getBottomY() + 1) return false;

        BlockState logY = AltarBlocks.VEINWOOD_LOG.getDefaultState();
        Map<BlockPos, BlockState> logs = new LinkedHashMap<>(), leaves = new LinkedHashMap<>(), extras = new LinkedHashMap<>();
        List<BlockPos> trunk = new ArrayList<>();

        Direction lean = Direction.Type.HORIZONTAL.random(r);
        int cx = 0, cz = 0;
        for (int y = 0; y < height; y++) {
            BlockPos p = base.add(cx, y, cz);
            logs.put(p, logY);
            trunk.add(p);
            if (y >= 2 && y < height - 2 && r.nextInt(3) == 0) {
                Direction d = r.nextInt(4) == 0 ? Direction.Type.HORIZONTAL.random(r) : lean;
                cx += d.getOffsetX();
                cz += d.getOffsetZ();
                BlockPos q = base.add(cx, y, cz); // L-joint keeps the trunk connected
                logs.put(q, logY);
                trunk.add(q);
            }
        }
        // root flare
        for (Direction d : Direction.Type.HORIZONTAL) {
            if (r.nextInt(3) == 0) continue;
            int len = 1 + r.nextInt(2);
            for (int i = 1; i <= len; i++) {
                logs.putIfAbsent(base.offset(d, i), logY.with(PillarBlock.AXIS, d.getAxis()));
            }
        }
        BlockPos top = trunk.get(trunk.size() - 1);
        // two branches with leaf blobs
        Direction b1 = Direction.Type.HORIZONTAL.random(r);
        Direction b2 = b1.rotateYClockwise();
        for (Direction d : new Direction[]{b1, b2.getOpposite()}) {
            BlockPos o = trunk.get(Math.max(0, trunk.size() - 3 - r.nextInt(2)));
            int len = 2 + r.nextInt(2);
            for (int i = 1; i <= len; i++) logs.putIfAbsent(o.offset(d, i), logY.with(PillarBlock.AXIS, d.getAxis()));
            blob(leaves, o.offset(d, len).up(), 2);
        }
        // umbrella crown
        double[] rad = {4.0, 3.4, 2.5, 1.3};
        for (int dy = 0; dy < rad.length; dy++) {
            int ri = (int) Math.ceil(rad[dy]);
            for (int dx = -ri; dx <= ri; dx++) {
                for (int dz = -ri; dz <= ri; dz++) {
                    double d2 = dx * dx + dz * dz;
                    if (d2 > rad[dy] * rad[dy]) continue;
                    if (d2 > (rad[dy] - 1) * (rad[dy] - 1) && r.nextInt(8) == 0) continue;
                    putLeaf(leaves, top.add(dx, dy - 1, dz));
                }
            }
        }
        // hanging tendrils
        for (int i = 0; i < 9; i++) {
            double a = r.nextDouble() * Math.PI * 2, rr = 2.6 + r.nextDouble() * 1.2;
            BlockPos p = top.add((int) Math.round(Math.cos(a) * rr), -1, (int) Math.round(Math.sin(a) * rr));
            int len = 1 + r.nextInt(3);
            for (int k = 1; k <= len; k++) putLeaf(leaves, p.down(k));
        }
        // crystal growths on the trunk
        int growths = 2 + r.nextInt(3);
        for (int i = 0; i < growths && trunk.size() > 3; i++) {
            BlockPos t = trunk.get(2 + r.nextInt(trunk.size() - 3));
            Direction d = Direction.Type.HORIZONTAL.random(r);
            BlockPos n = t.offset(d);
            if (!logs.containsKey(n) && !leaves.containsKey(n)) {
                extras.put(n, AltarBlocks.CRYSTAL_CLUSTER.getDefaultState().with(AmethystClusterBlock.FACING, d));
            }
        }

        // validation: footprint + space for all logs
        for (BlockPos p : logs.keySet()) {
            if (Math.abs(p.getX() - base.getX()) > 7 || Math.abs(p.getZ() - base.getZ()) > 7) return false;
            if (p.getY() >= w.getTopY() || !free(w.getBlockState(p))) return false;
        }
        // commit
        if (w.getBlockState(base.down()).isOf(Blocks.END_STONE)) {
            w.setBlockState(base.down(), AltarBlocks.DISTORTED_EARTH.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
        logs.forEach((p, s) -> w.setBlockState(p, s, Block.NOTIFY_LISTENERS));
        BlockState leaf = AltarBlocks.VEINWOOD_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true);
        for (BlockPos p : leaves.keySet()) {
            if (Math.abs(p.getX() - base.getX()) > 7 || Math.abs(p.getZ() - base.getZ()) > 7 || p.getY() >= w.getTopY()) continue;
            if (!logs.containsKey(p) && w.getBlockState(p).isAir()) w.setBlockState(p, leaf, Block.NOTIFY_LISTENERS);
        }
        extras.forEach((p, s) -> {
            if (w.getBlockState(p).isAir()) w.setBlockState(p, s, Block.NOTIFY_LISTENERS);
        });
        return true;
    }

    private static void putLeaf(Map<BlockPos, BlockState> m, BlockPos p) {
        m.putIfAbsent(p, AltarBlocks.VEINWOOD_LEAVES.getDefaultState());
    }

    private static void blob(Map<BlockPos, BlockState> m, BlockPos c, int radius) {
        for (int dx = -radius; dx <= radius; dx++)
            for (int dy = -1; dy <= 1; dy++)
                for (int dz = -radius; dz <= radius; dz++)
                    if (dx * dx + dz * dz + dy * dy * 2 <= radius * radius + 1) putLeaf(m, c.add(dx, dy, dz));
    }
}
