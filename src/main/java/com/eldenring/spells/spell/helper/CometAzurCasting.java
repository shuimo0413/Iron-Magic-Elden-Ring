package com.eldenring.spells.spell.helper;

import com.eldenring.spells.particle.cometazur.CometAzurFx;
import com.eldenring.spells.spell.data.CometAzurCastData;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

/** 服务端吟唱状态：万法皆通会临时用索敌数据覆盖 additionalCastData，不能因此重新瞄准或多发一股。 */
public final class CometAzurCasting {
    private static final Map<MagicData, CometAzurCastData> ACTIVE_CASTS = new WeakHashMap<>();

    private CometAzurCasting() {
    }

    /** 新吟唱必须从当前视线开始，不能找回上一轮仍在飞行的实体。 */
    public static CometAzurCastData begin(LivingEntity caster, MagicData magicData) {
        CometAzurCastData castData = new CometAzurCastData(
                CometAzurFx.vortexCenterInFrontOf(caster), CometAzurFx.jetMouthInFrontOf(caster),
                caster.getYRot(), caster.getXRot());
        ACTIVE_CASTS.put(magicData, castData);
        magicData.setAdditionalCastData(castData);
        return castData;
    }

    /** 兼容跳过 preCast 的施法者，并在索敌数据覆盖后恢复同一轮发射时钟。 */
    public static CometAzurCastData ensureCastData(LivingEntity caster, MagicData magicData) {
        CometAzurCastData castData = ACTIVE_CASTS.get(magicData);
        if (castData == null) {
            return begin(caster, magicData);
        }
        if (magicData.getAdditionalCastData() != castData) {
            magicData.setAdditionalCastData(castData);
        }
        return castData;
    }

    /** 松手只停发；存活的各股由自己的行程决定何时消失。 */
    public static void finish(MagicData magicData) {
        ACTIVE_CASTS.remove(magicData);
    }

    /**
     * 每个施法 tick 按施法者当前位置和视线刷新瞄准。
     * 新发射的彗星跟当前朝向走；已经飞出的实体在生成时记下自己的偏航/俯仰，之后保持直线。
     */
    public static void updateCastState(LivingEntity entity, CometAzurCastData castData) {
        castData.updateAim(
                CometAzurFx.vortexCenterInFrontOf(entity),
                CometAzurFx.jetMouthInFrontOf(entity),
                entity.getYRot(),
                entity.getXRot()
        );
    }
}
