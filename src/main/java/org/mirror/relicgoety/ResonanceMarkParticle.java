package org.mirror.relicgoety;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.world.entity.LivingEntity;

final class ResonanceMarkParticle extends TextureSheetParticle {
    private final LivingEntity target;

    private ResonanceMarkParticle(ClientLevel level, LivingEntity target, SpriteSet sprites) {
        super(level, target.getX(), target.getY() + target.getBbHeight() + 0.5, target.getZ());
        this.target = target;
        lifetime = 6;
        quadSize = 0.4F;
        hasPhysics = false;
        pickSprite(sprites);
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime || !target.isAlive() || target.isRemoved()) {
            remove();
            return;
        }
        setPos(target.getX(), target.getY() + target.getBbHeight() + 0.5, target.getZ());
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    record Provider(SpriteSet sprites) implements ParticleProvider<ResonanceMarkOptions> {
        @Override
        public Particle createParticle(ResonanceMarkOptions options, ClientLevel level, double x, double y,
                                       double z, double xSpeed, double ySpeed, double zSpeed) {
            if (level.getEntity(options.entityId()) instanceof LivingEntity target && target.isAlive()) {
                return new ResonanceMarkParticle(level, target, sprites);
            }
            return null;
        }
    }
}
