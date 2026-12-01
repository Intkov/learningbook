package com.example.learningbook.entity;

import com.example.learningbook.LearningBookMod;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Нестабильность астральных существ в Верхнем мире (этап 3 мастер-промпта).
 * Всё считается на сервере раз в секунду, только в Верхнем мире. Счётчик секунд хранится в командном теге сущности
 * ({@code lb_unstable_<сек>}): он сохраняется в NBT, переживает выгрузку чанков и перезаход, дополнительных
 * миксинов и клиентской синхронизации не нужно. В родном измерении счётчик не растёт и не сбрасывается.
 * Стадии: до 45 с — норма; 45–75 с — редкие частицы; 75–100 с — чаще, со звуком; 100–120 с — густые частицы;
 * на 120 с существо исчезает с эффектом через обычную смерть (kill), то есть лут и опыт выдаются по обычной таблице
 * ровно один раз; убитое раньше игроком существо обрабатывается обычным путём.
 * Кристальный король (босс) исключён. Эффекты — серверные частицы и звук; дрожь/мерцание самой модели не реализованы.
 */
public final class Instability {
    private static final String PREFIX = "lb_unstable_";
    private static final int STAGE1 = 45;
    private static final int STAGE2 = 75;
    private static final int STAGE3 = 100;
    private static final int VANISH = 120;

    private Instability() {
    }

    public static void init() {
        ServerTickEvents.END_WORLD_TICK.register(Instability::tick);
    }

    private static boolean isAstral(EntityType<?> type) {
        return type == LearningBookMod.ASTRAL_STALKER || type == LearningBookMod.ASTRAL_ARCHER
            || type == LearningBookMod.ASTRAL_JELLYFISH || type == LearningBookMod.ASTRAL_WISP
            || type == LearningBookMod.STAR_CARP || type == LearningBookMod.SHARD_WRAITH
            || type == LearningBookMod.ASTRAL_RAY;
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD || world.getTime() % 20L != 0L) {
            return;
        }
        List<Entity> list = new ArrayList<>();
        world.iterateEntities().forEach(list::add);
        for (Entity e : list) {
            if (e instanceof LivingEntity le && le.isAlive() && !le.isRemoved() && isAstral(e.getType())) {
                step(world, le);
            }
        }
    }

    private static void step(ServerWorld world, LivingEntity e) {
        int seconds = 0;
        String old = null;
        Set<String> tags = e.getCommandTags();
        for (String t : tags) {
            if (t.startsWith(PREFIX)) {
                old = t;
                try {
                    seconds = Integer.parseInt(t.substring(PREFIX.length()));
                } catch (NumberFormatException ignored) {
                    seconds = 0;
                }
                break;
            }
        }
        seconds++;
        if (seconds >= VANISH) {
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL, e.getX(), e.getBodyY(0.5), e.getZ(), 50, 0.4, 0.6, 0.4, 0.2);
            world.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK, SoundCategory.HOSTILE, 1.0f, 0.6f);
            if (old != null) {
                e.removeScoreboardTag(old);
            }
            e.kill();                                           // обычная смерть: лут и опыт по таблице, один раз
            return;
        }
        if (old != null) {
            e.removeScoreboardTag(old);
        }
        e.addCommandTag(PREFIX + seconds);
        if (seconds < STAGE1) {
            return;
        }
        int count = seconds < STAGE2 ? 1 : seconds < STAGE3 ? 4 : 10;
        world.spawnParticles(ParticleTypes.REVERSE_PORTAL, e.getX(), e.getBodyY(0.5), e.getZ(), count, 0.3, 0.5, 0.3, 0.05);
        if (seconds >= STAGE2 && seconds % 3 == 0) {
            float pitch = seconds < STAGE3 ? 1.2f : 0.7f;
            world.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.HOSTILE, 0.5f, pitch);
        }
    }
}
