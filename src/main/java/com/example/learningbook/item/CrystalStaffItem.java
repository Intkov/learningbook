package com.example.learningbook.item;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * Кристальный посох.
 * ПКМ — «Звёздный луч»: бьёт первую цель на линии взгляда (до 24 блоков), 7 магического урона.
 * Shift+ПКМ — «Астральный импульс»: оглушает и подсвечивает врагов в радиусе 5 блоков.
 */
public class CrystalStaffItem extends Item {
    private static final double RANGE = 24.0;
    private static final float BEAM_DAMAGE = 7.0f;

    public CrystalStaffItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (player.getItemCooldownManager().isCoolingDown(this)) {
            return TypedActionResult.fail(stack);
        }
        if (world.isClient) {
            return TypedActionResult.success(stack);
        }
        ServerWorld server = (ServerWorld)world;
        if (player.isSneaking()) {
            pulse(server, player);
            player.getItemCooldownManager().set(this, 60);
        } else {
            beam(server, player);
            player.getItemCooldownManager().set(this, 25);
        }
        stack.damage(1, player, p -> p.sendToolBreakStatus(hand));
        return TypedActionResult.consume(stack);
    }

    private static void beam(ServerWorld world, PlayerEntity player) {
        Vec3d start = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0f);
        Vec3d end = start.add(look.multiply(RANGE));
        BlockHitResult block = world.raycast(new RaycastContext(start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
        double dist = block.getType() == HitResult.Type.MISS ? RANGE : block.getPos().distanceTo(start);
        Vec3d stop = start.add(look.multiply(dist));
        Box box = player.getBoundingBox().stretch(look.multiply(dist)).expand(1.0);
        EntityHitResult hit = ProjectileUtil.raycast(player, start, stop, box, e -> !e.isSpectator() && e.canHit() && e != player, dist * dist);
        if (hit != null) {
            stop = hit.getPos();
            dist = start.distanceTo(stop);
        }
        for (double d = 0.8; d < dist; d += 0.5) {
            Vec3d p = start.add(look.multiply(d));
            world.spawnParticles(ParticleTypes.END_ROD, p.x, p.y - 0.15, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            if (((int)(d * 2)) % 4 == 0) {
                world.spawnParticles(ParticleTypes.WITCH, p.x, p.y - 0.15, p.z, 1, 0.05, 0.05, 0.05, 0.0);
            }
        }
        world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.PLAYERS, 1.0f, 1.4f);
        if (hit != null) {
            Entity target = hit.getEntity();
            DamageSource source = world.getDamageSources().indirectMagic(player, player);
            if (target.damage(source, BEAM_DAMAGE) && target instanceof LivingEntity) {
                world.spawnParticles(ParticleTypes.ENCHANTED_HIT, stop.x, stop.y, stop.z, 12, 0.3, 0.3, 0.3, 0.2);
                net.minecraft.enchantment.EnchantmentHelper.onTargetDamaged(player, target);
            }
        }
    }

    private static void pulse(ServerWorld world, PlayerEntity player) {
        List<LivingEntity> near = world.getEntitiesByClass(LivingEntity.class, player.getBoundingBox().expand(5.0), e -> e != player && e.isAlive() && e instanceof Monster);
        for (LivingEntity e : near) {
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 120, 0));
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 1));
            e.damage(world.getDamageSources().indirectMagic(player, player), 3.0f);
        }
        world.spawnParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 60, 2.5, 0.8, 2.5, 0.05);
        world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, SoundCategory.PLAYERS, 1.2f, 0.6f);
    }
}
