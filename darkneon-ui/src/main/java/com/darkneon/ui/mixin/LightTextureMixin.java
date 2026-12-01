package com.darkneon.ui.mixin;

import com.darkneon.ui.client.module.ModuleManager;
import com.darkneon.ui.client.module.modules.FullbrightModule;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightTexture.class)
public class LightTextureMixin {

    @Redirect(method = "updateLightTexture",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;",
                    ordinal = 2))
    private Object darkneon$fullbrightGamma(OptionInstance<Double> gamma) {
        FullbrightModule module = ModuleManager.get().get(FullbrightModule.class);
        return module.isEnabled() ? 16.0D : gamma.get();
    }
}
