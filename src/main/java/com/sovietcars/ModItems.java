package com.sovietcars;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ModItems {
    public static final Item VAZ_KEY = register("vaz_key", KeyItem::new);
    /** Предмети-машини, в тому ж порядку, що й VehicleTypes.ALL */
    public static final List<Item> CARS = new ArrayList<>();

    static {
        for (VehicleTypes.VehicleType type : VehicleTypes.ALL) {
            CARS.add(register("car_" + type.id(), settings -> new CarItem(settings, type)));
        }
    }

    private static Item register(String name, Function<Item.Settings, Item> factory) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(SovietCarsMod.MOD_ID, name));
        Item.Settings settings = new Item.Settings().maxCount(1).registryKey(key);
        return Registry.register(Registries.ITEM, key, factory.apply(settings));
    }

    public static void init() {
    }
}
