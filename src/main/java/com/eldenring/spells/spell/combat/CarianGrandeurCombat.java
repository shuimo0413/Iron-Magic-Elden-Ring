package com.eldenring.spells.spell.combat;

import com.eldenring.spells.registry.ModSpells;
import com.eldenring.spells.spell.blueGlintstone.CarianGrandeurSpell;
import com.eldenring.spells.spell.fx.CarianGrandeurFx;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 纵劈命中沿正前方延伸，墙壁同时截断伤害与地面的辉石碎光。 */
public final class CarianGrandeurCombat {
    private CarianGrandeurCombat() {}

    public static void slam(ServerLevel level, LivingEntity caster, int stage, float power) {
        var stats = CarianGrandeurSpell.stats;
        double scale = stats.scale(stage);
        double width = stats.halfWidth() * scale;
        Vec3 forward = Vec3.directionFromRotation(0, caster.getYRot());
        Vec3 origin = caster.position().add(0, caster.getBbHeight() * 0.5, 0);
        Vec3 end = origin.add(forward.scale(stats.reach() * scale));
        var wall = level.clip(new ClipContext(origin, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        if (wall.getType() == HitResult.Type.BLOCK) end = wall.getLocation();
        double length = origin.distanceTo(end);
        var area = new AABB(origin, end).inflate(width, caster.getBbHeight() * 0.75, width);
        var source = ModSpells.CARIAN_GRANDEUR.get().getDamageSource(caster, caster);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (target == caster || !target.isAlive() || !target.isPickable() || target.isSpectator()
                    || DamageSources.isFriendlyFireBetween(target, caster)) continue;
            Vec3 delta = target.position().subtract(origin);
            double along = delta.dot(forward);
            double across = Math.abs(delta.x * forward.z - delta.z * forward.x);
            if (along <= 0 || along > length || across > width + target.getBbWidth() * 0.5
                    || !caster.hasLineOfSight(target)) continue;
            DamageSources.applyDamage(target, (float) (power * scale), source);
        }
        CarianGrandeurFx.impact(level, caster, forward, length, width, stage);
    }
}
