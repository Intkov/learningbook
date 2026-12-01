package com.example.learningbook.altar.world;

import com.mojang.serialization.Codec;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class VeinwoodTreeFeature extends Feature<DefaultFeatureConfig> {
    public VeinwoodTreeFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> ctx) {
        return VeinwoodTree.generate(ctx.getWorld(), ctx.getRandom(), ctx.getOrigin());
    }
}
