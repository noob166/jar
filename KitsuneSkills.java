package com.bloxfruits;

import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class KitsuneSkills {
    static final ParticleEffect F = ModParticles.AZURE_FLAME;
    static final ParticleEffect S = ModParticles.AZURE_SPARK;

    public static boolean use(ServerPlayerEntity p, int slot, boolean tf) {
        switch (slot) {
            case 0: if (tf) barrage(p); else slash(p); return true;
            case 1: if (tf) rush(p); else agony(p); return true;
            case 2: shootFox(p, p.getRotationVec(1f), tf ? 2.0 : 1.2, tf ? 20 : 12, tf ? 8 : 5, 1.6); return true;
            case 3: toggle(p); return true;
            case 4: if (tf) flare(p); else flash(p); return true;
            default: return false;
        }
    }

    static void sound(ServerWorld w, Vec3d p, SoundEvent e, float vol, float pitch) {
        w.playSound(null, p.x, p.y, p.z, e, SoundCategory.PLAYERS, vol, pitch);
    }

    // ---------- Z : Azure Slash ----------
    static void slash(ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        sound(w, p.getPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 1.4f);
        p.swingHand(Hand.MAIN_HAND, true);
        double[] tilt = {-0.9, 0.9, 0.0};
        for (int k = 0; k < 3; k++) {
            final double tl = tilt[k];
            Tasks.delay(k * 5, () -> {
                if (!p.isAlive()) return;
                ServerWorld ww = p.getServerWorld();
                Vec3d dir = p.getRotationVec(1f);
                Vec3d start = p.getEyePos().add(dir.multiply(1.2)).subtract(0, 0.3, 0);
                sound(ww, start, SoundEvents.ENTITY_BLAZE_SHOOT, 0.6f, 1.8f);
                Proj pr = new Proj(p, start, dir.multiply(1.5));
                pr.life = 12; pr.radius = 1.8; pr.pierce = true; pr.damage = 6; pr.fire = 3;
                pr.trail = (w2, pos, vel, age) -> {
                    Vec3d d = vel.normalize();
                    Vec3d sd = Fx.side(d);
                    Vec3d ts = sd.multiply(Math.cos(tl)).add(0, Math.sin(tl), 0);
                    for (int i = -6; i <= 6; i++) {
                        double t = i / 6.0;
                        Vec3d pt = pos.add(ts.multiply(t * 2.6)).subtract(d.multiply(t * t * 1.1));
                        Fx.dir(w2, F, pt, d.multiply(0.06));
                        if (i % 3 == 0) Fx.dir(w2, S, pt, ts.multiply(t * 0.1));
                    }
                };
                Tasks.add(pr);
            });
        }
    }

    // ---------- Z (form) : Foxfire Barrage ----------
    static void barrage(ServerPlayerEntity p) {
        sound(p.getServerWorld(), p.getPos(), SoundEvents.ENTITY_FOX_SCREECH, 0.8f, 1.5f);
        for (int k = 0; k < 7; k++) {
            final int kk = k;
            Tasks.delay(k * 2, () -> {
                if (!p.isAlive()) return;
                Vec3d d = p.getRotationVec(1f).rotateY((float) ((kk - 3) * 0.15));
                shootFox(p, d, 0.8, 6, 3, 1.7);
            });
        }
    }

    // ---------- C : Fox Fire Disruption (ball) ----------
    static void shootFox(ServerPlayerEntity p, Vec3d dir, double size, float dmg, double blastR, double speed) {
        ServerWorld w = p.getServerWorld();
        sound(w, p.getPos(), SoundEvents.ENTITY_BLAZE_SHOOT, 1f, 0.8f);
        Vec3d start = p.getEyePos().add(dir.multiply(1.5)).subtract(0, 0.3, 0);
        Proj pr = new Proj(p, start, dir.multiply(speed));
        pr.life = (int) (50 / speed);
        pr.radius = 0.9 * size + 0.3;
        pr.trail = (w2, pos, vel, age) -> {
            Fx.puff(w2, F, pos, (int) (6 * size), 0.25 * size, 0.02);
            Fx.puff(w2, S, pos, 2, 0.3 * size, 0.05);
            Vec3d d = vel.normalize();
            Vec3d sd = Fx.side(d);
            Vec3d up = sd.crossProduct(d);
            for (int j = 0; j < 2; j++) {
                double a = age * 0.9 + j * Math.PI;
                Vec3d off = sd.multiply(Math.cos(a) * 0.8 * size).add(up.multiply(Math.sin(a) * 0.8 * size));
                Fx.dir(w2, F, pos.add(off), d.multiply(-0.05));
            }
        };
        pr.impact = (w2, pos) -> explode(p, pos, blastR, dmg);
        Tasks.add(pr);
    }

    static void explode(ServerPlayerEntity p, Vec3d pos, double r, float dmg) {
        ServerWorld w = p.getServerWorld();
        sound(w, pos, SoundEvents.ENTITY_GENERIC_EXPLODE, 1f, 1.5f);
        sound(w, pos, SoundEvents.ENTITY_FOX_SCREECH, 0.5f, 0.7f);
        Fx.sphere(w, F, pos, (int) (30 + r * 10), 0.15 * r);
        Fx.sphere(w, S, pos, 25, 0.12 * r);
        for (int k = 0; k < 3; k++) {
            final double rr = r * (0.35 + 0.3 * k);
            Tasks.delay(k * 3, () -> Fx.ring(w, F, pos.add(0, 0.3, 0), rr * 0.4, 28 + (int) r * 4, 0.12 * r));
        }
        Combat.blast(p, pos, r, dmg, 4, 0.9);
    }

    // ---------- X : Tails of Burning Agony ----------
    static void agony(ServerPlayerEntity p) {
        ServerWorld w0 = p.getServerWorld();
        Vec3d fwd = Fx.horiz(p.getRotationVec(1f));
        Vec3d side = Fx.side(fwd);
        sound(w0, p.getPos(), SoundEvents.ENTITY_FOX_SCREECH, 0.8f, 1.3f);
        Fruits.noFall(p, 60);
        int[] st = {0, 0};
        LivingEntity[] tgt = {null};
        Tasks.add(s -> {
            if (!p.isAlive()) return true;
            ServerWorld w = p.getServerWorld();
            int t = st[1]++;
            Vec3d pos = p.getPos().add(0, 1, 0);
            if (st[0] == 0) {
                double zig = Math.sin(t * 1.4) * 0.85;
                Vec3d v = fwd.multiply(1.25).add(side.multiply(zig));
                p.setVelocity(v.x, 0.02, v.z); p.velocityModified = true;
                Fx.puff(w, F, pos, 8, 0.35, 0.03);
                Fx.puff(w, S, pos, 3, 0.4, 0.05);
                for (LivingEntity e : Combat.near(w, pos.add(fwd.multiply(0.8)), 1.6, p)) {
                    tgt[0] = e; st[0] = 1; st[1] = 0;
                    Combat.hurt(p, e, 6, 3);
                    sound(w, pos, SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1f, 0.8f);
                    break;
                }
                return t >= 12 && st[0] == 0;
            }
            LivingEntity e = tgt[0];
            if (e == null || !e.isAlive()) return true;
            if (st[0] == 1) {
                p.setVelocity(0, 0.9, 0); p.velocityModified = true;
                e.requestTeleport(p.getX() + fwd.x, p.getY() + 0.4, p.getZ() + fwd.z);
                e.setVelocity(0, 0, 0); e.fallDistance = 0;
                for (int j = 0; j < 3; j++) {
                    double a = t * 0.8 + j * 2.09;
                    Fx.dir(w, F, pos.add(Math.cos(a) * 1.3, -0.5, Math.sin(a) * 1.3), new Vec3d(0, 0.1, 0));
                }
                Fx.puff(w, S, e.getPos().add(0, 1, 0), 2, 0.3, 0.05);
                if (st[1] >= 7) { st[0] = 2; st[1] = 0; }
                return false;
            }
            // slam
            p.setVelocity(0, -2.2, 0); p.velocityModified = true;
            e.requestTeleport(p.getX() + fwd.x * 0.6, Math.max(e.getY() - 2.0, p.getY() - 1.0), p.getZ() + fwd.z * 0.6);
            e.setVelocity(0, -2.5, 0); e.fallDistance = 0;
            Fx.puff(w, F, pos, 10, 0.4, 0.05);
            if ((p.isOnGround() && t > 1) || t > 12) {
                Vec3d c = e.getPos().add(0, 0.2, 0);
                sound(w, c, SoundEvents.ENTITY_GENERIC_EXPLODE, 1f, 1.2f);
                Fx.sphere(w, F, c, 60, 0.4);
                Fx.ring(w, F, c, 0.5, 40, 0.5);
                Fx.ring(w, S, c, 0.5, 30, 0.8);
                Combat.blast(p, c, 5, 14, 5, 1.2);
                return true;
            }
            return false;
        });
    }

    // ---------- X (form) : Kitsune Rush ----------
    static void rush(ServerPlayerEntity p) {
        Vec3d fwd = Fx.horiz(p.getRotationVec(1f));
        sound(p.getServerWorld(), p.getPos(), SoundEvents.ENTITY_FOX_SCREECH, 1f, 0.9f);
        Fruits.noFall(p, 60);
        int[] t = {0};
        Set<UUID> pulled = new HashSet<>();
        Tasks.add(s -> {
            if (!p.isAlive()) return true;
            ServerWorld w = p.getServerWorld();
            Vec3d pos = p.getPos().add(0, 1, 0);
            p.setVelocity(fwd.x * 1.9, 0.0, fwd.z * 1.9); p.velocityModified = true;
            Fx.puff(w, F, pos, 14, 0.6, 0.04);
            Fx.puff(w, S, pos, 6, 0.7, 0.08);
            for (LivingEntity e : Combat.near(w, pos, 3.2, p)) {
                if (pulled.add(e.getUuid())) Combat.hurt(p, e, 4, 3);
                e.requestTeleport(p.getX() + fwd.x * 1.4, p.getY(), p.getZ() + fwd.z * 1.4);
                e.setVelocity(0, 0, 0);
            }
            if (++t[0] >= 9) {
                Vec3d c = p.getPos().add(0, 0.5, 0);
                sound(w, c, SoundEvents.ENTITY_GENERIC_EXPLODE, 1f, 1.1f);
                Fx.sphere(w, F, c, 90, 0.5);
                Fx.ring(w, F, c, 0.5, 48, 0.6);
                Fx.ring(w, S, c, 0.5, 36, 0.9);
                Combat.blast(p, c, 6.5, 14, 5, 1.4);
                p.setVelocity(0, 0, 0); p.velocityModified = true;
                return true;
            }
            return false;
        });
    }

    // ---------- V : Transformation ----------
    static void toggle(ServerPlayerEntity p) {
        boolean on = !Fruits.isTransformed(p);
        ServerWorld w = p.getServerWorld();
        Fruits.setTransformed(p, on);
        sound(w, p.getPos(), SoundEvents.ENTITY_FOX_SCREECH, 1.2f, on ? 0.8f : 1.4f);
        Vec3d c = p.getPos().add(0, 1, 0);
        Fx.sphere(w, F, c, 100, 0.5);
        Fx.sphere(w, S, c, 40, 0.7);
        for (int k = 0; k < 4; k++) {
            final double sp = 0.3 + k * 0.2;
            Tasks.delay(k * 3, () -> Fx.ring(w, F, p.getPos().add(0, 0.15, 0), 0.5, 40, sp));
        }
        int[] t = {0};
        Tasks.add(s -> {
            for (int i = 0; i < 8; i++) {
                double a = w.getRandom().nextDouble() * Math.PI * 2;
                double rr = w.getRandom().nextDouble() * 1.2;
                Fx.dir(w, F, p.getPos().add(Math.cos(a) * rr, 0, Math.sin(a) * rr), new Vec3d(0, 0.45, 0));
            }
            return ++t[0] > 12;
        });
    }

    // ---------- R : Azure Flash (teleport) ----------
    static void flash(ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        Vec3d look = p.getRotationVec(1f);
        Vec3d dir = new Vec3d(look.x, MathHelper.clamp(look.y, -0.25, 0.5), look.z).normalize();
        Vec3d from = p.getPos().add(0, 1.0, 0);
        Vec3d to = from.add(dir.multiply(14));
        BlockHitResult r = w.raycast(new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, p));
        Vec3d end = r.getType() == HitResult.Type.MISS ? to : r.getPos().subtract(dir.multiply(0.8));
        double len = from.distanceTo(end);
        Set<UUID> hit = new HashSet<>();
        for (double d = 0; d <= len; d += 0.5) {
            Vec3d c = from.add(dir.multiply(d));
            Fx.puff(w, F, c, 3, 0.25, 0.02);
            if (d % 1.0 == 0) Fx.puff(w, S, c, 1, 0.3, 0.05);
            for (LivingEntity e : Combat.near(w, c, 1.6, p)) if (hit.add(e.getUuid())) Combat.hurt(p, e, 5, 3);
        }
        Fx.sphere(w, F, from, 40, 0.4);
        sound(w, from, SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1f, 1.6f);
        p.networkHandler.requestTeleport(end.x, end.y - 1.0 + 0.1, end.z, p.getYaw(), p.getPitch());
        Fx.sphere(w, F, end, 40, 0.4);
        Fx.ring(w, S, end.add(0, -0.8, 0), 0.4, 24, 0.5);
        sound(w, end, SoundEvents.ENTITY_FOX_TELEPORT, 1f, 1.2f);
    }

    // ---------- R (form) : Spirit Flare (nine tails lash) ----------
    static void flare(ServerPlayerEntity p) {
        sound(p.getServerWorld(), p.getPos(), SoundEvents.ENTITY_FOX_SCREECH, 1.2f, 0.7f);
        int[] t = {0};
        Tasks.add(s -> {
            if (!p.isAlive()) return true;
            ServerWorld w = p.getServerWorld();
            Vec3d c = p.getPos().add(0, 0.6, 0);
            int n = t[0]++;
            for (int k = 0; k < 9; k++) {
                double a = k * (Math.PI * 2 / 9) + n * 0.28;
                double rr = n * 0.55;
                Vec3d pt = c.add(Math.cos(a) * rr, 0.3 + Math.sin(n * 0.4 + k) * 0.5, Math.sin(a) * rr);
                Fx.puff(w, F, pt, 3, 0.15, 0.01);
                Fx.dir(w, S, pt, new Vec3d(0, 0.08, 0));
            }
            if (n == 6) {
                sound(w, c, SoundEvents.ENTITY_GENERIC_EXPLODE, 1f, 1.3f);
                Combat.blast(p, c, 8, 12, 4, 1.6);
            }
            return n >= 15;
        });
    }
}
