package net.xiaoyu233.superfirework.mixin.client;

import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ParticleEngine.class)
public class ParticleManagerMixin {
    // Raises the per-render-type particle limit. The constant sits in a lambda, hence "*".
    @ModifyConstant(method = "*", constant = @Constant(intValue = 16384))
    private static int superfirework$modifyParticleMax(int original) {
        return 32768;
    }
}
