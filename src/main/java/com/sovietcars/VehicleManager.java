package com.sovietcars;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Керує машинами. Машина = 3 сутності:
 *  - item_display з 3D-моделлю кузова (з салоном)
 *  - item_display з кермом (крутиться)
 *  - невидима підставка-сидіння, на якій їде гравець
 * Фізика (рух, повороти, зіткнення) рахується тут, на сервері.
 */
public class VehicleManager {
    // Якщо машина їде задом наперед або моделька повернута не туди - змінити на 180.0f
    public static final float MODEL_YAW_OFFSET = 0.0f;

    private static final double MAX_REVERSE = 0.28; // макс. швидкість назад

    private static final String TAG_BODY = "dsw_body";
    private static final List<Vehicle> VEHICLES = new ArrayList<>();

    public static class Vehicle {
        VehicleTypes.VehicleType type;
        ServerWorld world;
        UUID body, wheel, seat;
        double x, y, z;
        float yaw;
        double speed, vy;
        boolean engine;
        float steerDeg, sentSteer = 999f;
        int tickCounter;
        double lastX = Double.NaN, lastY, lastZ;
        float lastYaw;
    }

    public static void init() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity.getCommandTags().contains(TAG_BODY)) {
                register(entity, world);
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
            if (entity.getCommandTags().contains(TAG_BODY)) {
                VEHICLES.removeIf(v -> v.body.equals(entity.getUuid()));
            }
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> VEHICLES.clear());
        ServerTickEvents.END_SERVER_TICK.register(VehicleManager::tick);
    }

    // ---------- створення ----------

    private static String f(double v) {
        return String.format(Locale.ROOT, "%.3f", v);
    }

    private static String uuidNbt(UUID u) {
        long m = u.getMostSignificantBits(), l = u.getLeastSignificantBits();
        return "[I;" + (int) (m >> 32) + "," + (int) m + "," + (int) (l >> 32) + "," + (int) l + "]";
    }

    private static void cmd(ServerWorld w, String command) {
        MinecraftServer s = w.getServer();
        s.getCommandManager().executeWithPrefix(s.getCommandSource().withWorld(w).withSilent(), command);
    }

    public static void spawn(ServerWorld w, double x, double y, double z, float yaw, VehicleTypes.VehicleType type) {
        UUID body = UUID.randomUUID(), wheel = UUID.randomUUID(), seat = UUID.randomUUID();
        float ey = yaw + MODEL_YAW_OFFSET;

        cmd(w, "summon minecraft:armor_stand " + f(x) + " " + f(y + type.seatY()) + " " + f(z)
                + " {UUID:" + uuidNbt(seat) + ",Tags:[\"dsw_seat\"],Invisible:1b,NoGravity:1b,Marker:1b,Silent:1b,Invulnerable:1b}");

        cmd(w, "summon minecraft:item_display " + f(x) + " " + f(y + 1.0) + " " + f(z)
                + " {UUID:" + uuidNbt(wheel) + ",Tags:[\"dsw_wheel\"],Rotation:[" + f(ey) + "f,0f],teleport_duration:1,"
                + "item_display:\"none\",item:{id:\"minecraft:stick\",count:1,components:{\"minecraft:item_model\":\"sovietcars:vaz_wheel\"}},"
                + "transformation:{translation:[0f,0f,0f],left_rotation:[0f,0f,0f,1f],scale:[" + f(type.wheelScale()) + "f," + f(type.wheelScale()) + "f," + f(type.wheelScale()) + "f],right_rotation:[0f,0f,0f,1f]},"
                + "view_range:3f,interpolation_duration:2}");

        cmd(w, "summon minecraft:item_display " + f(x) + " " + f(y) + " " + f(z)
                + " {UUID:" + uuidNbt(body) + ",Tags:[\"dsw_body\",\"dsw_t:" + type.id() + "\",\"dsw_w:" + wheel + "\",\"dsw_s:" + seat + "\"],"
                + "Rotation:[" + f(ey) + "f,0f],teleport_duration:1,item_display:\"none\","
                + "item:{id:\"minecraft:stick\",count:1,components:{\"minecraft:item_model\":\"sovietcars:body_" + type.id() + "\"}},"
                + "transformation:{translation:[0f," + f(type.scale() * 0.5f) + "f,0f],left_rotation:[0f,0f,0f,1f],scale:[" + f(type.scale()) + "f," + f(type.scale()) + "f," + f(type.scale()) + "f],right_rotation:[0f,0f,0f,1f]},"
                + "view_range:3f}");
    }

    private static void register(Entity e, ServerWorld w) {
        for (Vehicle v : VEHICLES) {
            if (v.body.equals(e.getUuid())) return;
        }
        Vehicle v = new Vehicle();
        v.world = w;
        v.body = e.getUuid();
        for (String t : e.getCommandTags()) {
            try {
                if (t.startsWith("dsw_w:")) v.wheel = UUID.fromString(t.substring(6));
                if (t.startsWith("dsw_s:")) v.seat = UUID.fromString(t.substring(6));
                if (t.startsWith("dsw_t:")) v.type = VehicleTypes.byId(t.substring(6));
            } catch (IllegalArgumentException ignored) {
            }
        }
        if (v.wheel == null || v.seat == null || v.type == null) return;
        v.x = e.getX();
        v.y = e.getY();
        v.z = e.getZ();
        v.yaw = e.getYaw() - MODEL_YAW_OFFSET;
        VEHICLES.add(v);
    }

    // ---------- ключ ----------

    public static void onKeyUse(ServerPlayerEntity p) {
        ServerWorld w = p.getCommandSource().getWorld();

        Entity ride = p.getVehicle();
        if (ride != null) {
            for (Vehicle v : VEHICLES) {
                if (v.seat.equals(ride.getUuid())) {
                    v.engine = !v.engine;
                    if (v.engine) {
                        w.playSound(null, v.x, v.y, v.z, ModSounds.ENGINE_START, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                        p.sendMessage(Text.literal("§aДвигун заведено"), true);
                    } else {
                        p.sendMessage(Text.literal("§7Двигун заглушено"), true);
                    }
                    return;
                }
            }
        }

        Vehicle near = null;
        double best = 6.0 * 6.0;
        for (Vehicle v : VEHICLES) {
            if (v.world != w) continue;
            double dx = v.x - p.getX(), dy = v.y - p.getY(), dz = v.z - p.getZ();
            double d = dx * dx + dy * dy + dz * dz;
            if (d < best) {
                best = d;
                near = v;
            }
        }
        if (near == null) {
            p.sendMessage(Text.literal("§cПоруч немає машини"), true);
            return;
        }

        if (p.isSneaking()) {
            // Shift + ПКМ ключем: забрати машину назад у інвентар
            removeVehicle(near);
            p.giveItemStack(new ItemStack(ModItems.CARS.get(VehicleTypes.indexOf(near.type))));
            p.sendMessage(Text.literal("§eМашину забрано в інвентар"), true);
            return;
        }

        cmd(w, "ride @e[uuid=" + p.getUuid() + ",limit=1] mount @e[uuid=" + near.seat + ",limit=1]");
        p.sendMessage(Text.literal("§eПКМ ключем ще раз - завести двигун. Shift - вийти"), true);
    }

    private static void removeVehicle(Vehicle v) {
        for (UUID id : new UUID[]{v.body, v.wheel, v.seat}) {
            Entity e = v.world.getEntity(id);
            if (e != null) e.discard();
        }
        VEHICLES.remove(v);
    }

    // ---------- фізика ----------

    private static void tick(MinecraftServer server) {
        if (VEHICLES.isEmpty()) return;
        for (Vehicle v : new ArrayList<>(VEHICLES)) {
            try {
                tickVehicle(v);
            } catch (Exception ignored) {
            }
        }
    }

    private static boolean freeAt(Vehicle v, double x, double y, double z, double fx, double fz) {
        ServerWorld w = v.world;
        double hw = v.type.halfW();
        for (double o : v.type.coll()) {
            double cx = x + fx * o, cz = z + fz * o;
            Box b = new Box(cx - hw, y + 0.02, cz - hw, cx + hw, y + v.type.height(), cz + hw);
            if (!w.isSpaceEmpty(b)) return false;
        }
        return true;
    }

    private static void tickVehicle(Vehicle v) {
        ServerWorld w = v.world;
        Entity body = w.getEntity(v.body);
        Entity seat = w.getEntity(v.seat);
        if (body == null || seat == null) return;
        Entity wheel = w.getEntity(v.wheel);

        ServerPlayerEntity driver = seat.getFirstPassenger() instanceof ServerPlayerEntity p ? p : null;
        if (driver == null) v.engine = false;

        boolean fw = false, bw = false, brake = false;
        float steerIn = 0f; // праворуч +, ліворуч -
        if (driver != null && v.engine) {
            var in = driver.getPlayerInput();
            fw = in.forward();
            bw = in.backward();
            brake = in.jump();
            steerIn = (in.right() ? 1f : 0f) - (in.left() ? 1f : 0f);
        }

        // швидкість
        if (fw) {
            v.speed = Math.min(v.type.maxSpeed(), v.speed + v.type.accel() * (1.0 - 0.5 * v.speed / v.type.maxSpeed()));
        } else if (bw) {
            if (v.speed > 0.02) v.speed -= 0.05;
            else v.speed = Math.max(-MAX_REVERSE, v.speed - 0.012);
        } else {
            v.speed *= 0.985;
            if (Math.abs(v.speed) < 0.003) v.speed = 0;
        }
        if (brake) v.speed *= 0.85;
        if (driver == null) v.speed *= 0.9;

        // миттєвий поворот
        double absSp = Math.abs(v.speed);
        float rate = (float) (v.type.turn() - 1.6 * Math.min(1.0, absSp / v.type.maxSpeed()));
        float turn = steerIn * rate * (float) Math.min(1.0, absSp / 0.15);
        v.yaw += (v.speed >= 0 ? turn : -turn);

        double rad = Math.toRadians(v.yaw);
        double fx = -Math.sin(rad), fz = Math.cos(rad);
        double lx = Math.cos(rad), lz = Math.sin(rad);

        // горизонтальний рух зі зіткненнями та підйомом на плити
        double dx = fx * v.speed, dz = fz * v.speed;
        if (absSp > 0.0005) {
            double nx = v.x + dx, nz = v.z + dz;
            if (freeAt(v, nx, v.y, nz, fx, fz)) {
                v.x = nx;
                v.z = nz;
            } else if (freeAt(v, nx, v.y + 0.55, nz, fx, fz)) {
                v.x = nx;
                v.z = nz;
                v.y += 0.55;
            } else if (freeAt(v, nx, v.y, v.z, fx, fz)) {
                v.x = nx;
            } else if (freeAt(v, v.x, v.y, nz, fx, fz)) {
                v.z = nz;
            } else {
                v.speed *= -0.2;
            }
        }

        // гравітація
        v.vy = Math.max(-1.5, v.vy - 0.08);
        double ny = v.y + v.vy;
        if (freeAt(v, v.x, ny, v.z, fx, fz)) {
            v.y = ny;
        } else {
            int n = (int) Math.ceil(Math.abs(v.vy) / 0.05);
            for (int i = 0; i < n; i++) {
                if (freeAt(v, v.x, v.y - 0.05, v.z, fx, fz)) v.y -= 0.05;
                else break;
            }
            v.vy = 0;
        }

        if (v.y < -70) {
            removeVehicle(v);
            return;
        }

        // позиції сутностей
        pose(body, v.x, v.y, v.z, v.yaw + MODEL_YAW_OFFSET, v);
        VehicleTypes.VehicleType ty = v.type;
        seat.setPosition(v.x + lx * ty.seatLat() + fx * ty.seatZ(), v.y + ty.seatY(), v.z + lz * ty.seatLat() + fz * ty.seatZ());
        if (wheel != null) {
            wheel.setPosition(v.x + lx * ty.seatLat() + fx * (ty.seatZ() + ty.wheelDist()), v.y + ty.wheelY(), v.z + lz * ty.seatLat() + fz * (ty.seatZ() + ty.wheelDist()));
            wheel.setYaw(v.yaw + MODEL_YAW_OFFSET);
        }

        // кермо
        v.steerDeg = steerIn * 90f;
        if (Math.abs(v.steerDeg - v.sentSteer) > 1f) {
            v.sentSteer = v.steerDeg;
            double half = Math.toRadians(v.steerDeg) / 2.0;
            cmd(w, "data merge entity @e[uuid=" + v.wheel + ",limit=1] {transformation:{right_rotation:[0f,0f,"
                    + f(Math.sin(half)) + "f," + f(Math.cos(half)) + "f]},start_interpolation:0,interpolation_duration:2}");
        }

        // звук і спідометр
        v.tickCounter++;
        if (v.engine) {
            if (v.tickCounter % 10 == 0) {
                float pitch = (float) (0.6 + Math.min(1.0, absSp / v.type.maxSpeed()) * 1.1);
                w.playSound(null, v.x, v.y, v.z, ModSounds.ENGINE, SoundCategory.NEUTRAL, 0.9F, pitch);
            }
        }
        if (driver != null && v.tickCounter % 4 == 0) {
            int kmh = (int) Math.round(absSp * 72.0);
            driver.sendMessage(Text.literal("§e" + kmh + " км/год   " + (v.engine ? "§aдвигун ввімкнено" : "§7двигун вимкнено")), true);
        }
    }

    private static void pose(Entity e, double x, double y, double z, float yaw, Vehicle v) {
        if (!Double.isNaN(v.lastX) && v.lastX == x && v.lastY == y && v.lastZ == z && v.lastYaw == yaw) return;
        e.setPosition(x, y, z);
        e.setYaw(yaw);
        v.lastX = x;
        v.lastY = y;
        v.lastZ = z;
        v.lastYaw = yaw;
    }
}
