package com.example.learningbook.world;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.world.FallenStarPiece;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;


public class FallenStarStructure
extends Structure {
    public static final Codec<FallenStarStructure> CODEC = FallenStarStructure.createCodec(FallenStarStructure::new);

    public FallenStarStructure(Structure.Config settings) {
        super(settings);
    }

    protected Optional<Structure.StructurePosition> getStructurePosition(Structure.Context context) {
        int floor;
        ChunkPos chunkPos = context.chunkPos();
        int x = chunkPos.getCenterX();
        int z = chunkPos.getCenterZ();
        int surface = context.chunkGenerator().getHeightInGround(x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
        if (surface != (floor = context.chunkGenerator().getHeightInGround(x, z, Heightmap.Type.OCEAN_FLOOR_WG, context.world(), context.noiseConfig()))) {
            return Optional.empty();
        }
        BlockPos pos = new BlockPos(x, surface, z);
        int surfaceY = surface - 1;
        return Optional.of(new Structure.StructurePosition(pos, builder -> builder.addPiece((StructurePiece)new FallenStarPiece(x, surfaceY, z))));
    }

    public StructureType<?> getType() {
        return LearningBookMod.FALLEN_STAR_TYPE;
    }
}

