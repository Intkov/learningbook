package com.example.learningbook.world;

import com.example.learningbook.LearningBookMod;
import java.util.ArrayList;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.state.property.Property;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;


public class FallenStarPiece
extends StructurePiece {
    private static final int RADIUS_BOX = 10;
    private final int cx;
    private final int surfaceY;
    private final int cz;

    public FallenStarPiece(int cx, int surfaceY, int cz) {
        super(LearningBookMod.FALLEN_STAR_PIECE, 0, new BlockBox(cx - 10, surfaceY - 9, cz - 10, cx + 10, surfaceY + 9, cz + 10));
        this.cx = cx;
        this.surfaceY = surfaceY;
        this.cz = cz;
    }

    public FallenStarPiece(StructureContext context, NbtCompound tag) {
        super(LearningBookMod.FALLEN_STAR_PIECE, tag);
        this.cx = tag.getInt("CX");
        this.surfaceY = tag.getInt("SY");
        this.cz = tag.getInt("CZ");
    }

    protected void writeNbt(StructureContext context, NbtCompound tag) {
        tag.putInt("CX", this.cx);
        tag.putInt("SY", this.surfaceY);
        tag.putInt("CZ", this.cz);
    }

    private static int hash(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 1274126177;
        h = (h ^ h >>> 13) * 1103515245;
        return h ^ h >>> 16;
    }

    private static float noise01(int x, int y, int z) {
        return (float)(FallenStarPiece.hash(x, y, z) & 0xFFFF) / 65535.0f;
    }

    public void generate(StructureWorldAccess level, StructureAccessor structureManager, ChunkGenerator generator, Random random, BlockBox box, ChunkPos chunkPos, BlockPos pivot) {
        int centerY = this.surfaceY + 1;
        BlockState air = Blocks.AIR.getDefaultState();
        BlockState shell = LearningBookMod.METEORITE.getDefaultState();
        BlockState core = LearningBookMod.STAR_CORE.getDefaultState();
        int x0 = Math.max(box.getMinX(), this.boundingBox.getMinX());
        int x1 = Math.min(box.getMaxX(), this.boundingBox.getMaxX());
        int z0 = Math.max(box.getMinZ(), this.boundingBox.getMinZ());
        int z1 = Math.min(box.getMaxZ(), this.boundingBox.getMaxZ());
        int y0 = Math.max(box.getMinY(), this.boundingBox.getMinY());
        int y1 = Math.min(box.getMaxY(), this.boundingBox.getMaxY());
        for (int x = x0; x <= x1; ++x) {
            for (int z = z0; z <= z1; ++z) {
                float n;
                int dx = x - this.cx;
                int dz = z - this.cz;
                double hd = Math.sqrt(dx * dx + dz * dz);
                if (hd <= 9.5) {
                    boolean groundLike;
                    int top = level.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z) - 1;
                    for (int y = top + 1; y <= top + 3; ++y) {
                        BlockPos p = new BlockPos(x, y, z);
                        BlockState s = level.getBlockState(p);
                        if (s.isAir() || !s.isReplaceable() || !s.getFluidState().isEmpty()) continue;
                        level.setBlockState(p, air, 2);
                    }
                    BlockPos topPos = new BlockPos(x, top, z);
                    BlockState topState = level.getBlockState(topPos);
                    boolean bl = groundLike = topState.isIn(BlockTags.DIRT) || topState.isIn(BlockTags.SAND) || topState.isOf(Blocks.GRAVEL) || topState.isIn(BlockTags.BASE_STONE_OVERWORLD);
                    if (groundLike && hd >= 3.0 && (double)FallenStarPiece.noise01(x, 0, z) < 1.0 - hd / 10.5) {
                        n = FallenStarPiece.noise01(x, 1, z);
                        BlockState scorch = n < 0.5f ? Blocks.COARSE_DIRT.getDefaultState() : (n < 0.8f ? Blocks.BLACKSTONE.getDefaultState() : Blocks.GRAVEL.getDefaultState());
                        level.setBlockState(topPos, scorch, 2);
                    }
                }
                for (int y = y0; y <= y1; ++y) {
                    boolean tunnel;
                    int dy = y - centerY;
                    double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    n = FallenStarPiece.noise01(x >> 1, y >> 1, z >> 1) * 2.0f - 1.0f;
                    double outer = 5.3 + 0.9 * (double)n;
                    boolean bl = tunnel = dx >= 1 && dx <= 8 && (dy == -1 || dy == 0) && Math.abs(dz) <= 1;
                    if (tunnel) {
                        level.setBlockState(new BlockPos(x, y, z), air, 2);
                        continue;
                    }
                    if (!(d <= outer)) continue;
                    BlockState state = d <= 1.9 ? air : (d <= 3.4 ? core : shell);
                    level.setBlockState(new BlockPos(x, y, z), state, 2);
                }
            }
        }
        BlockPos chestPos = new BlockPos(this.cx, centerY - 1, this.cz);
        if (box.contains((Vec3i)chestPos)) {
            level.setBlockState(chestPos, (BlockState)Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, Direction.EAST), 2);
            BlockEntity be = level.getBlockEntity(chestPos);
            if (be instanceof ChestBlockEntity) {
                ChestBlockEntity chest = (ChestBlockEntity)be;
                FallenStarPiece.fillChest(chest, random);
            }
        }
    }

    private static void fillChest(ChestBlockEntity chest, Random random) {
        int count;
        ArrayList<Integer> free = new ArrayList<Integer>();
        for (int i = 0; i < chest.size(); ++i) {
            free.add(i);
        }
        for (int remaining = 5 + random.nextInt(10); remaining > 0 && !free.isEmpty(); remaining -= count) {
            count = Math.min(remaining, 1 + random.nextInt(3));
            int slot = (Integer)free.remove(random.nextInt(free.size()));
            chest.setStack(slot, new ItemStack((ItemConvertible)LearningBookMod.ASTRAL_DUST, count));
        }
        if (!free.isEmpty()) {
            int slot = (Integer)free.remove(random.nextInt(free.size()));
            chest.setStack(slot, new ItemStack((ItemConvertible)LearningBookMod.ASTRAL_SHARDS[0], 1));
        }
        chest.markDirty();
    }
}

