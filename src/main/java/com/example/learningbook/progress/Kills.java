package com.example.learningbook.progress;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.CrystalArrowEntity;
import com.example.learningbook.loot.AstralLoot;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * Подсчёт убийств для заданий изучений. Счётчики: {@code kill.<оружие>.<моб>}, где оружие —
 * sword / bow / arrow / staff / any, моб — id моба мода (astral_stalker, astral_archer) или any.
 */
public final class Kills {
    private Kills() {
    }

    public static String key(String weapon, String mob) {
        return "kill." + weapon + "." + mob;
    }

    public static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register(Kills::onDeath);
    }

    private static void onDeath(LivingEntity victim, DamageSource source) {
        if (victim.getWorld().isClient) {
            return;
        }
        Entity attacker = source.getAttacker();
        if (!(attacker instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity)attacker;
        Identifier typeId = Registries.ENTITY_TYPE.getId(victim.getType());
        String mob = typeId.getNamespace().equals(LearningBookMod.MOD_ID) ? typeId.getPath() : "other";

        List<String> weapons = new ArrayList<>();
        weapons.add("any");
        Entity direct = source.getSource();
        if (direct instanceof CrystalArrowEntity) {
            weapons.add("arrow");
            weapons.add("bow");
        } else if (direct instanceof PersistentProjectileEntity) {
            if (player.getMainHandStack().isOf(LearningBookMod.CRYSTAL_BOW) || player.getOffHandStack().isOf(LearningBookMod.CRYSTAL_BOW)) {
                weapons.add("bow");
            }
        } else if (source.isOf(DamageTypes.INDIRECT_MAGIC) && player.getMainHandStack().isOf(LearningBookMod.CRYSTAL_STAFF)) {
            weapons.add("staff");
        } else if (source.isOf(DamageTypes.PLAYER_ATTACK) && player.getMainHandStack().isOf(LearningBookMod.CRYSTAL_SWORD)) {
            weapons.add("sword");
        }
        for (String w : weapons) {
            Progress.addCounter(player, key(w, "any"), 1);
            if (!mob.equals("other")) {
                Progress.addCounter(player, key(w, mob), 1);
            }
        }
        AstralLoot.onKill(player, victim);
    }
}
