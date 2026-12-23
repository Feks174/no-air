package com.dontbreathe.mechanism;

import net.minecraft.world.entity.player.Player;

public class TemperatureModifier {
    // In cold biomes the spores spread worse: infection takes longer (factor < 1 = slower)
    public static double infectionSpeedFactor(Player player) {
        float temperature = player.level()
                .getBiome(player.blockPosition()).value().getBaseTemperature();

        if (temperature <= 0.2f) return 0.5; // 6 days instead of 3 in ice/snow biomes
        if (temperature < 0.8f) return 0.75;
        return 1.0;
    }

    public static double sporeRadiusFactor(Player player) {
        float temperature = player.level()
                .getBiome(player.blockPosition()).value().getBaseTemperature();

        return temperature <= 0.2f ? 0.6 : 1.0; // smaller clouds in cold biomes
    }
}
