package com.sovietcars;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.ItemGroups;
import net.minecraft.server.network.ServerPlayerEntity;

public class SovietCarsMod implements ModInitializer {
    public static final String MOD_ID = "sovietcars";

    @Override
    public void onInitialize() {
        ModItems.init();
        ModSounds.init();
        VehicleManager.init();

        // Книга-посібник при першому вході у світ
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            if (!player.getCommandTags().contains("sc_book_given")) {
                player.addCommandTag("sc_book_given");
                player.giveItemStack(GuideBook.create());
            }
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(ModItems.VAZ_KEY);
            for (net.minecraft.item.Item car : ModItems.CARS) {
                entries.add(car);
            }
        });
    }
}
