package com.sovietcars;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Ключ запалювання: ПКМ біля машини сідає, ПКМ у машині заводить/глушить двигун. */
public class KeyItem extends Item {
    public KeyItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (user instanceof ServerPlayerEntity player) {
            VehicleManager.onKeyUse(player);
        }
        return ActionResult.SUCCESS;
    }
}
