package com.example.learningbook.altar.world;

import com.example.learningbook.altar.AltarBlocks;
import com.example.learningbook.altar.AltarConfig;
import com.mojang.serialization.Codec;
import net.minecraft.block.AmethystClusterBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/**
 * One "vegetation attempt" (the placed feature repeats it 12x per chunk). On suitable ground the attempt becomes:
 * a veinwood tree with probability {@code config.treeChance} (default 0.20), otherwise a bloom clump (45 %),
 * a crystal sprout (25 %) or a root patch (30 %). Occupied or unsuitable spots are skipped, so nothing is overwritten.
 */
public class AstralVegetationFeature extends Feature<DefaultFeatureConfig> {
    public AstralVegetationFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> ctx) {
        StructureWorldAccess w = ctx.getWorld();
        BlockPos o = ctx.getOrigin();
        Random r = ctx.getRandom();
        if (!w.getBlockState(o).isAir() || !AltarBlocks.isSoil(w.getBlockState(o.down()))) return false;

        if (r.nextDouble() < AltarConfig.get().treeChance) {
            return VeinwoodTree.generate(w, r, o);
        }
        double roll = r.nextDouble();
        if (roll < 0.45) {
            int n = 0;
            for (int i = 0; i < 4; i++) {
                BlockPos p = o.add(r.nextInt(5) - 2, 0, r.nextInt(5) - 2);
                n += tryPlace(w, p, AltarBlocks.ASTRAL_BLOOM.getDefaultState()) ? 1 : 0;
            }
            return n > 0;
        }
        if (roll < 0.70) {
            return tryPlace(w, o, AltarBlocks.CRYSTAL_CLUSTER.getDefaultState().with(AmethystClusterBlock.FACING, Direction.UP));
        }
        int n = 0;
        for (int i = 0; i < 8; i++) {
            BlockPos p = o.add(r.nextInt(7) - 3, 0, r.nextInt(7) - 3);
            n += tryPlace(w, p, AltarBlocks.ENERGY_ROOT.getDefaultState()) ? 1 : 0;
        }
        return n > 0;
    }

    private static boolean tryPlace(StructureWorldAccess w, BlockPos p, BlockState s) {
        // the surface may differ by one block within the patch: look one block down/up for air over valid ground
        for (int dy = 1; dy >= -1; dy--) {
            BlockPos q = p.up(dy);
            if (w.getBlockState(q).isAir() && AltarBlocks.isSoil(w.getBlockState(q.down())) && s.canPlaceAt(w, q)) {
                w.setBlockState(q, s, Block.NOTIFY_LISTENERS);
                return true;
            }
        }
        return false;
    }
}
