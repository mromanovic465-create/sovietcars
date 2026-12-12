package com.sovietcars;

import java.util.List;

/** Усі машини мода. Дані (розміри моделі, сидіння, швидкість) згенеровані разом з моделями. */
public final class VehicleTypes {
    public record VehicleType(String id, String nameUk, String nameEn, float scale,
                              double seatLat, double seatZ, double seatY,
                              double wheelDist, double wheelY, float wheelScale,
                              double maxSpeed, double accel, double turn,
                              double[] coll, double halfW, double height) {
    }

    public static final List<VehicleType> ALL = List.of(
        new VehicleType("vaz2106", "ВАЗ-2106", "VAZ-2106", 1.8f, 0.380, -0.150, 0.150, 0.32, 0.930, 1.0f, 1.0, 0.022, 3.6, new double[]{-1.4, 0, 1.4}, 0.6, 1.3),
        new VehicleType("vaz2101", "ВАЗ-2101 «копійка»", "VAZ-2101 Kopeyka", 1.8f, 0.370, -0.180, 0.150, 0.32, 0.910, 1.0f, 0.95, 0.022, 3.6, new double[]{-1.35, 0, 1.35}, 0.6, 1.3),
        new VehicleType("moskvich412", "Москвич-412", "Moskvich-412", 1.8f, 0.370, 0.160, 0.150, 0.32, 0.950, 1.0f, 0.9, 0.022, 3.6, new double[]{-1.4, 0, 1.4}, 0.6, 1.3),
        new VehicleType("volga24", "ГАЗ-24 «Волга»", "GAZ-24 Volga", 2.0f, 0.418, -0.070, 0.150, 0.32, 0.980, 1.0f, 1.05, 0.022, 3.6, new double[]{-1.6, 0, 1.6}, 0.65, 1.3),
        new VehicleType("zaz968", "ЗАЗ-968 «Запорожець»", "ZAZ-968 Zaporozhets", 1.6f, 0.366, 0.026, 0.150, 0.32, 0.890, 1.0f, 0.8, 0.022, 3.6, new double[]{-1.2, 0, 1.2}, 0.6, 1.3),
        new VehicleType("vaz2108", "ВАЗ-2108", "VAZ-2108", 1.8f, 0.380, -0.170, 0.150, 0.32, 0.910, 1.0f, 1.1, 0.022, 3.6, new double[]{-1.3, 0, 1.3}, 0.6, 1.3),
        new VehicleType("uaz469", "УАЗ-469", "UAZ-469", 1.8f, 0.420, 0.250, 0.250, 0.36, 1.040, 1.1f, 0.8, 0.022, 3.6, new double[]{-1.4, 0, 1.4}, 0.7, 1.8),
        new VehicleType("uaz452", "УАЗ-452 «Буханка»", "UAZ-452 Bukhanka", 1.9f, 0.450, 0.050, 0.250, 0.36, 1.040, 1.1f, 0.8, 0.022, 3.6, new double[]{-1.5, 0, 1.5}, 0.75, 1.8),
        new VehicleType("paz672", "ПАЗ-672", "PAZ-672", 2.9f, 0.620, 1.950, 0.630, 0.4, 1.080, 1.3f, 0.65, 0.016, 3.0, new double[]{-2.5, -0.8, 0.8, 2.5}, 0.95, 2.2),
        new VehicleType("gaz66", "ГАЗ-66", "GAZ-66", 2.5f, 0.450, 1.450, 1.330, 0.42, 2.040, 1.3f, 0.7, 0.016, 3.0, new double[]{-2.3, -0.8, 0.8, 2.2}, 0.95, 2.2),
        new VehicleType("zil130", "ЗІЛ-130", "ZIL-130", 2.8f, 0.450, 0.850, 1.330, 0.42, 1.990, 1.3f, 0.7, 0.016, 3.0, new double[]{-2.6, -0.8, 0.8, 2.6}, 0.95, 2.2),
        new VehicleType("kamaz5511", "КамАЗ-5511", "KamAZ-5511", 3.1f, 0.500, 1.950, 1.480, 0.42, 2.190, 1.3f, 0.65, 0.016, 2.8, new double[]{-3.0, -1.5, 0, 1.5, 2.8}, 1.0, 2.2)
    );

    public static VehicleType byId(String id) {
        for (VehicleType t : ALL) {
            if (t.id().equals(id)) return t;
        }
        return null;
    }

    public static int indexOf(VehicleType type) {
        return ALL.indexOf(type);
    }
}
