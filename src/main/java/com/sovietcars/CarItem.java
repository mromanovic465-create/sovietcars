package com.sovietcars;

import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;

/** Предмет-машина: ПКМ по землі ставить її. */
public class CarItem extends Item {
    private final VehicleTypes.VehicleType type;

    public CarItem(Settings settings, VehicleTypes.VehicleType type) {
        super(settings);
        this.type = type;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getWorld() instanceof ServerWorld world && context.getPlayer() != null) {
            Vec3d hit = context.getHitPos();
            VehicleManager.spawn(world, hit.x, hit.y, hit.z, context.getPlayer().getYaw(), type);
            if (!context.getPlayer().isCreative()) {
                context.getStack().decrement(1);
            }
        }
        return ActionResult.SUCCESS;
    }
}
