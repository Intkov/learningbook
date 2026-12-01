package com.example.learningbook.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.FishEntity;
import net.minecraft.entity.passive.SchoolingFishEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Звёздный карп — косячная рыба астральных прудов (этап 3, см. docs/CREATURES.md). Поведение как у ванильных рыб. */
public class StarCarpEntity extends SchoolingFishEntity {
    public StarCarpEntity(EntityType<? extends StarCarpEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return FishEntity.createFishAttributes();
    }

    @Override
    public int getMaxGroupSize() {
        return 5;
    }

    /** Ведро не предусмотрено (предмет «звёздная рыба» ещё не согласован). */
    @Override
    public ItemStack getBucketItem() {
        return new ItemStack(Items.WATER_BUCKET);
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        return ActionResult.PASS;
    }

    // Заглушки: ванильные звуки трески. Свои звуки — см. docs/CREATURES.md.
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_COD_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_COD_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.entity.damage.DamageSource source) {
        return SoundEvents.ENTITY_COD_HURT;
    }

    @Override
    protected SoundEvent getFlopSound() {
        return SoundEvents.ENTITY_COD_FLOP;
    }
}
