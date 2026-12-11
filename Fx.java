package com.bloxfruits;

import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

public final class Fx {
    /** Particle with an exact velocity. */
    public static void dir(ServerWorld w, ParticleEffect e, Vec3d p, Vec3d v) {
        w.spawnParticles(e, p.x, p.y, p.z, 0, v.x, v.y, v.z, 1.0);
    }

    /** Random cloud. */
    public static void puff(ServerWorld w, ParticleEffect e, Vec3d p, int n, double spread, double speed) {
        w.spawnParticles(e, p.x, p.y, p.z, n, spread, spread, spread, speed);
    }

    public static Vec3d rand(Random r) {
        Vec3d v = new Vec3d(r.nextGaussian(), r.nextGaussian(), r.nextGaussian());
        return v.lengthSquared() < 1e-6 ? new Vec3d(0, 1, 0) : v.normalize();
    }

    public static void sphere(ServerWorld w, ParticleEffect e, Vec3d c, int n, double speed) {
        for (int i = 0; i < n; i++) dir(w, e, c, rand(w.getRandom()).multiply(speed * (0.5 + w.getRandom().nextDouble() * 0.5)));
    }

    public static void ring(ServerWorld w, ParticleEffect e, Vec3d c, double radius, int n, double outSpeed) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            Vec3d d = new Vec3d(Math.cos(a), 0, Math.sin(a));
            dir(w, e, c.add(d.multiply(radius)), d.multiply(outSpeed));
        }
    }

    public static Vec3d horiz(Vec3d v) {
        Vec3d h = new Vec3d(v.x, 0, v.z);
        return h.lengthSquared() < 1e-6 ? new Vec3d(0, 0, 1) : h.normalize();
    }

    public static Vec3d side(Vec3d d) {
        Vec3d s = d.crossProduct(new Vec3d(0, 1, 0));
        return s.lengthSquared() < 1e-6 ? new Vec3d(1, 0, 0) : s.normalize();
    }
}
