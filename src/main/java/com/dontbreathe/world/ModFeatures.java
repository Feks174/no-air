package com.dontbreathe.world;

import com.dontbreathe.DontBreatheMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModFeatures {
    public static void init() {
        // Forces class loading during mod construction so DeferredRegister entries register in time.
    }

    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> GRAVEYARD =
            DontBreatheMod.FEATURES.register("graveyard",
                    () -> new GraveyardFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> HIGHWAY_WRECK =
            DontBreatheMod.FEATURES.register("highway_wreck",
                    () -> new HighwayWreckFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> SETTLEMENT =
            DontBreatheMod.FEATURES.register("settlement",
                    () -> new SettlementFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> MOSCOW_RUIN =
            DontBreatheMod.FEATURES.register("moscow_ruin",
                    () -> new MoscowRuinFeature(NoneFeatureConfiguration.CODEC));
}
