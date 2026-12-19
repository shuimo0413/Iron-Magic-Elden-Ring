package com.eldenring.spells.spell.data;

import com.eldenring.spells.entity.MagicShieldEntity;

/**
 * 魔力护盾实体的临时引用，不写入存档、不死亡复制。
 * <p>
 * 服务端伤害回调通过它直接拿到护盾实体，避免每 tick / 每次受伤搜索世界。
 */
public final class MagicShieldData {
    /** 当前绑定的护盾实体；破盾、超时或清理后置 {@code null}。 */
    public MagicShieldEntity entity;
}
