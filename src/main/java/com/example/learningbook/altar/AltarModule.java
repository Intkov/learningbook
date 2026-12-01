package com.example.learningbook.altar;

import com.example.learningbook.altar.altar.AltarCommands;
import com.example.learningbook.altar.soul.SoulEssenceItem;
import com.example.learningbook.altar.soul.SoulHarvest;
import com.example.learningbook.altar.soul.SoulSources;
import com.example.learningbook.altar.soul.SoulType;
import com.example.learningbook.altar.soul.SoulTypes;
import com.example.learningbook.altar.world.AltarFeatures;
import com.example.learningbook.altar.world.AltarWorldgen;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point of the altar module. When integrated into the base mod, call {@link #init()} once at the end of
 * LearningBookMod.onInitialize() (it is idempotent) and {@code AltarClient.init()} from the client initializer.
 * All ids live in the namespace "learningbook".
 */
public class AltarModule implements ModInitializer {
    public static final String NS = "learningbook";
    public static final Logger LOGGER = LoggerFactory.getLogger("learningbook/altar");
    private static boolean initialised;

    public static Identifier id(String path) {
        return new Identifier(NS, path);
    }

    @Override
    public void onInitialize() {
        init();
    }

    public static synchronized void init() {
        if (initialised) return;
        initialised = true;
        AltarConfig.load();
        SoulTypes.registerBuiltins();
        SoulSources.init();
        AltarSounds.register();
        AltarParticles.register();
        AltarItems.register();
        AltarBlocks.register();
        AltarFeatures.register();
        SoulHarvest.init();
        AltarWorldgen.init();
        AltarCommands.init();
        registerCreativeTab();
        LOGGER.info("Altar of Sacrifice module initialised");
    }

    private static void registerCreativeTab() {
        RegistryKey<ItemGroup> key = RegistryKey.of(RegistryKeys.ITEM_GROUP, id("main"));
        if (!FabricLoader.getInstance().isModLoaded(NS)) {
            // standalone run without the base mod: provide our own tab
            key = RegistryKey.of(RegistryKeys.ITEM_GROUP, new Identifier("learningbook_altar", "tab"));
            Registry.register(Registries.ITEM_GROUP, key, FabricItemGroup.builder()
                    .displayName(Text.translatable("block.learningbook.sacrifice_altar"))
                    .icon(() -> new ItemStack(AltarBlocks.ITEMS.get("sacrifice_altar"))).build());
        }
        ItemGroupEvents.modifyEntriesEvent(key).register(AltarModule::fillTab);
    }

    private static void fillTab(FabricItemGroupEntries entries) {
        for (Item i : AltarBlocks.ITEMS.values()) entries.add(i);
        entries.add(AltarItems.RESONANCE_CRYSTAL);
        for (SoulType t : SoulTypes.all()) entries.add(SoulEssenceItem.create(t, 1));
    }
}
