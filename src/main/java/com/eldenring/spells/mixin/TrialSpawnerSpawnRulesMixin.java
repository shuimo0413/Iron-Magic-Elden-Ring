package com.eldenring.spells.mixin;

import io.redspace.ironsspellbooks.api.backwards_compat.blocks.trial_spawner.spawning.TrialSpawner;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 修复 1.20.1 铁魔法「向下兼容试炼刷怪笼」刷不出原版怪物的问题。
 *
 * <p>铁魔法 3.16.3 的移植版在 {@code TrialSpawner#spawnMob} 里仍用
 * {@code MobSpawnType.MOB_SUMMONED} 调用 {@link SpawnPlacements#checkSpawnRules}。
 * 1.21.1 原版试炼笼用 {@code TRIAL_SPAWNER}，且 {@code Monster#checkMonsterSpawnRules}
 * 对该类型豁免光照；1.20.1 既没有 {@code TRIAL_SPAWNER}，怪物又一律要通过
 * {@code isDarkEnoughToSpawn}。于是明亮的学院室内里，僵尸 / 骷髅 / 流浪者 / 凋零骷髅
 * 全部被刷怪放置规则拒绝；而本模组的学者实体没有注册 SpawnPlacements，检查直接放行，
 * 才出现「只有学者笼刷怪」的现象。
 *
 * <p>这里只重定向试炼笼自己的那一次放置检查。刷怪笼是人工放置的生成器，
 * 1.21.1 原版同样不受自然刷怪光照限制；全局自然刷怪规则不受影响。
 * 难度 / {@code doMobSpawning} 仍由 {@code TrialSpawner#canSpawnInLevel} 在更早阶段把关。
 */
@Mixin(value = TrialSpawner.class, remap = false)
public abstract class TrialSpawnerSpawnRulesMixin {

    @Redirect(
            method = "spawnMob",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/SpawnPlacements;checkSpawnRules("
                            + "Lnet/minecraft/world/entity/EntityType;"
                            + "Lnet/minecraft/world/level/ServerLevelAccessor;"
                            + "Lnet/minecraft/world/entity/MobSpawnType;"
                            + "Lnet/minecraft/core/BlockPos;"
                            + "Lnet/minecraft/util/RandomSource;)Z",
                    remap = true
            )
    )
    private boolean eldenRingSpells$skipTrialSpawnerPlacementCheck(
            EntityType<?> type,
            ServerLevelAccessor level,
            MobSpawnType spawnType,
            BlockPos pos,
            RandomSource random
    ) {
        return true;
    }
}
