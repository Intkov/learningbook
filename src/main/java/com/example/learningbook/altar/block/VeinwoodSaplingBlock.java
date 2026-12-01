package com.example.learningbook.altar.block;

import com.example.learningbook.altar.AltarBlocks;
import com.example.learningbook.altar.AltarModule;
import net.minecraft.block.BlockState;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.sapling.SaplingGenerator;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.gen.feature.ConfiguredFeature;

/** Sapling that grows without sky/block light (the Astral dimension has none) and only on altar-touched ground. */
public class VeinwoodSaplingBlock extends SaplingBlock {
    public static final RegistryKey<ConfiguredFeature<?, ?>> TREE_KEY =
            RegistryKey.of(RegistryKeys.CONFIGURED_FEATURE, AltarModule.id("veinwood_tree"));

    public VeinwoodSaplingBlock(Settings settings) {
        super(new SaplingGenerator() {
            @Override
            protected RegistryKey<ConfiguredFeature<?, ?>> getTreeFeature(Random random, boolean bees) {
                return TREE_KEY;
            }
        }, settings);
    }

    @Override
    protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) {
        return AltarBlocks.isSoil(floor);
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        if (random.nextInt(7) == 0) {
            this.generate(world, pos, state, random);
        }
    }
}
