package com.example.learningbook.altar.world;

import com.example.learningbook.altar.AltarModule;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;

/** Feature types; their configured/placed features are the JSON files in data/learningbook/worldgen. */
public final class AltarFeatures {
    private AltarFeatures() {}

    public static void register() {
        reg("distorted_soil", new DistortedSoilFeature(DefaultFeatureConfig.CODEC));
        reg("crystal_outcrop", new CrystalOutcropFeature(DefaultFeatureConfig.CODEC));
        reg("astral_vegetation", new AstralVegetationFeature(DefaultFeatureConfig.CODEC));
        reg("veinwood_tree", new VeinwoodTreeFeature(DefaultFeatureConfig.CODEC));
    }

    private static void reg(String id, Feature<DefaultFeatureConfig> f) {
        Registry.register(Registries.FEATURE, AltarModule.id(id), f);
    }
}
