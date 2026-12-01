package com.example.learningbook.client;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.Research;
import com.example.learningbook.client.render.CrystalArrowRenderer;
import com.example.learningbook.client.render.AstralArcherRenderer;
import com.example.learningbook.client.render.AstralStalkerRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public class LearningBookClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        LearningBookMod.bookScreenOpener = () -> MinecraftClient.getInstance().setScreen(new LearningBookScreen());
        BlockRenderLayerMap.INSTANCE.putBlock(LearningBookMod.ASTRAL_PORTAL, RenderLayer.getTranslucent());
        BlockEntityRendererFactories.register(LearningBookMod.PORTAL_PEDESTAL_BE, PedestalRenderer::new);

        EntityRendererRegistry.register(LearningBookMod.CRYSTAL_ARROW_ENTITY, CrystalArrowRenderer::new);
        EntityRendererRegistry.register(LearningBookMod.ASTRAL_STALKER, AstralStalkerRenderer::new);
        EntityRendererRegistry.register(LearningBookMod.ASTRAL_ARCHER, AstralArcherRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
            com.example.learningbook.client.render.AstralJellyfishModel.LAYER, com.example.learningbook.client.render.AstralJellyfishModel::getTexturedModelData);
        net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
            com.example.learningbook.client.render.AstralWispModel.LAYER, com.example.learningbook.client.render.AstralWispModel::getTexturedModelData);
        net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
            com.example.learningbook.client.render.StarCarpModel.LAYER, com.example.learningbook.client.render.StarCarpModel::getTexturedModelData);
        net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
            com.example.learningbook.client.render.ShardWraithModel.LAYER, com.example.learningbook.client.render.ShardWraithModel::getTexturedModelData);
        EntityRendererRegistry.register(LearningBookMod.SHARD_WRAITH, com.example.learningbook.client.render.ShardWraithRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
            com.example.learningbook.client.render.AstralRayModel.LAYER, com.example.learningbook.client.render.AstralRayModel::getTexturedModelData);
        EntityRendererRegistry.register(LearningBookMod.ASTRAL_RAY, com.example.learningbook.client.render.AstralRayRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
            com.example.learningbook.client.render.CrystalKingModel.LAYER, com.example.learningbook.client.render.CrystalKingModel::getTexturedModelData);
        EntityRendererRegistry.register(LearningBookMod.CRYSTAL_KING, com.example.learningbook.client.render.CrystalKingRenderer::new);
        EntityRendererRegistry.register(LearningBookMod.STAR_CARP, com.example.learningbook.client.render.StarCarpRenderer::new);
        EntityRendererRegistry.register(LearningBookMod.ASTRAL_WISP, com.example.learningbook.client.render.AstralWispRenderer::new);
        EntityRendererRegistry.register(LearningBookMod.ASTRAL_JELLYFISH, com.example.learningbook.client.render.AstralJellyfishRenderer::new);

        // Анимация натяжения кристального лука (как у ванильного).
        ModelPredicateProviderRegistry.register(LearningBookMod.CRYSTAL_BOW, new Identifier("pull"), (stack, world, entity, seed) -> {
            if (entity == null || entity.getActiveItem() != stack) {
                return 0.0f;
            }
            return (float)(stack.getMaxUseTime() - entity.getItemUseTimeLeft()) / 20.0f;
        });
        ModelPredicateProviderRegistry.register(LearningBookMod.CRYSTAL_BOW, new Identifier("pulling"), (stack, world, entity, seed) ->
            entity != null && entity.isUsingItem() && entity.getActiveItem() == stack ? 1.0f : 0.0f);

        ClientPlayNetworking.registerGlobalReceiver(Research.SYNC, (client, handler, buf, responseSender) -> {
            PacketByteBuf copy = PacketByteBufs.copy(buf);
            client.execute(() -> ClientResearch.read(copy));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientResearch.reset());
        com.example.learningbook.altar.client.AltarClient.init();
    }
}
