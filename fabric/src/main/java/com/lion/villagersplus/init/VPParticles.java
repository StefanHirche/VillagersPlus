package com.lion.villagersplus.init;

import com.lion.villagersplus.platform.RegistryHelper;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;


public class VPParticles {

    public static final SimpleParticleType EXPERIENCE_PARTICLE = FabricParticleTypes.simple();
    public static final SimpleParticleType BUBBLE_PARTICLE = FabricParticleTypes.simple();


    static {
        RegistryHelper.registerParticleType("experience_particle", EXPERIENCE_PARTICLE);
        RegistryHelper.registerParticleType("bubble_particle", BUBBLE_PARTICLE);
    }

    public static void init() {

    }
}
