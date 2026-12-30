package com.eldenring.spells;

import com.eldenring.spells.registry.ModItems;
import com.eldenring.spells.registry.ModSpells;
import com.eldenring.spells.spell.blueGlintstone.CarianGrandeurSpell;
import com.mojang.authlib.GameProfile;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.capabilities.magic.SyncedSpellData;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/** 在真实服务端检查固有法术、蓄力边界、换手和遮挡。 */
@GameTestHolder(EldenRingSpellsMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CarianGrandeurTests {
    private static FakePlayer wielder(GameTestHelper helper) {
        var player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "CarianTest"));
        // 1.20 模板可能生成在地下，挪到世界高处验证远距离斩击。
        player.setPos(helper.absolutePos(new BlockPos(1, 176, 1)).getCenter());
        player.setYRot(0);
        var data = MagicData.getPlayerMagicData(player);
        data.setServerPlayer(player);
        data.setSyncedData(new SyncedSpellData(player));
        data.setMana(100);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CARIAN_KNIGHTS_SWORD.get()));
        return player;
    }

    @GameTest(template = "empty")
    public static void innateOnly(GameTestHelper helper) {
        var player = wielder(helper);
        var spell = ModSpells.CARIAN_GRANDEUR.get();
        var sword = player.getMainHandItem();
        helper.assertTrue(ISpellContainer.get(sword).getSpellAtIndex(0).getSpell() == spell, "missing innate spell");
        helper.assertTrue(!spell.allowCrafting() && !spell.allowLooting() && !spell.canBeCraftedBy(player), "scroll enabled");
        helper.assertTrue(!spell.checkPreCastConditions(helper.getLevel(), 1, player, MagicData.getPlayerMagicData(player)),
                "non-weapon cast allowed");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void tap(GameTestHelper helper) { check(helper, 0, 0, false, false); }

    @GameTest(template = "empty")
    public static void partial(GameTestHelper helper) { check(helper, 16, 1, false, false); }

    @GameTest(template = "empty")
    public static void full(GameTestHelper helper) { check(helper, 32, 2, false, false); }

    @GameTest(template = "empty")
    public static void wall(GameTestHelper helper) { check(helper, 40, 2, true, false); }

    @GameTest(template = "empty")
    public static void swap(GameTestHelper helper) { check(helper, 31, 1, false, true); }

    private static void check(GameTestHelper helper, int ticks, int stage, boolean wall, boolean swap) {
        var player = wielder(helper);
        var sword = player.getMainHandItem();
        var data = MagicData.getPlayerMagicData(player);
        var spell = ModSpells.CARIAN_GRANDEUR.get();
        var level = helper.getLevel();
        var near = helper.spawn(EntityType.IRON_GOLEM, new BlockPos(1, 176, 4));
        var far = helper.spawn(EntityType.IRON_GOLEM, new BlockPos(1, 176, 8));
        var side = helper.spawn(EntityType.IRON_GOLEM, new BlockPos(3, 176, 4));
        if (wall) {
            helper.setBlock(new BlockPos(1, 177, 3), Blocks.STONE);
            helper.setBlock(new BlockPos(1, 178, 3), Blocks.STONE);
        }
        sword.use(level, player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.isUsingItem(), "charge failed");
        sword.getItem().releaseUsing(sword, level, player, 72000 - ticks);
        helper.assertTrue(data.isCasting(), "release failed");
        helper.assertTrue(data.getCastDurationRemaining() == 16 - Math.min(11, ticks), "incorrect swing length");
        helper.assertTrue(data.getAdditionalCastData() instanceof CarianGrandeurSpell.Strike strike
                && CarianGrandeurSpell.stats.stage(strike.heldTicks()) == stage, "wrong stage");
        if (swap) {
            float mana = data.getMana();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            spell.onServerCastTick(level, 1, player, data);
            helper.assertTrue(!data.isCasting() && data.getMana() == mana
                    && !data.getPlayerCooldowns().isOnCooldown(spell), "swap charged mana or cooldown");
        } else {
            spell.castSpell(level, 1, player, CastSource.SWORD, true);
        }
        boolean hit = !swap && !wall;
        helper.assertTrue((near.getHealth() < near.getMaxHealth()) == hit, "near target, caster=" + player.position()
                + " enemy=" + near.position() + " sees=" + player.hasLineOfSight(near)
                + " power=" + spell.getSpellPower(1,player) + " health=" + near.getHealth()
                + " condition=" + spell.checkPreCastConditions(level,1,player,data));
        if (hit) helper.assertTrue(Math.abs(near.getMaxHealth() - near.getHealth() - (12 + stage * 6)) < 0.01,
                "stage damage: " + (near.getMaxHealth() - near.getHealth()));
        helper.assertTrue((far.getHealth() < far.getMaxHealth()) == (hit && stage == 2), "reach");
        helper.assertTrue((side.getHealth() < side.getMaxHealth()) == (hit && stage == 2), "width");
        near.discard();
        far.discard();
        side.discard();
        if (wall) {
            helper.setBlock(new BlockPos(1, 177, 3), Blocks.AIR);
            helper.setBlock(new BlockPos(1, 178, 3), Blocks.AIR);
        }
        helper.succeed();
    }
}
