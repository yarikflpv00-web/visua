package com.darkneon.ui.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    @Shadow
    protected float rainLevel;

    @Shadow
    protected float thunderLevel;

    @Redirect(method = "advanceWeatherCycle", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F", ordinal = 0))
    private float dnThunderTarget(float value, float min, float max) {
        ServerLevel level = (ServerLevel) (Object) this;
        boolean thundering = level.getLevelData().isThundering();
        float target = thundering ? 0.55F + 0.45F * this.dnNoise(level) : 0.0F;
        float diff = target - this.thunderLevel;
        float step = Math.min(Math.abs(diff), diff > 0.0F ? 0.004F : 0.006F);
        return this.thunderLevel + Math.signum(diff) * step;
    }

    @Redirect(method = "advanceWeatherCycle", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F", ordinal = 1))
    private float dnRainTarget(float value, float min, float max) {
        ServerLevel level = (ServerLevel) (Object) this;
        boolean raining = level.getLevelData().isRaining();
        float target = raining ? 0.30F + 0.70F * this.dnNoise(level) : 0.0F;
        float diff = target - this.rainLevel;
        float step = Math.min(Math.abs(diff), diff > 0.0F ? 0.0035F : 0.006F);
        return this.rainLevel + Math.signum(diff) * step;
    }

    private float dnNoise(ServerLevel level) {
        double day = level.getLevelData().getGameTime() / 24000.0;
        double seed = Math.floorMod(level.getSeed(), 65536L);
        double v = 0.5 + 0.28 * Math.sin(day * 0.83 + seed * 0.013) + 0.22 * Math.sin(day * 2.17 + seed * 0.031 + 1.7);
        return Mth.clamp((float) v, 0.0F, 1.0F);
    }
}
