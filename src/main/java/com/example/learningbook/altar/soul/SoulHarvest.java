package com.example.learningbook.altar.soul;

import com.example.learningbook.altar.AltarConfig;
import com.example.learningbook.altar.AltarParticles;
import com.example.learningbook.altar.AltarSounds;
import com.example.learningbook.altar.AltarTags;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;

/**
 * Connects "a player kills a mob with the soul-extracting weapon" to soul essence drops.
 * <p>The weapon itself is NOT created here (it belongs to the base mod): any item in the tag
 * {@code learningbook:soul_harvesters} or implementing {@link SoulHarvester} counts as a soul harvester.
 */
public final class SoulHarvest {
    private SoulHarvest() {}

    public static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register(SoulHarvest::onDeath);
    }

    public static boolean isHarvester(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItem() instanceof SoulHarvester || stack.isIn(AltarTags.SOUL_HARVESTERS));
    }

    private static void onDeath(LivingEntity victim, DamageSource source) {
        if (!(source.getAttacker() instanceof ServerPlayerEntity player)) return;
        if (!(victim.getWorld() instanceof ServerWorld world)) return;
        ItemStack tool = player.getMainHandStack();
        if (!isHarvester(tool)) return;
        harvest(world, player, victim, tool);
    }

    /** Public so that the base mod's weapon can also call it directly (e.g. from a custom attack). @return true if a soul was given. */
    public static boolean harvest(ServerWorld world, ServerPlayerEntity player, LivingEntity victim, ItemStack tool) {
        SoulHarvester h = tool.getItem() instanceof SoulHarvester sh ? sh : null;
        if (h != null && !h.canHarvest(tool, victim)) return false;
        SoulSources.Entry entry = SoulSources.lookup(victim);
        if (entry == null) return false;

        double chance = entry.chance() * (h != null ? h.soulChanceMultiplier(tool) : 1.0f)
                + EnchantmentHelper.getLooting(player) * AltarConfig.get().lootingChanceBonus;
        chance = Math.max(0.0, Math.min(0.95, chance)); // never a guaranteed drop
        if (player.getRandom().nextDouble() >= chance) return false;

        SoulType type = SoulTypes.getOrUnknown(entry.soul());
        SoulHarvestEvents.Result result = SoulHarvestEvents.MODIFY.invoker().modify(player, victim, tool, new SoulHarvestEvents.Result(type, entry.amount()));
        if (result == null || result.amount() <= 0) return false;

        player.getInventory().offerOrDrop(SoulEssenceItem.create(result.type(), result.amount()));
        playExtractEffect(world, victim, player);
        player.sendMessage(Text.translatable("message.learningbook.altar.harvest", Text.translatable(result.type().translationKey())), true);
        if (h != null) h.onSoulsHarvested(tool, player, victim, result.type(), result.amount());
        return true;
    }

    private static void playExtractEffect(ServerWorld world, LivingEntity from, ServerPlayerEntity to) {
        double x0 = from.getX(), y0 = from.getBodyY(0.5), z0 = from.getZ();
        double x1 = to.getX(), y1 = to.getEyeY() - 0.3, z1 = to.getZ();
        for (int i = 0; i <= 12; i++) {
            double t = i / 12.0;
            world.spawnParticles(AltarParticles.SOUL_WISP, x0 + (x1 - x0) * t, y0 + (y1 - y0) * t + Math.sin(t * Math.PI) * 0.6, z0 + (z1 - z0) * t, 1, 0.05, 0.05, 0.05, 0.0);
        }
        world.playSound(null, to.getBlockPos(), AltarSounds.SOUL_EXTRACT, SoundCategory.PLAYERS, 0.8f, 0.9f + world.random.nextFloat() * 0.2f);
    }
}
