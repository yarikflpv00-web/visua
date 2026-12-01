package com.darkneon.ui.mixin;

import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Level.class)
public interface LevelAccessor {

    @Accessor("rainLevel")
    float dnGetRainLevel();

    @Accessor("thunderLevel")
    float dnGetThunderLevel();
}
