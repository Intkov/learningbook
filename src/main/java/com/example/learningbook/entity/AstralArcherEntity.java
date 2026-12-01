package com.example.learningbook.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.world.World;

/** Астральный лучник — дальний бой (скелет с луком), обитает в измерении Астрал. */
public class AstralArcherEntity extends SkeletonEntity {
    public AstralArcherEntity(EntityType<? extends AstralArcherEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return SkeletonEntity.createAbstractSkeletonAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 36.0);
    }
}
