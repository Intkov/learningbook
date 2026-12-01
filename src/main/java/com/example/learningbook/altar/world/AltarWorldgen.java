package com.example.learningbook.altar.world;

import com.example.learningbook.altar.AltarConfig;
import com.example.learningbook.altar.AltarModule;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.PlacedFeature;

/**
 * Hooks the placed features into the existing biome {@code learningbook:astral} through the Fabric biome API,
 * so the base biome JSON (data/learningbook/worldgen/biome/astral.json) does NOT have to be edited.
 */
public final class AltarWorldgen {
    private AltarWorldgen() {}

    public static final RegistryKey<Biome> ASTRAL = RegistryKey.of(RegistryKeys.BIOME, AltarModule.id("astral"));

    private static RegistryKey<PlacedFeature> pf(String n) {
        return RegistryKey.of(RegistryKeys.PLACED_FEATURE, AltarModule.id(n));
    }

    public static void init() {
        var sel = BiomeSelectors.includeByKey(ASTRAL);
        BiomeModifications.addFeature(sel, GenerationStep.Feature.LOCAL_MODIFICATIONS, pf("distorted_soil"));
        BiomeModifications.addFeature(sel, GenerationStep.Feature.SURFACE_STRUCTURES, pf("crystal_outcrop"));
        BiomeModifications.addFeature(sel, GenerationStep.Feature.UNDERGROUND_ORES, pf("crystal_rock_ore"));
        BiomeModifications.addFeature(sel, GenerationStep.Feature.VEGETAL_DECORATION, pf("astral_vegetation"));
        if (AltarConfig.get().addAstralSpawns) {
            BiomeModifications.addSpawn(sel, SpawnGroup.MONSTER, EntityType.ENDERMAN, 10, 1, 2);
        }
    }
}
