package com.bloxfruits;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModParticles {
    public static final DefaultParticleType AZURE_FLAME = FabricParticleTypes.simple();
    public static final DefaultParticleType AZURE_SPARK = FabricParticleTypes.simple();
    public static final DefaultParticleType DRAGON_FLAME = FabricParticleTypes.simple();
    public static final DefaultParticleType DRAGON_EMBER = FabricParticleTypes.simple();

    public static void init() {
        reg("azure_flame", AZURE_FLAME);
        reg("azure_spark", AZURE_SPARK);
        reg("dragon_flame", DRAGON_FLAME);
        reg("dragon_ember", DRAGON_EMBER);
    }

    private static void reg(String n, DefaultParticleType t) {
        Registry.register(Registries.PARTICLE_TYPE, new Identifier(BloxFruitsMod.ID, n), t);
    }
}
