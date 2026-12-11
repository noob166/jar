package com.bloxfruits;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class Combat {
    public static List<LivingEntity> near(ServerWorld w, Vec3d c, double r, Entity ex) {
        Box box = new Box(c.x - r - 1, c.y - r - 1, c.z - r - 1, c.x + r + 1, c.y + r + 1, c.z + r + 1);
        return w.getEntitiesByClass(LivingEntity.class, box, e -> {
            if (e == ex || !e.isAlive() || e.isSpectator()) return false;
            double rr = r + e.getWidth() * 0.5;
            return e.getPos().add(0, e.getHeight() * 0.5, 0).squaredDistanceTo(c) <= rr * rr + e.getHeight();
        });
    }

    public static void hurt(ServerPlayerEntity p, LivingEntity t, float dmg, int fireSec) {
        t.timeUntilRegen = 0;
        t.damage(p.getServerWorld().getDamageSources().playerAttack(p), dmg);
        if (fireSec > 0) t.setOnFireFor(fireSec);
    }

    public static void blast(ServerPlayerEntity p, Vec3d c, double r, float dmg, int fire, double kb) {
        ServerWorld w = p.getServerWorld();
        for (LivingEntity e : near(w, c, r, p)) {
            double d = Math.sqrt(e.squaredDistanceTo(c));
            float f = (float) (1.0 - 0.5 * Math.min(1.0, d / r));
            hurt(p, e, dmg * f, fire);
            Vec3d push = e.getPos().add(0, e.getHeight() * 0.5, 0).subtract(c);
            push = push.lengthSquared() < 1e-4 ? new Vec3d(0, 1, 0) : push.normalize();
            e.addVelocity(push.x * kb, 0.35 + kb * 0.25, push.z * kb);
            e.velocityModified = true;
        }
    }
}
