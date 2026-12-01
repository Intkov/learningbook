package com.example.learningbook.loot;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.AstralArcherEntity;
import com.example.learningbook.entity.AstralStalkerEntity;
import com.example.learningbook.progress.Progress;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.random.Random;

/**
 * Преимущества V главы, срабатывающие при убийстве существ Астрала:
 * «Жатва звёзд» (больше пыли), «Редкая добыча» (звёздное ядро), «Кровавый пир» (бонусы за убийство).
 * Уровни берутся из прогресса игрока, поэтому преимущества нельзя получить без изучений.
 */
public final class AstralLoot {
    private AstralLoot() {
    }

    public static boolean isAstralMob(LivingEntity e) {
        return e instanceof AstralStalkerEntity || e instanceof AstralArcherEntity;
    }

    public static void onKill(ServerPlayerEntity player, LivingEntity victim) {
        if (!isAstralMob(victim)) {
            return;
        }
        Random r = victim.getRandom();
        int harvest = Progress.level(player, "harvest");
        if (harvest > 0 && r.nextFloat() < 0.25f * harvest) {
            victim.dropStack(new ItemStack(LearningBookMod.ASTRAL_DUST, 1 + r.nextInt(2)));
        }
        int fortune = Progress.level(player, "fortune");
        if (fortune > 0 && r.nextFloat() < 0.04f * fortune) {
            victim.dropStack(new ItemStack(LearningBookMod.STAR_CORE_ITEM));
        }
        int feast = Progress.level(player, "bloodlust");
        if (feast > 0) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 400, feast - 1));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60 * feast, 0));
        }
    }
}
