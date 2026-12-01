package com.example.learningbook.altar;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class AltarParticles {
    private AltarParticles() {}

    /** Blue soul spark (sprite: textures/particle/soul_wisp.png). */
    public static final DefaultParticleType SOUL_WISP = FabricParticleTypes.simple();
    /** Red sacrifice mote (sprite: textures/particle/blood_mote.png). */
    public static final DefaultParticleType BLOOD_MOTE = FabricParticleTypes.simple();

    public static void register() {
        Registry.register(Registries.PARTICLE_TYPE, AltarModule.id("soul_wisp"), SOUL_WISP);
        Registry.register(Registries.PARTICLE_TYPE, AltarModule.id("blood_mote"), BLOOD_MOTE);
    }
}
