package com.sovietcars;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
    public static final SoundEvent ENGINE = register("engine");
    public static final SoundEvent ENGINE_START = register("engine_start");

    private static SoundEvent register(String name) {
        Identifier id = Identifier.of(SovietCarsMod.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void init() {
    }
}
