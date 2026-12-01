package com.example.learningbook.altar;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tunable values, stored in config/learningbook_altar.json (created on first start).
 * Every balance / performance limit of the module lives here, nothing is hard-wired elsewhere.
 */
public final class AltarConfig {
    /** Chance that one vegetation attempt of the Astral biome becomes a veinwood tree (0.20 = ~20 %). */
    public double treeChance = 0.20;
    /** Master switch of the gradual world change around altars. */
    public boolean enableWorldInfluence = true;
    /** Hard cap of the influence radius (blocks), independent of the altar tier. */
    public int maxInfluenceRadius = 12;
    /** Lifetime cap of block changes per altar. After this the influence is "saturated" (no infinite spread). */
    public int maxConvertedPerAltar = 600;
    /** Altar energy spent per changed block. */
    public int influenceEnergyCost = 12;
    public int baseSoulCapacity = 64;
    public int baseEnergyCapacity = 1000;
    /** Environment re-scan period in ticks (scan is ~1.3k block reads, server side only). */
    public int scanIntervalTicks = 40;
    /** Additional soul chance per Looting level. */
    public double lootingChanceBonus = 0.04;
    /** Adds enderman spawns to the Astral biome via Fabric biome API (the base biome has no spawners at all). */
    public boolean addAstralSpawns = true;
    public List<String> excludedEntities = new ArrayList<>(List.of(
            "minecraft:player", "minecraft:villager", "minecraft:wandering_trader", "minecraft:armor_stand", "minecraft:iron_golem"));
    /** entity id -> override, e.g. "minecraft:enderman": {"soul":"learningbook:veil","chance":0.2,"amount":1} */
    public Map<String, SourceOverride> soulSources = new LinkedHashMap<>();

    public static final class SourceOverride {
        public String soul = "learningbook:ember";
        public double chance = 0.1;
        public int amount = 1;
    }

    private static AltarConfig instance = new AltarConfig();

    public static AltarConfig get() {
        return instance;
    }

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("learningbook_altar.json");
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        if (Files.exists(path)) {
            try (Reader r = Files.newBufferedReader(path)) {
                AltarConfig loaded = gson.fromJson(r, AltarConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                AltarModule.LOGGER.warn("Could not read {}, using defaults", path, e);
            }
        }
        instance.sanitize();
        try (Writer w = Files.newBufferedWriter(path)) {
            gson.toJson(instance, w);
        } catch (IOException e) {
            AltarModule.LOGGER.warn("Could not write {}", path, e);
        }
    }

    private void sanitize() {
        treeChance = Math.max(0.0, Math.min(1.0, treeChance));
        maxInfluenceRadius = Math.max(2, Math.min(24, maxInfluenceRadius));
        maxConvertedPerAltar = Math.max(0, Math.min(5000, maxConvertedPerAltar));
        influenceEnergyCost = Math.max(1, influenceEnergyCost);
        baseSoulCapacity = Math.max(1, baseSoulCapacity);
        baseEnergyCapacity = Math.max(10, baseEnergyCapacity);
        scanIntervalTicks = Math.max(10, scanIntervalTicks);
        lootingChanceBonus = Math.max(0, Math.min(0.5, lootingChanceBonus));
        if (excludedEntities == null) excludedEntities = new ArrayList<>();
        if (soulSources == null) soulSources = new LinkedHashMap<>();
    }
}
