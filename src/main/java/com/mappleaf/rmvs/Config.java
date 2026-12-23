package com.mappleaf.rmvs;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

@EventBusSubscriber(modid = RMVS.MODID, value = Dist.CLIENT)
public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.DoubleValue VOLUME_VALUE = BUILDER
        .comment("Additional linear volume multiplier for Reactive Music tracks (0.0 to 3.0).")
        .defineInRange("volume", 1.0, 0.0, 3.0);

    private static final ModConfigSpec.BooleanValue NORMALIZATION_ENABLED_VALUE = BUILDER
        .comment("Normalize the average Reactive Music loudness in real time to match vanilla music volume.")
        .define("normalizationEnabled", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static volatile double volume = 1.0;
    public static volatile boolean normalizationEnabled = true;

    private Config() {
    }

    @SubscribeEvent
    static void onLoad(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) {
            return;
        }
        volume = VOLUME_VALUE.get();
        normalizationEnabled = NORMALIZATION_ENABLED_VALUE.get();
    }

    public static void setVolume(double value) {
        double clamped = Math.max(0.0, Math.min(3.0, value));
        volume = clamped;
        VOLUME_VALUE.set(clamped);
        VOLUME_VALUE.save();
    }
}
