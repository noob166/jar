package com.bloxfruits;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Server-side projectile made only of ticks + particles (no entity needed). */
public final class Proj implements Tasks.Task {
    public interface Trail { void run(ServerWorld w, Vec3d pos, Vec3d vel, int age); }
    public interface Impact { void run(ServerWorld w, Vec3d pos); }

    public final ServerPlayerEntity owner;
    public Vec3d pos, vel;
    public int life = 40;
    public double radius = 1.0;
    public boolean pierce = false;
    public float damage = 0;
    public int fire = 0;
    public Trail trail;
    public Impact impact;
    private int age = 0;
    private final Set<UUID> hit = new HashSet<>();

    public Proj(ServerPlayerEntity owner, Vec3d pos, Vec3d vel) {
        this.owner = owner; this.pos = pos; this.vel = vel;
    }

    @Override
    public boolean tick(MinecraftServer s) {
        if (owner.isRemoved()) return true;
        ServerWorld w = owner.getServerWorld();
        if (age++ >= life) {
            if (impact != null && !pierce) impact.run(w, pos);
            return true;
        }
        Vec3d next = pos.add(vel);
        BlockHitResult br = w.raycast(new RaycastContext(pos, next, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, owner));
        boolean blocked = br.getType() != HitResult.Type.MISS;
        Vec3d end = blocked ? br.getPos() : next;
        for (LivingEntity e : Combat.near(w, end, radius, owner)) {
            if (pierce) {
                if (hit.add(e.getUuid())) Combat.hurt(owner, e, damage, fire);
            } else {
                pos = end;
                if (impact != null) impact.run(w, pos);
                return true;
            }
        }
        if (trail != null) trail.run(w, end, vel, age);
        pos = end;
        if (blocked) {
            if (impact != null) impact.run(w, pos);
            return true;
        }
        return false;
    }
}
