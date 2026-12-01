package com.example.learningbook.altar;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;

public final class AltarSounds {
    private AltarSounds() {}

    public static final SoundEvent ALTAR_DEPOSIT = SoundEvent.of(AltarModule.id("altar_deposit"));
    public static final SoundEvent ALTAR_WITHDRAW = SoundEvent.of(AltarModule.id("altar_withdraw"));
    public static final SoundEvent ALTAR_TIER_UP = SoundEvent.of(AltarModule.id("altar_tier_up"));
    public static final SoundEvent ALTAR_AMBIENT = SoundEvent.of(AltarModule.id("altar_ambient"));
    public static final SoundEvent ALTAR_INFLUENCE = SoundEvent.of(AltarModule.id("altar_influence"));
    public static final SoundEvent SOUL_EXTRACT = SoundEvent.of(AltarModule.id("soul_extract"));

    public static void register() {
        for (SoundEvent e : new SoundEvent[]{ALTAR_DEPOSIT, ALTAR_WITHDRAW, ALTAR_TIER_UP, ALTAR_AMBIENT, ALTAR_INFLUENCE, SOUL_EXTRACT}) {
            Registry.register(Registries.SOUND_EVENT, e.getId(), e);
        }
    }
}
