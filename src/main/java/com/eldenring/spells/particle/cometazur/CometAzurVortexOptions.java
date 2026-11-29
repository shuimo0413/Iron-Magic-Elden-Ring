package com.eldenring.spells.particle.cometazur;

import com.eldenring.spells.registry.ModParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.codec.StreamCodec;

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

    /** 网络字段顺序显式对称；UUID 防止实体 ID 回收后误绑到另一名施法者。 */
    public static final StreamCodec<ByteBuf, CometAzurVortexOptions> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public CometAzurVortexOptions decode(ByteBuf buffer) {
            return new CometAzurVortexOptions(
                    buffer.readInt(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readBoolean(), buffer.readInt(), new UUID(buffer.readLong(), buffer.readLong())
            );
        }

        @Override
        public void encode(ByteBuf buffer, CometAzurVortexOptions options) {
            buffer.writeInt(options.spriteIndex());
            buffer.writeFloat(options.rollRadiansPerTick());
            buffer.writeFloat(options.yawDegrees());
            buffer.writeFloat(options.pitchDegrees());
            buffer.writeBoolean(options.spawnSpirals());
            buffer.writeInt(options.casterEntityId());
            buffer.writeLong(options.casterUuid().getMostSignificantBits());
            buffer.writeLong(options.casterUuid().getLeastSignificantBits());
        }
    };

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

    @Override
    public ParticleType<?> getType() {
        return ModParticles.COMET_AZUR_SHRINK.get();
    }
}
