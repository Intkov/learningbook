package com.example.learningbook.altar.influence;

import com.example.learningbook.altar.AltarBlocks;
import com.example.learningbook.altar.AltarConfig;
import com.example.learningbook.altar.AltarParticles;
import com.example.learningbook.altar.AltarTags;
import com.example.learningbook.altar.altar.SacrificeAltarBlockEntity;
import com.example.learningbook.altar.env.EnvironmentTier;
import net.minecraft.block.AmethystClusterBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

/**
 * Gradual, bounded transformation of the terrain around an altar. Safety rules (all enforced here):
 * <ul>
 *   <li>only whitelisted ground is ever replaced: blocks in tag {@code learningbook:altar_influence_ground}
 *       (default end_stone) and the module's own blocks. No block entities, no player structures, no meteorite/portal blocks;</li>
 *   <li>a target needs open air above it (covered / enclosed blocks are never touched);</li>
 *   <li>radius &le; min(tier radius, config.maxInfluenceRadius &le; 24), at most 1-3 changes per step, 40-80 ticks apart;</li>
 *   <li>lifetime cap per altar (config.maxConvertedPerAltar), stored in the altar, survives restarts;</li>
 *   <li>costs energy per change; never loads chunks; each step reads at most ~14 columns of 9 blocks.</li>
 * </ul>
 * Stage 1 (&lt;40 changes): distorted earth + energy roots. Stage 2 (&lt;160): + blooms, attuned earth/rock.
 * Stage 3: + crystal growths. Higher stages additionally need a higher environment tier.
 */
public final class WorldInfluence {
    private WorldInfluence() {}

    public static int stageFor(int converted) {
        return converted < 40 ? 1 : converted < 160 ? 2 : 3;
    }

    /** @return number of blocks changed. */
    public static int step(ServerWorld world, BlockPos altar, SacrificeAltarBlockEntity be, EnvironmentTier tier) {
        AltarConfig cfg = AltarConfig.get();
        int stage = Math.min(tier.maxStage, stageFor(be.getConverted()));
        int radius = Math.min(cfg.maxInfluenceRadius, tier.influenceRadius);
        Random rng = world.random;
        int changes = 0;
        for (int i = 0; i < tier.attemptsPerStep && changes < tier.maxChangesPerStep; i++) {
            if (!be.hasEnergy(cfg.influenceEnergyCost) || be.isInfluenceSaturated()) break;
            double ang = rng.nextDouble() * Math.PI * 2, dist = Math.sqrt(rng.nextDouble()) * radius;
            int x = altar.getX() + (int) Math.round(Math.cos(ang) * dist);
            int z = altar.getZ() + (int) Math.round(Math.sin(ang) * dist);
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
            BlockPos ground = findSurface(world, x, z, altar.getY());
            if (ground == null || ground.equals(altar.down())) continue;
            if (tryChange(world, ground, stage, rng)) {
                be.consumeEnergy(cfg.influenceEnergyCost);
                be.addConverted(1);
                changes++;
            }
        }
        return changes;
    }

    private static BlockPos findSurface(ServerWorld world, int x, int z, int baseY) {
        BlockPos.Mutable m = new BlockPos.Mutable();
        for (int y = baseY + 4; y >= baseY - 4; y--) {
            m.set(x, y, z);
            BlockState s = world.getBlockState(m);
            if (s.isAir() || !s.getFluidState().isEmpty() || s.getCollisionShape(world, m).isEmpty()) continue;
            return world.getBlockState(m.up()).isAir() ? m.toImmutable() : null;
        }
        return null;
    }

    private static boolean tryChange(ServerWorld world, BlockPos g, int stage, Random rng) {
        BlockState ground = world.getBlockState(g);
        if (ground.hasBlockEntity() || ground.getHardness(world, g) < 0) return false;
        Block b = ground.getBlock();
        double r = rng.nextDouble();

        if (b == AltarBlocks.DISTORTED_EARTH) {
            if (r < 0.50) return placeRoot(world, g);
            if (stage >= 2 && r < 0.75) return placeBloom(world, g);
            if (stage >= 2) return set(world, g, AltarBlocks.ATTUNED_EARTH.getDefaultState());
            return placeRoot(world, g);
        }
        if (b == AltarBlocks.ATTUNED_EARTH) {
            if (stage >= 2 && r < 0.40) return placeBloom(world, g);
            if (r < 0.75) return placeRoot(world, g);
            return false;
        }
        if (b == AltarBlocks.CRYSTAL_ROCK) {
            if (stage >= 2 && r < 0.60) return set(world, g, AltarBlocks.ATTUNED_CRYSTAL_ROCK.getDefaultState());
            return stage >= 3 && placeCluster(world, g, rng);
        }
        if (b == AltarBlocks.ATTUNED_CRYSTAL_ROCK) {
            return stage >= 3 && r < 0.6 && placeCluster(world, g, rng);
        }
        if (ground.isIn(AltarTags.INFLUENCE_GROUND)) {
            return set(world, g, AltarBlocks.DISTORTED_EARTH.getDefaultState());
        }
        return false;
    }

    private static boolean set(ServerWorld world, BlockPos pos, BlockState state) {
        world.setBlockState(pos, state, Block.NOTIFY_ALL);
        world.spawnParticles(AltarParticles.BLOOD_MOTE, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 4, 0.3, 0.1, 0.3, 0.01);
        return true;
    }

    private static boolean placeRoot(ServerWorld world, BlockPos ground) {
        BlockPos p = ground.up();
        BlockState s = AltarBlocks.ENERGY_ROOT.getDefaultState();
        return world.getBlockState(p).isAir() && s.canPlaceAt(world, p) && set(world, p, s);
    }

    private static boolean placeBloom(ServerWorld world, BlockPos ground) {
        BlockPos p = ground.up();
        BlockState s = AltarBlocks.ASTRAL_BLOOM.getDefaultState();
        return world.getBlockState(p).isAir() && s.canPlaceAt(world, p) && set(world, p, s);
    }

    private static boolean placeCluster(ServerWorld world, BlockPos ground, Random rng) {
        Direction[] dirs = {Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        int start = rng.nextInt(dirs.length);
        for (int i = 0; i < dirs.length; i++) {
            Direction d = dirs[(start + i) % dirs.length];
            BlockPos p = ground.offset(d);
            if (!world.getBlockState(p).isAir()) continue;
            boolean crowded = false;
            for (Direction n : Direction.values()) {
                if (world.getBlockState(p.offset(n)).isOf(AltarBlocks.CRYSTAL_CLUSTER)) { crowded = true; break; }
            }
            BlockState s = AltarBlocks.CRYSTAL_CLUSTER.getDefaultState().with(AmethystClusterBlock.FACING, d);
            if (!crowded && s.canPlaceAt(world, p)) return set(world, p, s);
        }
        return false;
    }
}
