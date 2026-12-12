package com.eldenring.spells.entity;

import com.eldenring.spells.registry.ModEntities;
import com.eldenring.spells.registry.ModSpells;
import com.eldenring.spells.spell.combat.AdulasMoonbladeCombat;
import com.eldenring.spells.spell.curve.AdulasMoonbladeCastCurve;
import com.eldenring.spells.spell.fx.AdulasMoonbladeFx;
import com.eldenring.spells.spell.helper.AdulasMoonbladeCasting;
import com.eldenring.spells.spell.helper.FloatingSwordCastGuard;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

/** 亚杜拉的月光剑：服务端按时间轴结算，客户端以同一实体为悬浮剑渲染原点。 */
public class AdulasMoonbladeEntity extends Projectile implements AntiMagicSusceptible {

    /** 服务端实体年龄（tick），让客户端剑姿与命中、斩击音、剑气出手落在同一帧。 */
    private static final EntityDataAccessor<Integer> BLADE_AGE_TICKS =
            SynchedEntityData.defineId(AdulasMoonbladeEntity.class, EntityDataSerializers.INT);

    private float slashDamage;
    private float waveDamage;
    private boolean stopRequested;
    private int stopRequestedAtAge = -1;

    public AdulasMoonbladeEntity(EntityType<? extends AdulasMoonbladeEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public AdulasMoonbladeEntity(Level level, LivingEntity caster, float slashDamage, float waveDamage) {
        this(ModEntities.ADULAS_MOONBLADE.get(), level);
        setOwner(caster);
        entityData.set(BLADE_AGE_TICKS, 0);
        this.slashDamage = slashDamage;
        this.waveDamage = waveDamage;
        snapToOwner(caster);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BLADE_AGE_TICKS, 0);
    }

    /** 视觉年龄（tick）。客户端跟随服务端同步值。 */
    public int bladeAgeTicks() {
        return entityData.get(BLADE_AGE_TICKS);
    }

    /** 吟唱结束：本刀命中窗跑完后再消失，避免 CancelCast 吃掉最后一刀伤害与剑气。 */
    public void requestStop() {
        if (this.stopRequested) {
            return;
        }
        this.stopRequested = true;
        this.stopRequestedAtAge = this.tickCount;
    }

    public void setDamages(float slashDamage, float waveDamage) {
        this.slashDamage = slashDamage;
        this.waveDamage = waveDamage;
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity livingOwner = getOwner() instanceof LivingEntity living ? living : null;
        if (livingOwner == null || !livingOwner.isAlive()) {
            // 网络追踪时施法者可能晚一帧到达。
            if (!level().isClientSide) {
                discard();
            }
            return;
        }
        snapToOwner(livingOwner);
        if (!level().isClientSide) {
            entityData.set(BLADE_AGE_TICKS, this.tickCount);
        }

        if (!level().isClientSide) {
            if (AdulasMoonbladeCastCurve.hasFinishedSlashBudget(this.tickCount)
                    || FloatingSwordCastGuard.playerCastHasEnded(
                            livingOwner,
                            ModSpells.ADULAS_MOONBLADE.get().getSpellId(),
                            this.tickCount)) {
                requestStop();
            }
            if (this.stopRequested && isLeftoverSlashAfterStop()) {
                discard();
                return;
            }
            if (AdulasMoonbladeCastCurve.isHitTick(this.tickCount)
                    && AdulasMoonbladeCastCurve.slashSequenceIndex(this.tickCount)
                    < AdulasMoonbladeCastCurve.MAXIMUM_SLASH_COUNT) {
                AdulasMoonbladeCombat.resolveSlash(this, level(), this.slashDamage);
                AdulasMoonbladeCasting.launchWave(level(), livingOwner, this.waveDamage);
                AdulasMoonbladeFx.playSlashSound(level(), livingOwner);
            }
        }

        if (this.stopRequested) {
            int ticksSinceStop = this.tickCount - this.stopRequestedAtAge;
            boolean hitWindowAlreadyPassed =
                    AdulasMoonbladeCastCurve.tickIntoCurrentSlash(this.tickCount)
                            > AdulasMoonbladeCastCurve.HIT_TICK;
            if (hitWindowAlreadyPassed || ticksSinceStop >= AdulasMoonbladeCastCurve.STOP_GRACE_TICKS) {
                discard();
            }
        }
    }

    /**
     * 客户端只在「当前刀播完」才发 CancelCast。包晚到时实体年龄可能已经跨进下一刀，
     * 那一刀玩家没按，不能再结算伤害 / 放剑气。
     */
    private boolean isLeftoverSlashAfterStop() {
        if (!this.stopRequested) {
            return false;
        }
        int slashIndexWhenStopped = AdulasMoonbladeCastCurve.slashSequenceIndex(this.stopRequestedAtAge);
        int tickInSlashWhenStopped = AdulasMoonbladeCastCurve.tickIntoCurrentSlash(this.stopRequestedAtAge);
        int slashIndexNow = AdulasMoonbladeCastCurve.slashSequenceIndex(this.tickCount);
        if (slashIndexNow > slashIndexWhenStopped) {
            return true;
        }
        return slashIndexWhenStopped > 0
                && tickInSlashWhenStopped < AdulasMoonbladeCastCurve.HIT_TICK;
    }

    private void snapToOwner(LivingEntity owner) {
        setPos(owner.getX(), owner.getY() + owner.getBbHeight() * 0.5, owner.getZ());
        setYRot(owner.getYRot());
        this.yRotO = getYRot();
    }

    @Override
    public void onAntiMagic(MagicData playerMagicData) {
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putFloat("SlashDamage", this.slashDamage);
        compoundTag.putFloat("WaveDamage", this.waveDamage);
        compoundTag.putBoolean("StopRequested", this.stopRequested);
        compoundTag.putInt("StopRequestedAtAge", this.stopRequestedAtAge);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.slashDamage = compoundTag.getFloat("SlashDamage");
        this.waveDamage = compoundTag.getFloat("WaveDamage");
        this.stopRequested = compoundTag.getBoolean("StopRequested");
        this.stopRequestedAtAge = compoundTag.getInt("StopRequestedAtAge");
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
