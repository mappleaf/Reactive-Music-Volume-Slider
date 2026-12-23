package com.mappleaf.rmvs.mixin;

import com.mappleaf.rmvs.VanillaGainMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "circuitlord.reactivemusic.PlayerThread", remap = false)
public abstract class PlayerThreadGainMixin {
    @Shadow(remap = false)
    public static volatile float gainPercentage;

    @Shadow(remap = false)
    public static float quietPercentage;

    @Shadow(remap = false)
    public static volatile float musicDiscDuckPercentage;

    @ModifyArg(
        method = "processRealGain()V",
        at = @At(
            value = "INVOKE",
            target = "Lrm_javazoom/jl/player/JavaSoundAudioDevice;setGain(F)V",
            remap = false
        ),
        index = 0,
        require = 1,
        remap = false
    )
    private float rmvs$linearizeVanillaVolume(float originalGainDb) {
        Minecraft minecraft = Minecraft.getInstance();
        double music = minecraft.options.getSoundSourceVolume(SoundSource.MUSIC);
        double master = minecraft.options.getSoundSourceVolume(SoundSource.MASTER);
        double vanillaLinear = music * master;
        return (float) VanillaGainMapping.toDecibels(
            vanillaLinear, gainPercentage, quietPercentage, musicDiscDuckPercentage
        );
    }
}
