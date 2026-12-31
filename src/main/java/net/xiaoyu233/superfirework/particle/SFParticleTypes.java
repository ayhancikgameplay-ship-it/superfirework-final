package net.xiaoyu233.superfirework.particle;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.xiaoyu233.superfirework.Superfirework;

public class SFParticleTypes {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, Superfirework.MOD_ID);
    public static final RegistryObject<SimpleParticleType> SUPER_FIREWORK =
            PARTICLE_TYPES.register("super_firework", () -> new SimpleParticleType(false) {});
}
