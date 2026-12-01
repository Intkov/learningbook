package com.example.learningbook;

import com.example.learningbook.progress.Progress;
import com.example.learningbook.progress.StudyDef;
import com.example.learningbook.progress.StudyRegistry;
import com.example.learningbook.progress.VChapter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.advancement.Advancement;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

/**
 * Серверная часть книги изучений.
 * Астральная ветка («Астральные осколки», изучения 1–7) хранится в достижениях, как раньше.
 * Остальные ветки и V глава — через {@link StudyRegistry}/{@link Progress}.
 */
public final class Research {
    public static final Identifier SYNC = LearningBookMod.id("research_sync");
    public static final Identifier STUDY = LearningBookMod.id("research_study");
    /** Изучение произвольного узла реестра (строка id). */
    public static final Identifier STUDY_NODE = LearningBookMod.id("research_study_node");
    /** Клиент проиграл анимацию пробуждения V главы до конца. */
    public static final Identifier ANIM_DONE = LearningBookMod.id("v_animation_done");
    /** Получить книгу зачарования, привязанную к изучению. */
    public static final Identifier CLAIM_BOOK = LearningBookMod.id("claim_book");
    private static final Identifier ADV_FOUND = LearningBookMod.id("found_fallen_star");
    public static final int LAST_STUDY = 7;
    private static final Map<UUID, Integer> LAST_SENT = new HashMap<UUID, Integer>();

    private Research() {
    }

    private static boolean isDone(ServerPlayerEntity player, Identifier id) {
        if (player.getServer() == null) {
            return false;
        }
        Advancement adv = player.getServer().getAdvancementLoader().get(id);
        return adv != null && player.getAdvancementTracker().getProgress(adv).isDone();
    }

    public static boolean found(ServerPlayerEntity player) {
        return Research.isDone(player, ADV_FOUND);
    }

    public static boolean studied(ServerPlayerEntity player, int n) {
        return Research.isDone(player, LearningBookMod.id("study_astral_" + n));
    }

    private static int bits(ServerPlayerEntity player) {
        int b = Research.found(player) ? 1 : 0;
        for (int n = 1; n <= 7; ++n) {
            if (!Research.studied(player, n)) continue;
            b |= 1 << n;
        }
        return b;
    }

    private static PacketByteBuf build(ServerPlayerEntity player) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(Research.bits(player));
        Progress.write(player, buf);
        return buf;
    }

    private static int signature(PacketByteBuf buf) {
        byte[] data = new byte[buf.readableBytes()];
        buf.getBytes(buf.readerIndex(), data);
        return Arrays.hashCode(data);
    }

    public static void sync(ServerPlayerEntity player) {
        PacketByteBuf buf = Research.build(player);
        LAST_SENT.put(player.getUuid(), Research.signature(buf));
        ServerPlayNetworking.send(player, SYNC, buf);
    }

    private static void award(ServerPlayerEntity player, int n) {
        Advancement adv = player.getServer().getAdvancementLoader().get(LearningBookMod.id("study_astral_" + n));
        if (adv != null) {
            player.getAdvancementTracker().grantCriterion(adv, "studied");
        }
        player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.0f);
        Research.sync(player);
    }

    private static void tryStudy(ServerPlayerEntity player, int n) {
        if (n < 1 || n > 7 || Research.studied(player, n)) {
            return;
        }
        PlayerInventory inv = player.getInventory();
        if (n == 1) {
            if (!Research.found(player)) {
                return;
            }
            for (int i = 0; i < inv.size(); ++i) {
                ItemStack stack = inv.getStack(i);
                if (!stack.isOf(LearningBookMod.ASTRAL_DUST)) continue;
                stack.decrement(1);
                inv.markDirty();
                player.currentScreenHandler.sendContentUpdates();
                Research.award(player, 1);
                return;
            }
            return;
        }
        if (!Research.studied(player, n - 1)) {
            return;
        }
        for (int i = 0; i < inv.size(); ++i) {
            if (!inv.getStack(i).isOf(LearningBookMod.ASTRAL_SHARDS[n - 2])) continue;
            Research.award(player, n);
            return;
        }
    }

    private static void claimBook(ServerPlayerEntity player, String studyId) {
        StudyDef def = StudyRegistry.get(studyId);
        if (def == null || def.book == null || !Progress.studied(player, studyId)) {
            return;
        }
        if (Progress.countItem(player, LearningBookMod.ASTRAL_DUST) < def.bookCost) {
            player.sendMessage(net.minecraft.text.Text.translatable("message.learningbook.study_cost"), true);
            return;
        }
        PlayerInventory inv = player.getInventory();
        int left = def.bookCost;
        for (int i = 0; i < inv.size() && left > 0; ++i) {
            ItemStack st = inv.getStack(i);
            if (st.isOf(LearningBookMod.ASTRAL_DUST)) {
                int take = Math.min(left, st.getCount());
                st.decrement(take);
                left -= take;
            }
        }
        inv.markDirty();
        Enchantment enchantment = def.book.get();
        com.example.learningbook.vampire.BookRewards.give(player, enchantment);
        Research.sync(player);
    }

    public static void init() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> Research.sync(handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> LAST_SENT.remove(handler.getPlayer().getUuid()));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 0) {
                return;
            }
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                PacketByteBuf buf = Research.build(player);
                int sig = Research.signature(buf);
                Integer last = LAST_SENT.get(player.getUuid());
                if (last != null && last == sig) continue;
                LAST_SENT.put(player.getUuid(), sig);
                ServerPlayNetworking.send(player, SYNC, buf);
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(STUDY, (server, player, handler, buf, responseSender) -> {
            int number = buf.readInt();
            server.execute(() -> Research.tryStudy(player, number));
        });
        ServerPlayNetworking.registerGlobalReceiver(STUDY_NODE, (server, player, handler, buf, responseSender) -> {
            String id = buf.readString(64);
            server.execute(() -> Progress.tryStudy(player, id));
        });
        ServerPlayNetworking.registerGlobalReceiver(ANIM_DONE, (server, player, handler, buf, responseSender) -> {
            server.execute(() -> VChapter.finishAnimation(player));
        });
        ServerPlayNetworking.registerGlobalReceiver(CLAIM_BOOK, (server, player, handler, buf, responseSender) -> {
            String id = buf.readString(64);
            server.execute(() -> Research.claimBook(player, id));
        });
    }
}
