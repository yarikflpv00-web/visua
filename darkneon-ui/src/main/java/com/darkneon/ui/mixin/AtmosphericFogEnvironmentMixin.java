package com.darkneon.ui.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AtmosphericFogEnvironment.class)
public abstract class AtmosphericFogEnvironmentMixin {

    @Shadow
    private float rainFogMultiplier;

    @Inject(method = "setupFog", at = @At("TAIL"))
    private void dnWeatherFog(FogData fogData, Camera camera, ClientLevel level, float f, DeltaTracker deltaTracker, CallbackInfo ci) {
        float rain = Math.min(1.0F, this.rainFogMultiplier * 1.5F);
        if (rain > 0.01F) {
            fogData.environmentalStart = Math.max(6.0F, fogData.environmentalStart - 30.0F * rain);
            fogData.environmentalEnd = Math.max(64.0F, fogData.environmentalEnd * (1.0F - 0.30F * rain));
        }
    }

    @Inject(method = "getBaseColor", at = @At("RETURN"), cancellable = true)
    private void dnFogColor(ClientLevel level, Camera camera, int i, float f, CallbackInfoReturnable<Integer> cir) {
        float rain = level.getRainLevel(f);
        float thunder = level.getThunderLevel(f);
        float w = Math.min(1.0F, rain * 1.2F);
        if (w > 0.01F) {
            int c = cir.getReturnValue();
            int r = (c >> 16) & 255;
            int g = (c >> 8) & 255;
            int b = c & 255;
            r = (int) (r * (1.0F - 0.18F * w - 0.12F * thunder));
            g = (int) (g * (1.0F - 0.14F * w - 0.10F * thunder));
            b = (int) (b * (1.0F - 0.08F * w));
            cir.setReturnValue((c & 0xFF000000) | (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b));
        }
    }
}
