package com.eldenring.spells.particle.cometazur;

import com.eldenring.spells.registry.ModParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;

import java.util.UUID;

/**
 * 亚兹勒漩涡中心的网络数据：哪张 shrink、转多快、出生朝向与施法者身份（客户端按实体 ID + UUID 精确绑定，不猜最近玩家）。
 */
public final class CometAzurVortexOptions implements ParticleOptions {

    public static final MapCodec<CometAzurVortexOptions> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.INT.fieldOf("sprite_index").forGetter(CometAzurVortexOptions::spriteIndex),
                    Codec.FLOAT.fieldOf("roll_radians_per_tick").forGetter(CometAzurVortexOptions::rollRadiansPerTick),
                    Codec.FLOAT.fieldOf("yaw_degrees").forGetter(CometAzurVortexOptions::yawDegrees),
                    Codec.FLOAT.fieldOf("pitch_degrees").forGetter(CometAzurVortexOptions::pitchDegrees),
                    Codec.BOOL.fieldOf("spawn_spirals").forGetter(CometAzurVortexOptions::spawnSpirals),
                    Codec.INT.fieldOf("caster_entity_id").forGetter(CometAzurVortexOptions::casterEntityId),
                    UUIDUtil.CODEC.fieldOf("caster_uuid").forGetter(CometAzurVortexOptions::casterUuid)
            ).apply(instance, CometAzurVortexOptions::new)
    );

    private final int spriteIndex;
    private final float rollRadiansPerTick;
    private final float yawDegrees;
    private final float pitchDegrees;
    private final boolean spawnSpirals;
    private final int casterEntityId;
    private final UUID casterUuid;

    public CometAzurVortexOptions(
            int spriteIndex,
            float rollRadiansPerTick,
            float yawDegrees,
            float pitchDegrees,
            boolean spawnSpirals,
            int casterEntityId,
            UUID casterUuid
    ) {
        this.spriteIndex = spriteIndex;
        this.rollRadiansPerTick = rollRadiansPerTick;
        this.yawDegrees = yawDegrees;
        this.pitchDegrees = pitchDegrees;
        this.spawnSpirals = spawnSpirals;
        this.casterEntityId = casterEntityId;
        this.casterUuid = casterUuid;
    }

    /** 0 = shrink_1，1 = shrink_2。 */
    public int spriteIndex() {
        return spriteIndex;
    }

    /** 平面旋转角速度（弧度 / tick）。 */
    public float rollRadiansPerTick() {
        return rollRadiansPerTick;
    }

    /** 出手瞬间水平朝向（度）；保留出生数据，绑定后的实时朝向由客户端施法者插值获得。 */
    public float yawDegrees() {
        return yawDegrees;
    }

    /** 出手瞬间俯仰（度）。 */
    public float pitchDegrees() {
        return pitchDegrees;
    }

    /** 只有主层为 true，避免两层各铺一遍螺线。 */
    public boolean spawnSpirals() {
        return spawnSpirals;
    }

    /** 本次起手所属实体的网络 ID；仅用于当前客户端世界内的精确查找。 */
    public int casterEntityId() {
        return casterEntityId;
    }

    /** 与网络 ID 一同校验，死亡重生或 ID 回收后绝不转绑。 */
    public UUID casterUuid() {
        return casterUuid;
    }

    /**
     * 1.20.1 网络写入口。字段顺序与 1.21.1 StreamCodec 一致：
     * sprite_index → roll → yaw → pitch → spawn_spirals → caster_entity_id → caster_uuid。
     * 必须与 {@link #read(FriendlyByteBuf)} 严格对应。
     */
    public void writeTo(FriendlyByteBuf buffer) {
        buffer.writeInt(this.spriteIndex);
        buffer.writeFloat(this.rollRadiansPerTick);
        buffer.writeFloat(this.yawDegrees);
        buffer.writeFloat(this.pitchDegrees);
        buffer.writeBoolean(this.spawnSpirals);
        buffer.writeInt(this.casterEntityId);
        buffer.writeLong(this.casterUuid.getMostSignificantBits());
        buffer.writeLong(this.casterUuid.getLeastSignificantBits());
    }

    /** 1.20.1 网络读入口，顺序与 {@link #writeTo(FriendlyByteBuf)} 一致。 */
    public static CometAzurVortexOptions read(FriendlyByteBuf buffer) {
        int spriteIndex = buffer.readInt();
        float rollRadiansPerTick = buffer.readFloat();
        float yawDegrees = buffer.readFloat();
        float pitchDegrees = buffer.readFloat();
        boolean spawnSpirals = buffer.readBoolean();
        int casterEntityId = buffer.readInt();
        UUID casterUuid = new UUID(buffer.readLong(), buffer.readLong());
        return new CometAzurVortexOptions(
                spriteIndex, rollRadiansPerTick, yawDegrees, pitchDegrees,
                spawnSpirals, casterEntityId, casterUuid
        );
    }

    /** 1.20.1 {@link ParticleOptions} 的网络序列化钩子（1.20.5+ 才改为 StreamCodec）。 */
    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        writeTo(buffer);
    }

    /** 1.20.1 {@link ParticleOptions} 要求的调试文本（命令回显用，不参与同步）。 */
    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getKey(getType()) + " " + this.spriteIndex
                + " " + this.rollRadiansPerTick + " " + this.yawDegrees + " " + this.pitchDegrees
                + " " + this.spawnSpirals + " " + this.casterEntityId + " " + this.casterUuid;
    }

    @Override
    public ParticleType<?> getType() {
        return ModParticles.COMET_AZUR_SHRINK.get();
    }
}
