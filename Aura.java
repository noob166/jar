package com.bloxfruits;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public final class Aura {
    public static void tick(ServerPlayerEntity p, FruitType f, int tick) {
        ServerWorld w = p.getServerWorld();
        var r = w.getRandom();
        double yaw = Math.toRadians(p.bodyYaw);
        Vec3d back = new Vec3d(Math.sin(yaw), 0, -Math.cos(yaw));
        Vec3d side = new Vec3d(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3d base = p.getPos().add(0, 0.95, 0);
        if (f == FruitType.KITSUNE) {
            if (tick % 2 == 0) {
                for (int j = 0; j < 3; j++) {
                    int i = r.nextInt(9);
                    Vec3d d = back.rotateY((float) ((i - 4) * 0.28));
                    Vec3d tip = base.add(back.multiply(0.25)).add(d.multiply(0.5 + r.nextDouble() * 0.6)).add(0, 0.35 + r.nextDouble() * 0.6, 0);
                    Fx.puff(w, ModParticles.AZURE_FLAME, tip, 1, 0.06, 0.01);
                    if (r.nextFloat() < 0.25f) Fx.dir(w, ModParticles.AZURE_SPARK, tip, new Vec3d(0, 0.06, 0));
                }
            }
            if (tick % 6 == 0) {
                double a = r.nextDouble() * Math.PI * 2;
                Fx.dir(w, ModParticles.AZURE_FLAME, p.getPos().add(Math.cos(a) * 0.9, 0.1, Math.sin(a) * 0.9), new Vec3d(0, 0.05, 0));
            }
        } else if (f == FruitType.DRAGON) {
            if (tick % 2 == 0) {
                for (int j = 0; j < 2; j++) {
                    double sg = r.nextBoolean() ? 1 : -1;
                    Vec3d pt = base.add(0, 0.5, 0).add(back.multiply(0.35)).add(side.multiply(sg * (0.4 + r.nextDouble() * 1.7)));
                    Fx.dir(w, ModParticles.DRAGON_EMBER, pt, new Vec3d(0, 0.04 + r.nextDouble() * 0.04, 0));
                }
                if (r.nextFloat() < 0.4f)
                    Fx.puff(w, ModParticles.DRAGON_FLAME, base.add(back.multiply(0.6)), 1, 0.15, 0.01);
            }
        }
    }

    /** Big burst when a fruit is eaten. */
    public static void awaken(ServerPlayerEntity p, FruitType f) {
        ServerWorld w = p.getServerWorld();
        var main = f == FruitType.KITSUNE ? ModParticles.AZURE_FLAME : ModParticles.DRAGON_FLAME;
        var sec = f == FruitType.KITSUNE ? ModParticles.AZURE_SPARK : ModParticles.DRAGON_EMBER;
        Vec3d c = p.getPos().add(0, 1, 0);
        w.playSound(null, p.getX(), p.getY(), p.getZ(), f == FruitType.KITSUNE ? SoundEvents.ENTITY_FOX_SCREECH : SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.PLAYERS, 1f, 1.2f);
        Fx.sphere(w, main, c, 80, 0.5);
        Fx.sphere(w, sec, c, 40, 0.7);
        for (int k = 0; k < 4; k++) {
            final double rr = 0.4 + k * 0.25;
            Tasks.delay(k * 3, () -> Fx.ring(w, main, p.getPos().add(0, 0.2, 0), 0.6, 36, rr));
        }
        int[] t = {0};
        Tasks.add(s -> {
            for (int i = 0; i < 6; i++) {
                double a = w.getRandom().nextDouble() * Math.PI * 2;
                Fx.dir(w, main, p.getPos().add(Math.cos(a) * 1.0, 0, Math.sin(a) * 1.0), new Vec3d(0, 0.35, 0));
            }
            return ++t[0] > 14;
        });
    }
}
