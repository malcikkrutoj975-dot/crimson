package com.example.crimsonstorm.sound;

import com.example.crimsonstorm.CrimsonStormMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class CrimsonSounds {
    public static final SoundEvent SANDEVISTAN_PULSE = register("sandevistan_pulse");
    public static final SoundEvent CYBER_SLASH = register("cyber_slash");
    public static final SoundEvent REDLINE_SURGE = register("redline_surge");
    public static final SoundEvent CRIMSON_IMPACT = register("crimson_impact");

    private static SoundEvent register(String name) {
        Identifier id = Identifier.of(CrimsonStormMod.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void init() {
        // Ensures static class fields are registered
    }
}
