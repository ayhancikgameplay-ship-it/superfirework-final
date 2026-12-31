package net.xiaoyu233.superfirework.particle;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.xiaoyu233.superfirework.component.SuperFireworkExplosionComponent;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public class SuperFireworkParticle {
    public static class Explosion extends SimpleAnimatedParticle {
        private boolean trail;
        private boolean flicker;
        private final ParticleEngine particleEngine;
        private Optional<Consumer<Explosion>> deadAction = Optional.empty();
        private Integer fadeColor;

        Explosion(ClientLevel level, double x, double y, double z, double velocityX, double velocityY, double velocityZ, ParticleEngine particleEngine, SpriteSet sprites) {
            super(level, x, y, z, sprites, 0.1F);
            this.xd = velocityX;
            this.yd = velocityY;
            this.zd = velocityZ;
            this.particleEngine = particleEngine;
            this.quadSize *= 0.75F;
            this.lifetime = 48 + this.random.nextInt(12);
            this.setSpriteFromAge(sprites);
        }

        public void setGravityStrength(float gravityStrength) {
            this.gravity = gravityStrength;
        }

        public void onDead(Consumer<Explosion> action) {
            this.deadAction = Optional.of(action);
        }

        public void setTrail(boolean trail) {
            this.trail = trail;
        }

        public void setFlicker(boolean flicker) {
            this.flicker = flicker;
        }

        @Override
        public void setFadeColor(int color) {
            super.setFadeColor(color);
            this.fadeColor = color;
        }

        @Override
        public void render(VertexConsumer consumer, Camera camera, float partialTicks) {
            if (!this.flicker || this.age < this.lifetime / 3 || (this.age + this.lifetime) / 3 % 2 == 0) {
                super.render(consumer, camera, partialTicks);
            }
        }

        @Override
        public void setAlpha(float alpha) {
            super.setAlpha(alpha);
        }

        public double getX() { return this.x; }
        public double getY() { return this.y; }
        public double getZ() { return this.z; }
        public double getVecX() { return this.xd; }
        public double getVecY() { return this.yd; }
        public double getVecZ() { return this.zd; }

        @Override
        public void tick() {
            super.tick();
            if (this.age == this.lifetime / 2) this.deadAction.ifPresent(t -> t.accept(this));
            if (this.trail && this.age < this.lifetime / 2 && (this.age + this.lifetime) % 2 == 0) {
                Explosion explosion = new Explosion(this.level, this.x, this.y, this.z, 0.0, 0.0, 0.0, this.particleEngine, this.sprites);
                explosion.setAlpha(0.99F);
                explosion.setColor(this.rCol, this.gCol, this.bCol);
                explosion.age = explosion.lifetime / 2;
                if (this.fadeColor != null) {
                    explosion.setFadeColor(this.fadeColor);
                }
                explosion.flicker = this.flicker;
                this.particleEngine.add(explosion);
            }
        }
    }

    public static class ExplosionFactory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public ExplosionFactory(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            Explosion explosion = new Explosion(level, x, y, z, vx, vy, vz, Minecraft.getInstance().particleEngine, this.sprites);
            explosion.setAlpha(0.99F);
            return explosion;
        }
    }

    public static class Starter extends NoRenderParticle {
        private int fireworkAge;
        private final ParticleEngine engine;
        private final List<SuperFireworkExplosionComponent> explosions;
        private boolean twinkle;

        public Starter(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, ParticleEngine engine, List<SuperFireworkExplosionComponent> explosions) {
            super(level, x, y, z);
            this.xd = motionX;
            this.yd = motionY;
            this.zd = motionZ;
            this.engine = engine;
            this.explosions = explosions;
            this.lifetime = explosions.size() * 2 - 1;

            for (SuperFireworkExplosionComponent explosion : explosions) {
                if (explosion.config().flicker()) {
                    this.twinkle = true;
                    this.lifetime += 15;
                    break;
                }
            }
        }

        @Override
        public void tick() {
            if (this.fireworkAge == 0 && this.explosions != null) {
                boolean far = this.isFarFromCamera();
                boolean hasLargeBall = this.explosions.size() >= 3 ||
                        this.explosions.stream().anyMatch(e -> e.shape().getType().largeBallSound());

                SoundEvent sound;
                if (hasLargeBall) {
                    sound = far ? SoundEvents.FIREWORK_ROCKET_LARGE_BLAST_FAR : SoundEvents.FIREWORK_ROCKET_LARGE_BLAST;
                } else {
                    sound = far ? SoundEvents.FIREWORK_ROCKET_BLAST_FAR : SoundEvents.FIREWORK_ROCKET_BLAST;
                }

                this.level.playLocalSound(this.x, this.y, this.z, sound, SoundSource.AMBIENT, 20.0F, 0.95F + this.random.nextFloat() * 0.1F, true);
            }

            if (this.fireworkAge % 2 == 0 && this.explosions != null && this.fireworkAge / 2 < this.explosions.size()) {
                SuperFireworkExplosionComponent explosion = this.explosions.get(this.fireworkAge / 2);
                ParticleConfig config = explosion.config();
                explosion.shape().doExplosion(this.engine, this.random, new Vec3(this.xd, this.yd, this.zd), explosion.speed(), explosion.size(), x, y, z, config);
                if (explosion.flash()) {
                    IntList colors = config.colors();
                    if (colors.isEmpty()) {
                        colors = IntList.of(DyeColor.BLACK.getFireworkColor());
                    }
                    int j = colors.getInt(0);
                    float r = (float) ((j & 0xff0000) >> 16) / 255.0F;
                    float g = (float) ((j & 0xff00) >> 8) / 255.0F;
                    float b = (float) (j & 0xff) / 255.0F;
                    Particle flash = this.engine.createParticle(ParticleTypes.FLASH, this.x, this.y, this.z, 0.0D, 0.0D, 0.0D);
                    Objects.requireNonNull(flash).setColor(r, g, b);
                }
            }

            ++this.fireworkAge;
            if (this.fireworkAge > this.lifetime) {
                if (this.twinkle) {
                    SoundEvent sound = this.isFarFromCamera() ? SoundEvents.FIREWORK_ROCKET_TWINKLE_FAR : SoundEvents.FIREWORK_ROCKET_TWINKLE;
                    this.level.playLocalSound(this.x, this.y, this.z, sound, SoundSource.AMBIENT, 20.0F, 0.9F + this.random.nextFloat() * 0.15F, true);
                }
                this.remove();
            }
        }

        private boolean isFarFromCamera() {
            return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(this.x, this.y, this.z) >= 256.0;
        }
    }
}
