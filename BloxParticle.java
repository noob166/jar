package com.bloxfruits.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;

@Environment(EnvType.CLIENT)
public class BloxParticle extends SpriteBillboardParticle {
    private final float baseScale;
    private final float drift;

    protected BloxParticle(ClientWorld w, double x, double y, double z, double vx, double vy, double vz,
                           SpriteProvider sp, float scale, int life, float rise) {
        super(w, x, y, z, vx, vy, vz);
        this.velocityX = vx;
        this.velocityY = vy;
        this.velocityZ = vz;
        this.baseScale = scale * (0.8f + this.random.nextFloat() * 0.5f);
        this.scale = baseScale;
        this.maxAge = life + this.random.nextInt(Math.max(1, life / 3));
        this.drift = rise;
        this.collidesWithWorld = false;
        this.setSprite(sp.getSprite(this.random));
    }

    @Override
    public void tick() {
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;
        if (this.age++ >= this.maxAge) { this.markDead(); return; }
        this.velocityY += drift;
        this.velocityX *= 0.92;
        this.velocityY *= 0.92;
        this.velocityZ *= 0.92;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        float t = (float) this.age / (float) this.maxAge;
        this.alpha = 1.0f - t * t;
        this.scale = baseScale * (1.0f - 0.65f * t);
    }

    @Override
    public ParticleTextureSheet getType() { return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT; }

    @Override
    public int getBrightness(float tint) { return 0xF000F0; }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<DefaultParticleType> {
        private final SpriteProvider sp;
        private final float scale;
        private final int life;
        private final float rise;

        public Factory(SpriteProvider sp, float scale, int life, float rise) {
            this.sp = sp; this.scale = scale; this.life = life; this.rise = rise;
        }

        @Override
        public Particle createParticle(DefaultParticleType type, ClientWorld w, double x, double y, double z, double vx, double vy, double vz) {
            return new BloxParticle(w, x, y, z, vx, vy, vz, sp, scale, life, rise);
        }
    }
}
