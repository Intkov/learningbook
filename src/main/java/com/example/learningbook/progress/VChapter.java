package com.example.learningbook.progress;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.Research;
import net.minecraft.advancement.Advancement;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * Секретная V глава «Искусство жертвоприношения».
 *
 * <ul>
 *   <li>{@link #ready} — выполнены условия: полностью завершены «Боевые искусства» и «Ритуалы».</li>
 *   <li>{@link #unlocked} — глава открыта (выдано достижение «Запретное искусство»,
 *       т.е. пробуждающая анимация уже была проиграна до конца).</li>
 * </ul>
 */
public final class VChapter {
    public static final Identifier ADVANCEMENT = LearningBookMod.id("forbidden_art");
    public static final String CRITERION = "opened";
    /** Флаг для тестовых команд: считать условия выполненными. */
    public static final String DEBUG_READY_FLAG = "debug:v_ready";

    private VChapter() {
    }

    private static Advancement advancement(ServerPlayerEntity player) {
        if (player.getServer() == null) {
            return null;
        }
        return player.getServer().getAdvancementLoader().get(ADVANCEMENT);
    }

    public static boolean unlocked(ServerPlayerEntity player) {
        Advancement adv = advancement(player);
        return adv != null && player.getAdvancementTracker().getProgress(adv).isDone();
    }

    public static boolean ready(ServerPlayerEntity player) {
        if (Progress.hasFlag(player, DEBUG_READY_FLAG)) {
            return true;
        }
        return Progress.branchComplete(player, Branch.COMBAT) && Progress.branchComplete(player, Branch.RITUALS);
    }

    /** Клиент сообщил, что анимация пробуждения проиграна до конца. Сервер перепроверяет условия. */
    public static void finishAnimation(ServerPlayerEntity player) {
        if (unlocked(player) || !ready(player)) {
            Research.sync(player);
            return;
        }
        Advancement adv = advancement(player);
        if (adv != null) {
            player.getAdvancementTracker().grantCriterion(adv, CRITERION);
        }
        Research.sync(player);
    }

    /** Только для тестовых команд. */
    public static void reset(ServerPlayerEntity player) {
        Advancement adv = advancement(player);
        if (adv != null) {
            player.getAdvancementTracker().revokeCriterion(adv, CRITERION);
        }
        Progress.removeFlag(player, DEBUG_READY_FLAG);
        Research.sync(player);
    }
}
