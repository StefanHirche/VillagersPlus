package com.lion.villagersplus.particles;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public class ExperienceParticle extends SingleQuadParticle {

    public ExperienceParticle(ClientLevel level, TextureAtlasSprite sprite, double x, double y, double z, double xa, double ya, double za) {
        super(level, x, y - 0.125D, z, xa, ya, za, sprite);
        this.setSize(0.01F, 0.01F);
        this.quadSize *= this.random.nextFloat() * 0.6F + 0.6F;
        this.lifetime = (int) (16.0D / (Math.random() * 0.8D + 0.2D));
        this.hasPhysics = false;
        this.friction = 1.0F;
        this.gravity = 0.0F;
    }

    @Override
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Environment(EnvType.CLIENT)
    public static class ExperienceParticleFactory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteSet;

        public ExperienceParticleFactory(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z, double xAux, double yAux, double zAux, RandomSource random) {
            ExperienceParticle particle = new ExperienceParticle(level, this.spriteSet.get(random), x, y, z, 0.0D, -0.800000011920929D, 0.0D);
            particle.lifetime = Mth.nextInt(random, 500, 1000);
            particle.gravity = 0.01F;
            particle.setColor(0.655F, 0.8F, 0.1F);
            return particle;
        }
    }
}
