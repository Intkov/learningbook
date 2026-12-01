package com.example.learningbook;

import com.example.learningbook.world.FallenStarPiece;
import com.example.learningbook.world.FallenStarStructure;
import com.example.learningbook.entity.AstralArcherEntity;
import com.example.learningbook.entity.AstralStalkerEntity;
import com.example.learningbook.entity.CrystalArrowEntity;
import com.example.learningbook.item.CrystalArrowItem;
import com.example.learningbook.item.CrystalBowItem;
import com.example.learningbook.item.CrystalStaffItem;
import com.example.learningbook.item.CrystalSwordItem;
import com.example.learningbook.progress.Kills;
import com.example.learningbook.progress.StudyRegistry;
import com.example.learningbook.vampire.WeakVampirismEnchantment;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.world.Heightmap;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.entry.LootPoolEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.loot.provider.number.LootNumberProvider;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.structure.StructureType;


public class LearningBookMod
implements ModInitializer {
    public static final String MOD_ID = "learningbook";
    public static final int SHARD_COUNT = 6;
    public static final Item RESEARCH_BOOK = new ResearchBookItem(new Item.Settings().maxCount(1));
    public static final Item ASTRAL_DUST = new Item(new Item.Settings());
    public static final Block PORTAL_PEDESTAL = new PortalPedestalBlock(AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY).strength(3.0f, 6.0f).sounds(BlockSoundGroup.STONE).requiresTool().nonOpaque());
    public static final Item PORTAL_PEDESTAL_ITEM = new BlockItem(PORTAL_PEDESTAL, new Item.Settings());
    public static final Block METEORITE = new Block(AbstractBlock.Settings.create().mapColor(MapColor.BLACK).strength(4.0f, 8.0f).sounds(BlockSoundGroup.DEEPSLATE).requiresTool());
    public static final Item METEORITE_ITEM = new BlockItem(METEORITE, new Item.Settings());
    public static final Block STAR_CORE = new Block(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).strength(3.0f, 6.0f).sounds(BlockSoundGroup.AMETHYST_BLOCK).luminance(state -> 8).requiresTool());
    public static final Item STAR_CORE_ITEM = new BlockItem(STAR_CORE, new Item.Settings());
    public static final Item[] ASTRAL_SHARDS = new Item[6];
    public static final ItemGroup TAB;
    public static final Block ASTRAL_PORTAL;
    public static BlockEntityType<PortalPedestalBlockEntity> PORTAL_PEDESTAL_BE;
    public static StructurePieceType FALLEN_STAR_PIECE;
    public static StructureType<FallenStarStructure> FALLEN_STAR_TYPE;
    public static Runnable bookScreenOpener;

    // ---- V глава: кристальное оружие, мобы Астрала, зачарование ----
    public static final Item CRYSTAL_SWORD = new CrystalSwordItem(new Item.Settings());
    public static final Item CRYSTAL_BOW = new CrystalBowItem(new Item.Settings().maxDamage(900));
    public static final Item CRYSTAL_STAFF = new CrystalStaffItem(new Item.Settings().maxCount(1).maxDamage(600));
    public static final Item CRYSTAL_ARROW = new CrystalArrowItem(new Item.Settings());
    public static final EntityType<CrystalArrowEntity> CRYSTAL_ARROW_ENTITY = FabricEntityTypeBuilder.<CrystalArrowEntity>create(SpawnGroup.MISC, CrystalArrowEntity::new)
        .dimensions(EntityDimensions.fixed(0.5f, 0.5f)).trackRangeChunks(4).trackedUpdateRate(20).build();
    public static final EntityType<AstralStalkerEntity> ASTRAL_STALKER = FabricEntityTypeBuilder.<AstralStalkerEntity>createMob()
        .spawnGroup(SpawnGroup.MONSTER).entityFactory(AstralStalkerEntity::new)
        .dimensions(EntityDimensions.fixed(0.6f, 1.95f)).trackRangeChunks(8)
        .spawnRestriction(SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark)
        .defaultAttributes(AstralStalkerEntity::createAttributes).build();
    public static final EntityType<AstralArcherEntity> ASTRAL_ARCHER = FabricEntityTypeBuilder.<AstralArcherEntity>createMob()
        .spawnGroup(SpawnGroup.MONSTER).entityFactory(AstralArcherEntity::new)
        .dimensions(EntityDimensions.fixed(0.6f, 1.99f)).trackRangeChunks(8)
        .spawnRestriction(SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark)
        .defaultAttributes(AstralArcherEntity::createAttributes).build();
    public static final EntityType<com.example.learningbook.entity.AstralJellyfishEntity> ASTRAL_JELLYFISH = FabricEntityTypeBuilder.<com.example.learningbook.entity.AstralJellyfishEntity>createMob()
        .spawnGroup(SpawnGroup.AMBIENT).entityFactory(com.example.learningbook.entity.AstralJellyfishEntity::new)
        .dimensions(EntityDimensions.fixed(0.9f, 1.4f)).trackRangeChunks(8)
        .spawnRestriction(SpawnRestriction.Location.NO_RESTRICTIONS, Heightmap.Type.MOTION_BLOCKING, (type, world, reason, pos, random) -> world.getBlockState(pos).isAir())
        .defaultAttributes(com.example.learningbook.entity.AstralJellyfishEntity::createAttributes).build();
    public static final EntityType<com.example.learningbook.entity.AstralWispEntity> ASTRAL_WISP = FabricEntityTypeBuilder.<com.example.learningbook.entity.AstralWispEntity>createMob()
        .spawnGroup(SpawnGroup.AMBIENT).entityFactory(com.example.learningbook.entity.AstralWispEntity::new)
        .dimensions(EntityDimensions.fixed(0.4f, 0.4f)).trackRangeChunks(8)
        .spawnRestriction(SpawnRestriction.Location.NO_RESTRICTIONS, Heightmap.Type.MOTION_BLOCKING, (type, world, reason, pos, random) -> world.getBlockState(pos).isAir())
        .defaultAttributes(com.example.learningbook.entity.AstralWispEntity::createAttributes).build();
    public static final EntityType<com.example.learningbook.entity.StarCarpEntity> STAR_CARP = FabricEntityTypeBuilder.<com.example.learningbook.entity.StarCarpEntity>createMob()
        .spawnGroup(SpawnGroup.WATER_AMBIENT).entityFactory(com.example.learningbook.entity.StarCarpEntity::new)
        .dimensions(EntityDimensions.fixed(0.7f, 0.5f)).trackRangeChunks(4)
        .spawnRestriction(SpawnRestriction.Location.IN_WATER, Heightmap.Type.OCEAN_FLOOR, (type, world, reason, pos, random) -> world.getFluidState(pos).isIn(net.minecraft.registry.tag.FluidTags.WATER))
        .defaultAttributes(com.example.learningbook.entity.StarCarpEntity::createAttributes).build();
    public static final EntityType<com.example.learningbook.entity.ShardWraithEntity> SHARD_WRAITH = FabricEntityTypeBuilder.<com.example.learningbook.entity.ShardWraithEntity>createMob()
        .spawnGroup(SpawnGroup.MONSTER).entityFactory(com.example.learningbook.entity.ShardWraithEntity::new)
        .dimensions(EntityDimensions.fixed(0.7f, 1.7f)).trackRangeChunks(8)
        .spawnRestriction(SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark)
        .defaultAttributes(com.example.learningbook.entity.ShardWraithEntity::createAttributes).build();
    public static final EntityType<com.example.learningbook.entity.AstralRayEntity> ASTRAL_RAY = FabricEntityTypeBuilder.<com.example.learningbook.entity.AstralRayEntity>createMob()
        .spawnGroup(SpawnGroup.AMBIENT).entityFactory(com.example.learningbook.entity.AstralRayEntity::new)
        .dimensions(EntityDimensions.fixed(3.0f, 0.8f)).trackRangeChunks(10)
        .spawnRestriction(SpawnRestriction.Location.NO_RESTRICTIONS, Heightmap.Type.MOTION_BLOCKING, (type, world, reason, pos, random) -> world.getBlockState(pos).isAir())
        .defaultAttributes(com.example.learningbook.entity.AstralRayEntity::createAttributes).build();
    public static final Item ASTRAL_RAY_EGG = new SpawnEggItem(ASTRAL_RAY, 0xB8ADDF, 0xE070FF, new Item.Settings());
    public static final EntityType<com.example.learningbook.entity.CrystalKingEntity> CRYSTAL_KING = FabricEntityTypeBuilder.<com.example.learningbook.entity.CrystalKingEntity>createMob()
        .spawnGroup(SpawnGroup.MONSTER).entityFactory(com.example.learningbook.entity.CrystalKingEntity::new)
        .dimensions(EntityDimensions.fixed(1.2f, 2.4f)).trackRangeChunks(10)
        .defaultAttributes(com.example.learningbook.entity.CrystalKingEntity::createAttributes).build();
    public static final Item CRYSTAL_KING_EGG = new SpawnEggItem(CRYSTAL_KING, 0x2C1D5A, 0xB8ADDF, new Item.Settings());
    public static final Item SHARD_WRAITH_EGG = new SpawnEggItem(SHARD_WRAITH, 0x141A2E, 0x6EE2DE, new Item.Settings());
    public static final Item STAR_CARP_EGG = new SpawnEggItem(STAR_CARP, 0x6EE2DE, 0xE070FF, new Item.Settings());
    public static final Item ASTRAL_WISP_EGG = new SpawnEggItem(ASTRAL_WISP, 0xF5E27A, 0xE070FF, new Item.Settings());
    public static final Item ASTRAL_JELLYFISH_EGG = new SpawnEggItem(ASTRAL_JELLYFISH, 0x2C1D5A, 0xE070FF, new Item.Settings());
    public static final Item ASTRAL_STALKER_EGG = new SpawnEggItem(ASTRAL_STALKER, 0x1B1233, 0x8E5CFF, new Item.Settings());
    public static final Item ASTRAL_ARCHER_EGG = new SpawnEggItem(ASTRAL_ARCHER, 0x1B1233, 0x4FB8FF, new Item.Settings());
    public static final Enchantment WEAK_VAMPIRISM = new WeakVampirismEnchantment();

    public void onInitialize() {
        Registry.register((Registry)Registries.ITEM, (Identifier)LearningBookMod.id("research_book"), RESEARCH_BOOK);
        Registry.register((Registry)Registries.ITEM, (Identifier)LearningBookMod.id("astral_dust"), ASTRAL_DUST);
        Registry.register((Registry)Registries.BLOCK, (Identifier)LearningBookMod.id("portal_pedestal"), PORTAL_PEDESTAL);
        Registry.register((Registry)Registries.ITEM, (Identifier)LearningBookMod.id("portal_pedestal"), PORTAL_PEDESTAL_ITEM);
        Registry.register((Registry)Registries.BLOCK, (Identifier)LearningBookMod.id("meteorite"), METEORITE);
        Registry.register((Registry)Registries.ITEM, (Identifier)LearningBookMod.id("meteorite"), METEORITE_ITEM);
        Registry.register((Registry)Registries.BLOCK, (Identifier)LearningBookMod.id("star_core"), STAR_CORE);
        Registry.register((Registry)Registries.ITEM, (Identifier)LearningBookMod.id("star_core"), STAR_CORE_ITEM);
        for (int i = 0; i < 6; ++i) {
            Registry.register((Registry)Registries.ITEM, (Identifier)LearningBookMod.id("astral_shard_" + (i + 1)), ASTRAL_SHARDS[i]);
        }
        Registry.register((Registry)Registries.BLOCK, (Identifier)LearningBookMod.id("astral_portal"), ASTRAL_PORTAL);
        PORTAL_PEDESTAL_BE = (BlockEntityType)Registry.register((Registry)Registries.BLOCK_ENTITY_TYPE, (Identifier)LearningBookMod.id("portal_pedestal"), BlockEntityType.Builder.create(PortalPedestalBlockEntity::new, (Block[])new Block[]{PORTAL_PEDESTAL}).build(null));
        Registry.register((Registry)Registries.ITEM_GROUP, (Identifier)LearningBookMod.id("main"), TAB);
        LearningBookMod.registerShardLoot();
        StructurePieceType pieceType = FallenStarPiece::new;
        FALLEN_STAR_PIECE = (StructurePieceType)Registry.register((Registry)Registries.STRUCTURE_PIECE, (Identifier)LearningBookMod.id("fallen_star_piece"), pieceType);
        StructureType type = () -> FallenStarStructure.CODEC;
        FALLEN_STAR_TYPE = (StructureType)Registry.register((Registry)Registries.STRUCTURE_TYPE, (Identifier)LearningBookMod.id("fallen_star"), type);
        Registry.register(Registries.ITEM, id("crystal_sword"), CRYSTAL_SWORD);
        Registry.register(Registries.ITEM, id("crystal_bow"), CRYSTAL_BOW);
        Registry.register(Registries.ITEM, id("crystal_staff"), CRYSTAL_STAFF);
        Registry.register(Registries.ITEM, id("crystal_arrow"), CRYSTAL_ARROW);
        Registry.register(Registries.ENTITY_TYPE, id("crystal_arrow"), CRYSTAL_ARROW_ENTITY);
        Registry.register(Registries.ENTITY_TYPE, id("astral_stalker"), ASTRAL_STALKER);
        Registry.register(Registries.ENTITY_TYPE, id("astral_archer"), ASTRAL_ARCHER);
        Registry.register(Registries.ENTITY_TYPE, id("astral_jellyfish"), ASTRAL_JELLYFISH);
        Registry.register(Registries.ITEM, id("astral_jellyfish_spawn_egg"), ASTRAL_JELLYFISH_EGG);
        Registry.register(Registries.ENTITY_TYPE, id("astral_wisp"), ASTRAL_WISP);
        Registry.register(Registries.ITEM, id("astral_wisp_spawn_egg"), ASTRAL_WISP_EGG);
        Registry.register(Registries.ENTITY_TYPE, id("star_carp"), STAR_CARP);
        Registry.register(Registries.ITEM, id("star_carp_spawn_egg"), STAR_CARP_EGG);
        Registry.register(Registries.ENTITY_TYPE, id("shard_wraith"), SHARD_WRAITH);
        Registry.register(Registries.ITEM, id("shard_wraith_spawn_egg"), SHARD_WRAITH_EGG);
        Registry.register(Registries.ENTITY_TYPE, id("astral_ray"), ASTRAL_RAY);
        Registry.register(Registries.ITEM, id("astral_ray_spawn_egg"), ASTRAL_RAY_EGG);
        Registry.register(Registries.ENTITY_TYPE, id("crystal_king"), CRYSTAL_KING);
        Registry.register(Registries.ITEM, id("crystal_king_spawn_egg"), CRYSTAL_KING_EGG);
        Registry.register(Registries.ITEM, id("astral_stalker_spawn_egg"), ASTRAL_STALKER_EGG);
        Registry.register(Registries.ITEM, id("astral_archer_spawn_egg"), ASTRAL_ARCHER_EGG);
        Registry.register(Registries.ENCHANTMENT, id("weak_vampirism"), WEAK_VAMPIRISM);
        StudyRegistry.init();
        Kills.init();
        com.example.learningbook.DebugCommands.register();
        Research.init();
        com.example.learningbook.altar.AltarModule.init();
        com.example.learningbook.entity.Instability.init();
    }

    private static void registerShardLoot() {
        LootTableEvents.MODIFY.register((resourceManager, lootManager, lootId, tableBuilder, source) -> {
            int shard;
            if (!source.isBuiltin()) {
                return;
            }
            float chance = 1.0f;
            switch (lootId.toString()) {
                case "minecraft:chests/shipwreck_treasure": {
                    shard = 2;
                    break;
                }
                case "minecraft:chests/shipwreck_supply": 
                case "minecraft:chests/shipwreck_map": {
                    shard = 2;
                    chance = 0.35f;
                    break;
                }
                case "minecraft:chests/pillager_outpost": {
                    shard = 3;
                    break;
                }
                case "minecraft:chests/desert_pyramid": {
                    shard = 4;
                    break;
                }
                case "minecraft:chests/jungle_temple": {
                    shard = 5;
                    break;
                }
                case "minecraft:chests/stronghold_corridor": 
                case "minecraft:chests/stronghold_crossing": 
                case "minecraft:chests/stronghold_library": {
                    shard = 6;
                    break;
                }
                default: {
                    return;
                }
            }
            LootPool.Builder pool = LootPool.builder().rolls((LootNumberProvider)ConstantLootNumberProvider.create((float)1.0f)).with((LootPoolEntry.Builder)ItemEntry.builder((ItemConvertible)ASTRAL_SHARDS[shard - 1]));
            if (chance < 1.0f) {
                pool.conditionally(RandomChanceLootCondition.builder((float)chance));
            }
            tableBuilder.pool(pool);
        });
    }

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    static {
        for (int i = 0; i < 6; ++i) {
            LearningBookMod.ASTRAL_SHARDS[i] = new Item(new Item.Settings());
        }
        TAB = FabricItemGroup.builder().displayName((Text)Text.translatable((String)"itemGroup.learningbook.main")).icon(() -> new ItemStack((ItemConvertible)RESEARCH_BOOK)).entries((params, output) -> {
            output.add((ItemConvertible)RESEARCH_BOOK);
            output.add((ItemConvertible)PORTAL_PEDESTAL_ITEM);
            output.add((ItemConvertible)ASTRAL_DUST);
            for (Item shard : ASTRAL_SHARDS) {
                output.add((ItemConvertible)shard);
            }
            output.add((ItemConvertible)METEORITE_ITEM);
            output.add((ItemConvertible)STAR_CORE_ITEM);
            output.add((ItemConvertible)CRYSTAL_SWORD);
            output.add((ItemConvertible)CRYSTAL_BOW);
            output.add((ItemConvertible)CRYSTAL_STAFF);
            output.add((ItemConvertible)CRYSTAL_ARROW);
            output.add((ItemConvertible)ASTRAL_STALKER_EGG);
            output.add((ItemConvertible)ASTRAL_ARCHER_EGG);
            output.add((ItemConvertible)ASTRAL_JELLYFISH_EGG);
            output.add((ItemConvertible)ASTRAL_WISP_EGG);
            output.add((ItemConvertible)STAR_CARP_EGG);
            output.add((ItemConvertible)SHARD_WRAITH_EGG);
            output.add((ItemConvertible)ASTRAL_RAY_EGG);
            output.add((ItemConvertible)CRYSTAL_KING_EGG);
            output.add(net.minecraft.item.EnchantedBookItem.forEnchantment(new net.minecraft.enchantment.EnchantmentLevelEntry(WEAK_VAMPIRISM, 1)));
        }).build();
        ASTRAL_PORTAL = new AstralPortalBlock(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).noCollision().strength(-1.0f, 3600000.0f).luminance(state -> 11).dropsNothing().nonOpaque().pistonBehavior(PistonBehavior.BLOCK));
        bookScreenOpener = null;
    }
}

