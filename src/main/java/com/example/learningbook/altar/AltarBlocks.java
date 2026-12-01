package com.example.learningbook.altar;

import com.example.learningbook.altar.altar.SacrificeAltarBlock;
import com.example.learningbook.altar.altar.SacrificeAltarBlockEntity;
import com.example.learningbook.altar.block.AstralBloomBlock;
import com.example.learningbook.altar.block.EnergyRootBlock;
import com.example.learningbook.altar.block.VeinwoodSaplingBlock;
import com.example.learningbook.altar.env.EnvCategory;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.AmethystClusterBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** All blocks of the module, their block items, the altar block-entity type and the environment weights. */
public final class AltarBlocks {
    private AltarBlocks() {}

    public record EnvWeight(EnvCategory category, int points) {}

    private static AbstractBlock.Settings rock(float hardness, float resistance, BlockSoundGroup sound, int light) {
        return AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).strength(hardness, resistance).sounds(sound).requiresTool().luminance(s -> light);
    }

    public static final Block ALTAR = new SacrificeAltarBlock(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE)
            .strength(4.0f, 12.0f).sounds(BlockSoundGroup.DEEPSLATE_BRICKS).requiresTool().luminance(s -> 9).nonOpaque());
    public static final Block CRYSTAL_ROCK = new Block(rock(3.0f, 6.0f, BlockSoundGroup.DEEPSLATE, 3));
    public static final Block POLISHED_CRYSTAL_ROCK = new Block(rock(3.5f, 6.0f, BlockSoundGroup.DEEPSLATE_BRICKS, 0));
    public static final Block RITUAL_RUNE_BLOCK = new Block(rock(4.0f, 8.0f, BlockSoundGroup.DEEPSLATE_BRICKS, 5));
    public static final Block ATTUNED_CRYSTAL_ROCK = new Block(rock(3.5f, 6.0f, BlockSoundGroup.DEEPSLATE, 7));
    public static final Block DISTORTED_EARTH = new Block(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).strength(0.8f).sounds(BlockSoundGroup.ROOTED_DIRT));
    public static final Block ATTUNED_EARTH = new Block(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).strength(0.9f).sounds(BlockSoundGroup.ROOTED_DIRT).luminance(s -> 4));
    public static final Block CRYSTAL_CLUSTER = new AmethystClusterBlock(7, 3, AbstractBlock.Settings.create().mapColor(MapColor.PURPLE)
            .nonOpaque().sounds(BlockSoundGroup.AMETHYST_CLUSTER).strength(1.5f).requiresTool().luminance(s -> 8).pistonBehavior(PistonBehavior.DESTROY));
    public static final Block ENERGY_ROOT = new EnergyRootBlock(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE)
            .noCollision().breakInstantly().sounds(BlockSoundGroup.ROOTS).luminance(s -> 4).nonOpaque().pistonBehavior(PistonBehavior.DESTROY));
    public static final Block ASTRAL_BLOOM = new AstralBloomBlock(AbstractBlock.Settings.create().mapColor(MapColor.CYAN)
            .noCollision().breakInstantly().sounds(BlockSoundGroup.GRASS).luminance(s -> 7).nonOpaque()
            .offset(AbstractBlock.OffsetType.XZ).pistonBehavior(PistonBehavior.DESTROY));
    public static final Block VEINWOOD_LOG = new PillarBlock(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).strength(2.0f).sounds(BlockSoundGroup.WOOD));
    public static final Block VEINWOOD_PLANKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).strength(2.0f, 3.0f).sounds(BlockSoundGroup.WOOD));
    public static final Block VEINWOOD_LEAVES = new LeavesBlock(AbstractBlock.Settings.create().mapColor(MapColor.BLUE).strength(0.2f)
            .sounds(BlockSoundGroup.GRASS).nonOpaque().luminance(s -> 3).ticksRandomly()
            .allowsSpawning((s, w, p, t) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false));
    public static final Block VEINWOOD_SAPLING = new VeinwoodSaplingBlock(AbstractBlock.Settings.create().mapColor(MapColor.BLUE)
            .noCollision().ticksRandomly().breakInstantly().sounds(BlockSoundGroup.GRASS).luminance(s -> 4).nonOpaque().pistonBehavior(PistonBehavior.DESTROY));

    public static BlockEntityType<SacrificeAltarBlockEntity> ALTAR_BE;

    /** id -> block, registration order = creative tab order. */
    public static final Map<String, Block> ALL = new LinkedHashMap<>();
    static {
        ALL.put("sacrifice_altar", ALTAR);
        ALL.put("crystal_rock", CRYSTAL_ROCK);
        ALL.put("polished_crystal_rock", POLISHED_CRYSTAL_ROCK);
        ALL.put("ritual_rune_block", RITUAL_RUNE_BLOCK);
        ALL.put("attuned_crystal_rock", ATTUNED_CRYSTAL_ROCK);
        ALL.put("distorted_earth", DISTORTED_EARTH);
        ALL.put("attuned_earth", ATTUNED_EARTH);
        ALL.put("crystal_cluster", CRYSTAL_CLUSTER);
        ALL.put("energy_root", ENERGY_ROOT);
        ALL.put("astral_bloom", ASTRAL_BLOOM);
        ALL.put("veinwood_log", VEINWOOD_LOG);
        ALL.put("veinwood_planks", VEINWOOD_PLANKS);
        ALL.put("veinwood_leaves", VEINWOOD_LEAVES);
        ALL.put("veinwood_sapling", VEINWOOD_SAPLING);
    }
    public static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    private static final Map<Block, EnvWeight> WEIGHTS = new HashMap<>();

    public static void register() {
        for (Map.Entry<String, Block> e : ALL.entrySet()) {
            Registry.register(Registries.BLOCK, AltarModule.id(e.getKey()), e.getValue());
            Item item = new BlockItem(e.getValue(), new FabricItemSettings());
            Registry.register(Registries.ITEM, AltarModule.id(e.getKey()), item);
            ITEMS.put(e.getKey(), item);
        }
        ALTAR_BE = Registry.register(Registries.BLOCK_ENTITY_TYPE, AltarModule.id("sacrifice_altar"),
                BlockEntityType.Builder.create(SacrificeAltarBlockEntity::new, ALTAR).build(null));

        // Environment weights (points per block, category caps are in EnvCategory). Extend via block tags altar_env/*.
        w(CRYSTAL_ROCK, EnvCategory.ROCK, 2);
        w(POLISHED_CRYSTAL_ROCK, EnvCategory.ROCK, 2);
        w(ATTUNED_CRYSTAL_ROCK, EnvCategory.ROCK, 3);
        w(CRYSTAL_CLUSTER, EnvCategory.CRYSTAL, 3);
        w(DISTORTED_EARTH, EnvCategory.EARTH, 1);
        w(ATTUNED_EARTH, EnvCategory.EARTH, 2);
        w(VEINWOOD_LOG, EnvCategory.FLORA, 2);
        w(VEINWOOD_LEAVES, EnvCategory.FLORA, 1);
        w(VEINWOOD_SAPLING, EnvCategory.FLORA, 1);
        w(ASTRAL_BLOOM, EnvCategory.FLORA, 3);
        w(ENERGY_ROOT, EnvCategory.FLORA, 2);
        w(RITUAL_RUNE_BLOCK, EnvCategory.RITUAL, 4);
    }

    private static void w(Block b, EnvCategory c, int pts) {
        WEIGHTS.put(b, new EnvWeight(c, pts));
    }

    /** @return the scoring of this block (own table first, then the altar_env/* tags = 1 point) or null if irrelevant. */
    public static EnvWeight weightOf(BlockState s) {
        EnvWeight w = WEIGHTS.get(s.getBlock());
        if (w != null) return w;
        for (EnvCategory c : EnvCategory.values()) {
            if (s.isIn(c.tag)) return new EnvWeight(c, 1);
        }
        return null;
    }

    /** Ground on which plants / trees of this module may grow or be generated. */
    public static boolean isSoil(BlockState s) {
        return s.isOf(DISTORTED_EARTH) || s.isOf(ATTUNED_EARTH) || s.isOf(CRYSTAL_ROCK) || s.isOf(ATTUNED_CRYSTAL_ROCK)
                || s.isOf(Blocks.END_STONE) || s.isIn(AltarTags.INFLUENCE_GROUND);
    }
}
