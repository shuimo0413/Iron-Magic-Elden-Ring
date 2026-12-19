package com.eldenring.spells.spell.data;

import io.redspace.ironsspellbooks.api.spells.ICastData;
import net.minecraft.world.phys.Vec3;

/**
 * 彗星亚兹勒一次吟唱的附加状态。
 * <p>
 * 每次发射都按施法者当前视线瞄准；已发出的实体自带发射瞬间的朝向，不受后续转头影响。
 */
public final class CometAzurCastData implements ICastData {

    private Vec3 vortexCenter;
    private Vec3 jetMouthWorld;
    private float yawDegrees;
    private float pitchDegrees;
    private boolean chargeShockwaveSpawned;
    private long lastLaunchTick = Long.MIN_VALUE;

    public CometAzurCastData(
            Vec3 vortexCenter,
            Vec3 jetMouthWorld,
            float yawDegrees,
            float pitchDegrees
    ) {
        this.vortexCenter = vortexCenter;
        this.jetMouthWorld = jetMouthWorld;
        this.yawDegrees = yawDegrees;
        this.pitchDegrees = pitchDegrees;
    }

    /** 更新当前施法位置与朝向，供喷流实体、粒子和伤害判定共同读取。 */
    public void updateAim(Vec3 vortexCenter, Vec3 jetMouthWorld, float yawDegrees, float pitchDegrees) {
        this.vortexCenter = vortexCenter;
        this.jetMouthWorld = jetMouthWorld;
        this.yawDegrees = yawDegrees;
        this.pitchDegrees = pitchDegrees;
    }

    /** 当前蓄力漩涡 / 涟漪中心。 */
    public Vec3 vortexCenter() {
        return vortexCenter;
    }

    /** 当前星河喷流口（玩家面前）。 */
    public Vec3 jetMouthWorld() {
        return jetMouthWorld;
    }

    public float yawDegrees() {
        return yawDegrees;
    }

    public float pitchDegrees() {
        return pitchDegrees;
    }

    /** 当前朝向的单位前向向量。 */
    public Vec3 lookDirection() {
        return Vec3.directionFromRotation(this.pitchDegrees, this.yawDegrees);
    }

    /** 两个施法回调可能在同一游戏刻触发，按世界时间只消费一次发射机会。 */
    public boolean tryLaunch(long gameTick, int intervalTicks) {
        if (lastLaunchTick != Long.MIN_VALUE && gameTick - lastLaunchTick < intervalTicks) {
            return false;
        }
        lastLaunchTick = gameTick;
        return true;
    }

    /**
     * @return true 表示这次调用应该刷冲击波；false 表示已经刷过。
     */
    public boolean tryMarkChargeShockwaveSpawned() {
        if (this.chargeShockwaveSpawned) {
            return false;
        }
        this.chargeShockwaveSpawned = true;
        return true;
    }

    @Override
    public void reset() {
        chargeShockwaveSpawned = false;
        lastLaunchTick = Long.MIN_VALUE;
    }
}
