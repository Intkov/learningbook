package com.example.learningbook.altar.altar;

import com.example.learningbook.altar.env.EnvironmentTier;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Small static facade for other systems (research chapter, rituals, advancements). */
public final class AltarApi {
    private AltarApi() {}

    public static Optional<SacrificeAltarBlockEntity> at(World world, BlockPos pos) {
        BlockEntity be = world.getBlockEntity(pos);
        return be instanceof SacrificeAltarBlockEntity a ? Optional.of(a) : Optional.empty();
    }

    /** All loaded altars within a cube of the given radius (block entities are scanned per chunk, not per block). */
    public static List<SacrificeAltarBlockEntity> near(ServerWorld world, BlockPos center, int radius) {
        List<SacrificeAltarBlockEntity> out = new ArrayList<>();
        int minCx = (center.getX() - radius) >> 4, maxCx = (center.getX() + radius) >> 4;
        int minCz = (center.getZ() - radius) >> 4, maxCz = (center.getZ() + radius) >> 4;
        for (int cx = minCx; cx <= maxCx; cx++) {
            for (int cz = minCz; cz <= maxCz; cz++) {
                if (!world.getChunkManager().isChunkLoaded(cx, cz)) continue;
                for (BlockEntity be : world.getChunk(cx, cz).getBlockEntities().values()) {
                    if (be instanceof SacrificeAltarBlockEntity a
                            && Math.abs(be.getPos().getX() - center.getX()) <= radius
                            && Math.abs(be.getPos().getY() - center.getY()) <= radius
                            && Math.abs(be.getPos().getZ() - center.getZ()) <= radius) out.add(a);
                }
            }
        }
        return out;
    }

    public static int souls(SacrificeAltarBlockEntity altar, Identifier type) { return altar.getSouls().get(type); }

    public static boolean consumeSouls(SacrificeAltarBlockEntity altar, Map<Identifier, Integer> cost) { return altar.consumeSouls(cost, false); }

    public static boolean consumeEnergy(SacrificeAltarBlockEntity altar, int amount) { return altar.consumeEnergy(amount); }

    public static EnvironmentTier tier(SacrificeAltarBlockEntity altar) { return altar.getTier(); }
}
