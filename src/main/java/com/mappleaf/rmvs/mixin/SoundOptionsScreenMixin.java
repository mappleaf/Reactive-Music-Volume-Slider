package com.mappleaf.rmvs.mixin;

import com.mappleaf.rmvs.Config;
import com.mappleaf.rmvs.VolumeMapping;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundOptionsScreen.class)
public abstract class SoundOptionsScreenMixin {
    @Inject(method = "addOptions", at = @At("TAIL"))
    private void rmvs$addReactiveMusicVolume(CallbackInfo ci) {
        OptionInstance<Double> volumeOption = new OptionInstance<>(
            "options.rmvs.reactive_music_volume",
            OptionInstance.cachedConstantTooltip(Component.translatable("options.rmvs.reactive_music_volume.tooltip")),
            (caption, value) -> Component.translatable(
                "options.generic_value", caption, Component.literal(Mth.floor(value * 100.0 + 0.5) + "%")
            ),
            OptionInstance.UnitDouble.INSTANCE.xmap(VolumeMapping::toGain, VolumeMapping::toPosition),
            Config.volume,
            Config::setVolume
        );
        ((OptionsSubScreenAccessor) (Object) this).rmvs$getOptionsList().addBig(volumeOption);
    }
}
