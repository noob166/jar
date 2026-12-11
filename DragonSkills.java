package com.bloxfruits;

import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class DragonSkills {
    static final ParticleEffect D = ModParticles.DRAGON_FLAME;
    static final ParticleEffect E = ModParticles.DRAGON_EMBER;

    public static boolean use(ServerPlayerEntity p, int slot, boolean tf) {
        switch (slot) {
            case 0: cannon(p, tf); return true;
            case 1: pincer(p, tf); return true;
            case 2: downfall(p, tf); return true;
            case 3: toggle(p); return true;
            case 4: soar(p, tf); return true;
            default: return false;
        }
    }

    static void sound(ServerWorld w, Vec3d p, SoundEvent e, float vol, float pitch) {
        w.playSound(null, p.x, p.y, p.z, e, SoundCategory.PLAYERS, vol, pitch);
    }

    static void boom(ServerPlayerEntity p, Vec3d c, double r, float dmg, int fire, double kb) {
        ServerWorld w = p.getServerWorld();
        sound(w, c, SoundEvents.ENTITY_DRAGON_FIREBALL_EXPLODE, 1f, 1f);
        Fx.sphere(w, D, c, (int) (30 + r * 12), 0.12 * r);
        Fx.sphere(w, E, c, 25, 0.15 * r);
        Fx.ring(w, D, c.add(0, 0.2, 0), 0.4, 30 + (int) r * 4, 0.1 * r);
        Combat.blast(p, c, r, dmg, fire, kb);
    }

    // ---------- Z : Heatwave Cannon ----------
    static void cannon(ServerPlayerEntity p, boolean tf) {
        final int charge = 10;
        final int fireTicks = tf ? 18 : 13;
        final double len = tf ? 34 : 24;
        final double width = tf ? 2.6 : 1.9;
        final float dmg = tf ? 7 : 5;
        int[] t = {0};
        Tasks.add(s -> {
            if (!p.isAlive()) return true;
            ServerWorld w = p.getServerWorld();
            int n = t[0]++;
            Vec3d look = p.getRotationVec(1f);
            Vec3d mouth = p.getEyePos().add(look.multiply(1.1)).subtract(0, 0.25, 0);
            if (n < charge) {
                if (n == 0) sound(w, mouth, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 1f, 1.2f);
                for (int i = 0; i < 8; i++) {
                    Vec3d off = Fx.rand(w.getRandom()).multiply(2.4 * (1.0 - n / (double) charge) + 0.3);
                    Fx.dir(w, D, mouth.add(off), off.multiply(-0.25));
                }
                Fx.puff(w, E, mouth, 2, 0.2, 0.02);
                return false;
            }
            int bt = n - charge;
            if (bt >= fireTicks) return true;
            BlockHitResult r = w.raycast(new RaycastContext(mouth, mouth.add(look.multiply(len)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, p));
            double L = r.getType() == HitResult.Type.MISS ? len : mouth.distanceTo(r.getPos());
            for (double d = 0; d < L; d += 0.9) {
                Vec3d c = mouth.add(look.multiply(d));
                double sp = 0.1 + d * 0.015 * width * 0.5;
                w.spawnParticles(D, c.x, c.y, c.z, 3, sp, sp, sp, 0.02);
                if (((int) d) % 2 == 0) Fx.dir(w, D, c, look.multiply(0.9));
                if (w.getRandom().nextFloat() < 0.2f) Fx.dir(w, E, c, look.multiply(0.4));
            }
            Vec3d end = mouth.add(look.multiply(L));
            Fx.puff(w, D, end, 10, 0.8, 0.1);
            Fx.puff(w, E, end, 6, 0.8, 0.15);
            if (bt % 4 == 0) sound(w, mouth, SoundEvents.ENTITY_BLAZE_SHOOT, 1f, 0.5f);
            if (bt % 3 == 0) {
                for (LivingEntity e : Combat.near(w, mouth.add(look.multiply(L / 2)), L / 2 + width, p)) {
                    Vec3d v = e.getPos().add(0, e.getHeight() / 2, 0).subtract(mouth);
                    double tp = v.dotProduct(look);
                    if (tp > 0 && tp < L + 1 && v.subtract(look.multiply(tp)).length() < width + e.getWidth() / 2) {
                        Combat.hurt(p, e, dmg, 5);
                        e.addVelocity(look.x * 0.25, 0.05, look.z * 0.25);
                        e.velocityModified = true;
                    }
                }
            }
            return false;
        });
    }

    // ---------- X : Infernal Pincer ----------
    static void pincer(ServerPlayerEntity p, boolean tf) {
        Vec3d fwd = Fx.horiz(p.getRotationVec(1f));
        Vec3d side = Fx.side(fwd);
        double sp = tf ? 2.0 : 1.6;
        int dashTicks = tf ? 10 : 8;
        sound(p.getServerWorld(), p.getPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 0.8f, 1.5f);
        Fruits.noFall(p, 80);
        int[] t = {0, 0, 0}; // tick, phase, carry
        LivingEntity[] tgt = {null};
        Tasks.add(s -> {
            if (!p.isAlive()) return true;
            ServerWorld w = p.getServerWorld();
            Vec3d pos = p.getPos().add(0, 1, 0);
            int n = t[0]++;
            p.setVelocity(fwd.x * sp, 0.0, fwd.z * sp); p.velocityModified = true;
            // claw arcs
            for (int i = 0; i < 5; i++) {
                double f = i * 0.35;
                Fx.dir(w, D, pos.add(fwd.multiply(1.0 + f)).add(side.multiply(1.5 - f * 1.3)), side.multiply(-0.1));
                Fx.dir(w, D, pos.add(fwd.multiply(1.0 + f)).add(side.multiply(-1.5 + f * 1.3)), side.multiply(0.1));
            }
            Fx.puff(w, E, pos, 3, 0.4, 0.04);
            if (t[1] == 0) {
                for (LivingEntity e : Combat.near(w, pos.add(fwd.multiply(1.0)), 2.0, p)) {
                    tgt[0] = e; t[1] = 1; Combat.hurt(p, e, 5, 4);
                    sound(w, pos, SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1f, 0.7f);
                    break;
                }
                if (n >= dashTicks) {
                    Fx.puff(w, D, pos.add(fwd.multiply(1.5)), 30, 0.8, 0.1);
                    return true;
                }
                return false;
            }
            LivingEntity e = tgt[0];
            if (e == null || !e.isAlive()) return true;
            e.requestTeleport(p.getX() + fwd.x * 1.3, p.getY(), p.getZ() + fwd.z * 1.3);
            e.setVelocity(0, 0, 0);
            Fx.puff(w, E, e.getPos().add(0, 0.2, 0), 4, 0.5, 0.1);
            Fx.puff(w, D, e.getPos().add(0, 0.2, 0), 4, 0.5, 0.05);
            if (++t[2] >= 6) {
                Vec3d c = e.getPos().add(0, 0.5, 0);
                boom(p, c, tf ? 5.5 : 4, tf ? 18 : 14, 6, 0.8);
                e.setVelocity(0, 1.5, 0); e.velocityModified = true;
                for (int i = 0; i < 20; i++) Fx.dir(w, D, c.add(0, i * 0.25, 0), new Vec3d(0, 0.3, 0));
                p.setVelocity(0, 0, 0); p.velocityModified = true;
                return true;
            }
            return false;
        });
    }

    // ---------- C : Scorching Downfall ----------
    static void downfall(ServerPlayerEntity p, boolean tf) {
        final int dur = tf ? 46 : 36;
        final double R = tf ? 13 : 9;
        Fruits.noFall(p, dur + 40);
        sound(p.getServerWorld(), p.getPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 1f, 0.8f);
        p.setVelocity(0, 1.15, 0); p.velocityModified = true;
        Vec3d ground = p.getPos();
        Fx.ring(p.getServerWorld(), D, ground.add(0, 0.2, 0), 0.5, 40, 0.5);
        Fx.sphere(p.getServerWorld(), D, ground.add(0, 0.5, 0), 50, 0.4);
        int[] t = {0};
        Tasks.add(s -> {
            if (!p.isAlive()) return true;
            ServerWorld w = p.getServerWorld();
            int n = t[0]++;
            if (n < 8) { Fx.puff(w, D, p.getPos(), 6, 0.5, 0.05); return false; }
            if (n >= dur) return true;
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x * 0.5, 0.08, v.z * 0.5); p.velocityModified = true;
            Fx.ring(w, E, p.getPos().add(0, 0.5, 0), 1.0, 8, 0.15);
            int count = tf ? 2 : 1;
            for (int k = 0; k < count; k++) meteor(p, R, tf);
            return false;
        });
    }

    static void meteor(ServerPlayerEntity p, double R, boolean tf) {
        ServerWorld w = p.getServerWorld();
        var r = w.getRandom();
        double a = r.nextDouble() * Math.PI * 2;
        double d = Math.sqrt(r.nextDouble()) * R;
        Vec3d start = new Vec3d(p.getX() + Math.cos(a) * d, p.getY() + 1.5, p.getZ() + Math.sin(a) * d);
        Vec3d vel = new Vec3d((r.nextDouble() - 0.5) * 0.4, -1.5, (r.nextDouble() - 0.5) * 0.4);
        Proj pr = new Proj(p, start, vel);
        pr.life = 40; pr.radius = 0.8;
        pr.trail = (w2, pos, v, age) -> {
            Fx.puff(w2, D, pos, 5, 0.3, 0.02);
            Fx.puff(w2, E, pos, 2, 0.3, 0.04);
            Fx.dir(w2, D, pos.add(0, 1.2, 0), new Vec3d(0, 0.2, 0));
            Fx.dir(w2, D, pos.add(0, 2.4, 0), new Vec3d(0, 0.2, 0));
        };
        pr.impact = (w2, pos) -> boom(p, pos, tf ? 4.5 : 3.5, tf ? 11 : 8, 4, 0.7);
        Tasks.add(pr);
    }

    // ---------- V : Imperial Evolution ----------
    static void toggle(ServerPlayerEntity p) {
        boolean on = !Fruits.isTransformed(p);
        ServerWorld w = p.getServerWorld();
        Fruits.setTransformed(p, on);
        sound(w, p.getPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 1.5f, on ? 0.7f : 1.2f);
        if (on) sound(w, p.getPos(), SoundEvents.ENTITY_ENDER_DRAGON_FLAP, 1.5f, 0.8f);
        Vec3d c = p.getPos().add(0, 1, 0);
        Fx.sphere(w, D, c, 120, 0.55);
        Fx.sphere(w, E, c, 50, 0.7);
        for (int k = 0; k < 5; k++) {
            final double sp = 0.3 + k * 0.2;
            Tasks.delay(k * 3, () -> Fx.ring(w, D, p.getPos().add(0, 0.15, 0), 0.5, 44, sp));
        }
        int[] t = {0};
        Tasks.add(s -> {
            for (int i = 0; i < 10; i++) {
                double a = w.getRandom().nextDouble() * Math.PI * 2;
                double rr = w.getRandom().nextDouble() * 1.4;
                Fx.dir(w, D, p.getPos().add(Math.cos(a) * rr, 0, Math.sin(a) * rr), new Vec3d(0, 0.5, 0));
            }
            return ++t[0] > 16;
        });
    }

    // ---------- R : Draconic Soar ----------
    static void soar(ServerPlayerEntity p, boolean tf) {
        sound(p.getServerWorld(), p.getPos(), SoundEvents.ENTITY_ENDER_DRAGON_FLAP, 1.5f, 1f);
        Fruits.noFall(p, 80);
        int[] t = {0};
        Tasks.add(s -> {
            if (!p.isAlive()) return true;
            ServerWorld w = p.getServerWorld();
            int n = t[0]++;
            Vec3d look = p.getRotationVec(1f);
            p.setVelocity(look.multiply(tf ? 1.7 : 1.35).add(0, 0.05, 0)); p.velocityModified = true;
            Vec3d side = Fx.side(look);
            Vec3d base = p.getPos().add(0, 1, 0);
            for (int sg = -1; sg <= 1; sg += 2) {
                for (int i = 0; i < 6; i++) {
                    Vec3d pt = base.add(side.multiply(sg * (0.6 + i * 0.35))).subtract(look.multiply(0.5 + i * 0.3));
                    Fx.dir(w, D, pt, look.multiply(-0.15));
                }
            }
            Fx.puff(w, E, base.subtract(look), 3, 0.4, 0.05);
            if (tf && n % 4 == 0) {
                for (LivingEntity e : Combat.near(w, base, 3.0, p)) Combat.hurt(p, e, 5, 3);
            }
            return n >= 20;
        });
    }
}
