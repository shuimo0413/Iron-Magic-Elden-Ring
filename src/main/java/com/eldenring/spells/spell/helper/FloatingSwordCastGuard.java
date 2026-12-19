package com.eldenring.spells.spell.helper;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * 悬浮剑的存活约束：同一施法者同一种剑只留一把，并在施法已经结束后自行收剑。
 * <p>
 * 剑实体平时贴在施法者身上，搜索范围按这个半径取，足够盖住刚生成、尚未跟上的旧剑。
 */
public final class FloatingSwordCastGuard {

    /**
     * 查找同一施法者旧剑的半径（方块）。调大 → 更能清掉被传送甩开的残留；过大只会多扫无关实体。
     */
    private static final double OWNED_BLADE_SEARCH_RADIUS_BLOCKS = 16.0;

    /**
     * 玩家剑在施法标记尚未就绪时的宽限（tick）。生成发生在起手当帧，过早检查会把刚出现的剑停掉。
     */
    private static final int CAST_STATE_GRACE_TICKS = 2;

    private FloatingSwordCastGuard() {
    }

    /**
     * 生成新剑之前，丢掉该施法者名下仍存活的同种剑。旧剑若没收到停止请求，会一直连斩并和新剑叠在一起。
     */
    public static <T extends Projectile> void discardOwnedBlades(
            Level level,
            LivingEntity caster,
            Class<T> bladeClass
    ) {
        AABB searchBox = caster.getBoundingBox().inflate(OWNED_BLADE_SEARCH_RADIUS_BLOCKS);
        for (T blade : level.getEntitiesOfClass(bladeClass, searchBox, candidate -> isOwnedBy(candidate, caster))) {
            blade.discard();
        }
    }

    /**
     * 玩家已经不在施放这把剑时，这一轮应该结束。非玩家没有可靠的按住状态，交给刀数上限收剑。
     */
    public static boolean playerCastHasEnded(LivingEntity owner, String spellId, int bladeAgeTicks) {
        if (!(owner instanceof ServerPlayer serverPlayer) || bladeAgeTicks <= CAST_STATE_GRACE_TICKS) {
            return false;
        }
        MagicData magicData = MagicData.getPlayerMagicData(serverPlayer);
        return !magicData.isCasting() || !spellId.equals(magicData.getCastingSpellId());
    }

    private static boolean isOwnedBy(Projectile blade, LivingEntity caster) {
        Entity owner = blade.getOwner();
        return owner != null && owner.getUUID().equals(caster.getUUID());
    }
}
