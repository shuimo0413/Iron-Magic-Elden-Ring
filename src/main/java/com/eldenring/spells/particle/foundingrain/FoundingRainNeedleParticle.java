package com.eldenring.spells.particle.foundingrain;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * 创星雨下落雨针。
 * <p>
 * 原版 {@code Particle(x,y,z,xd,yd,zd)} 会把传入速度归一成极小爆炸并给 {@code yd} 加上浮，
 * 所以必须在 {@code super} 之后原样写回下落速度，否则雨针会卡在云层附近。
 * <p>
 * 渲染用「沿下落轴 + 朝向相机」的圆柱 billboard：长边顺着下落，宽边始终朝向玩家，
 * 避免固定世界平面导致某些视角雨针侧边看不见。
 */
public final class FoundingRainNeedleParticle extends TextureSheetParticle {

    private final SpriteSet sprites;
    private final float widthBlocks;
    private final float lengthBlocks;

    private FoundingRainNeedleParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ,
            SpriteSet sprites
    ) {
        // 用无速度构造，避免 8 参构造把下落速度洗掉。
        super(level, x, y, z);
        this.sprites = sprites;
        this.xd = velocityX;
        this.yd = velocityY;
        this.zd = velocityZ;
        this.lifetime = FoundingRainFx.FALLING_NEEDLE_LIFETIME_TICKS;
        this.widthBlocks = FoundingRainFx.FALLING_NEEDLE_WIDTH_BLOCKS;
        this.lengthBlocks = FoundingRainFx.FALLING_NEEDLE_LENGTH_BLOCKS;
        this.quadSize = this.widthBlocks;
        this.gravity = 0.0f;
        // friction=1：每 tick 速度不衰减，才能匀速落到地面。
        this.friction = 1.0f;
        this.hasPhysics = false;
        this.rCol = 0.91f;
        this.gCol = 0.82f;
        this.bCol = 1.0f;
        this.alpha = 0.96f;
        setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        setSpriteFromAge(sprites);
        float lifeFraction = (float) age / (float) lifetime;
        // 末段略淡，避免到地后硬切消失。
        this.alpha = 0.96f * (1.0f - lifeFraction * lifeFraction);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    @Override
    public float getQuadSize(float partialTick) {
        return widthBlocks;
    }

    /**
     * 圆柱 billboard：长轴沿下落方向，宽轴 = 下落方向 × 相机视线，始终正对玩家。
     */
    @Override
    public void render(VertexConsumer consumer, Camera camera, float partialTick) {
        Vec3 cameraPosition = camera.getPosition();
        double worldX = Mth.lerp(partialTick, this.xo, this.x);
        double worldY = Mth.lerp(partialTick, this.yo, this.y);
        double worldZ = Mth.lerp(partialTick, this.zo, this.z);
        Vec3 particleOffset = new Vec3(
                worldX - cameraPosition.x,
                worldY - cameraPosition.y,
                worldZ - cameraPosition.z
        );

        // 长轴：当前速度方向；几乎静止时退回竖直向下。
        Vec3 fallAxis = new Vec3(this.xd, this.yd, this.zd);
        if (fallAxis.lengthSqr() < 1.0e-8) {
            fallAxis = new Vec3(0.0, -1.0, 0.0);
        } else {
            fallAxis = fallAxis.normalize();
        }

        // 宽轴：下落方向 × 粒子到相机向量，让薄片正面始终朝向玩家。
        // 俯视时两者几乎共线，改用任意不平行世界轴做叉积兜底。
        Vec3 sideAxis = fallAxis.cross(particleOffset);
        if (sideAxis.lengthSqr() < 1.0e-8) {
            Vec3 fallbackAxis = Math.abs(fallAxis.y) < 0.9
                    ? new Vec3(0.0, 1.0, 0.0)
                    : new Vec3(1.0, 0.0, 0.0);
            sideAxis = fallAxis.cross(fallbackAxis);
        }
        sideAxis = sideAxis.normalize();

        Vec3 halfLengthOffset = fallAxis.scale(lengthBlocks * 0.5);
        Vec3 halfWidthOffset = sideAxis.scale(widthBlocks * 0.5);

        Vec3 bottomLeft = particleOffset.subtract(halfLengthOffset).subtract(halfWidthOffset);
        Vec3 bottomRight = particleOffset.subtract(halfLengthOffset).add(halfWidthOffset);
        Vec3 topRight = particleOffset.add(halfLengthOffset).add(halfWidthOffset);
        Vec3 topLeft = particleOffset.add(halfLengthOffset).subtract(halfWidthOffset);

        float red = this.rCol;
        float green = this.gCol;
        float blue = this.bCol;
        float alpha = this.alpha;
        float minU = this.getU0();
        float maxU = this.getU1();
        float minV = this.getV0();
        float maxV = this.getV1();
        int light = getLightColor(partialTick);

        putCorner(consumer, bottomLeft, minU, maxV, red, green, blue, alpha, light);
        putCorner(consumer, topLeft, minU, minV, red, green, blue, alpha, light);
        putCorner(consumer, topRight, maxU, minV, red, green, blue, alpha, light);
        putCorner(consumer, bottomRight, maxU, maxV, red, green, blue, alpha, light);
    }

    /**
     * 写入一个雨针四边形角点（1.20.1 需显式 {@code endVertex()}）。
     */
    private static void putCorner(
            VertexConsumer consumer,
            Vec3 corner,
            float u,
            float v,
            float red,
            float green,
            float blue,
            float alpha,
            int light
    ) {
        consumer.vertex((float) corner.x, (float) corner.y, (float) corner.z)
                .uv(u, v)
                .color(red, green, blue, alpha)
                .uv2(light)
                .endVertex();
    }

    /** 注册用 Provider：把服务端传入的下落速度原样交给粒子。 */
    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(
                SimpleParticleType type,
                ClientLevel level,
                double x,
                double y,
                double z,
                double velocityX,
                double velocityY,
                double velocityZ
        ) {
            return new FoundingRainNeedleParticle(
                    level, x, y, z, velocityX, velocityY, velocityZ, sprites
            );
        }
    }
}
