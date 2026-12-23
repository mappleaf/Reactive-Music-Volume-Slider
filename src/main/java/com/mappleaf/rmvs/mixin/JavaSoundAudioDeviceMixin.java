package com.mappleaf.rmvs.mixin;

import com.mappleaf.rmvs.Config;
import com.mappleaf.rmvs.PcmNormalizer;
import javax.sound.sampled.AudioFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "rm_javazoom.jl.player.JavaSoundAudioDevice", remap = false)
public abstract class JavaSoundAudioDeviceMixin {
    @Shadow(remap = false)
    private AudioFormat fmt;

    @Unique
    private final PcmNormalizer rmvs$normalizer = new PcmNormalizer();

    @Inject(method = "open(Ljavax/sound/sampled/AudioFormat;)V", at = @At("HEAD"), remap = false)
    private void rmvs$resetOnOpen(AudioFormat format, CallbackInfo ci) {
        rmvs$normalizer.reset();
    }

    @Inject(method = "closeImpl()V", at = @At("HEAD"), remap = false)
    private void rmvs$resetOnClose(CallbackInfo ci) {
        rmvs$normalizer.reset();
    }

    @Inject(method = "writeImpl([SII)V", at = @At("HEAD"), remap = false)
    private void rmvs$processDecodedAudio(short[] samples, int offset, int length, CallbackInfo ci) {
        double volume = Config.volume;
        boolean normalization = Config.normalizationEnabled;
        if (!Double.isFinite(volume) || volume < 0.0 || volume > 3.0) {
            volume = 1.0;
            normalization = true;
        }

        AudioFormat format = fmt;
        double sampleRate = format == null ? 44_100.0 : format.getSampleRate();
        int channels = format == null ? 2 : format.getChannels();
        rmvs$normalizer.process(samples, offset, length, sampleRate, channels, volume, normalization);
    }
}
