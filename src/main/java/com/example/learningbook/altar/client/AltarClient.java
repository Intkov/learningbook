package com.example.learningbook.altar.client;

import com.example.learningbook.altar.AltarBlocks;
import com.example.learningbook.altar.AltarItems;
import com.example.learningbook.altar.AltarParticles;
import com.example.learningbook.altar.soul.SoulEssenceItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.particle.EndRodParticle;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

/** Client side: render layers, block-entity renderer, particles, soul-essence tint, HUD. Call {@link #init()} once. */
public class AltarClient implements ClientModInitializer {
    private static boolean initialised;

    @Override
    public void onInitializeClient() {
        init();
    }

    public static synchronized void init() {
        if (initialised) return;
        initialised = true;
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(),
                AltarBlocks.CRYSTAL_CLUSTER, AltarBlocks.ENERGY_ROOT, AltarBlocks.ASTRAL_BLOOM, AltarBlocks.VEINWOOD_SAPLING);
        BlockRenderLayerMap.INSTANCE.putBlock(AltarBlocks.VEINWOOD_LEAVES, RenderLayer.getCutoutMipped());
        BlockEntityRendererFactories.register(AltarBlocks.ALTAR_BE, AltarRenderer::new);
        ParticleFactoryRegistry.getInstance().register(AltarParticles.SOUL_WISP, EndRodParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(AltarParticles.BLOOD_MOTE, FlameParticle.Factory::new);
        ColorProviderRegistry.ITEM.register((stack, tint) -> tint == 0 ? SoulEssenceItem.colorOf(stack) : -1, AltarItems.SOUL_ESSENCE);
        AltarHud.init();
    }
}
