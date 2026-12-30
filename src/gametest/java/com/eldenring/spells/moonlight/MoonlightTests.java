package com.eldenring.spells.moonlight;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.entity.MoonlightWaveProjectile;
import com.eldenring.spells.item.DarkMoonGreatswordItem;
import com.eldenring.spells.registry.ModAttachments;
import com.eldenring.spells.registry.ModDataComponents;
import com.eldenring.spells.registry.ModEffects;
import com.eldenring.spells.registry.ModItems;
import com.eldenring.spells.registry.ModSounds;
import com.eldenring.spells.registry.ModSpells;
import com.mojang.authlib.GameProfile;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.capabilities.magic.SyncedSpellData;
import io.redspace.ironsspellbooks.entity.spells.ice_tomb.IceTombEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder(EldenRingSpellsMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MoonlightTests {
    private static FakePlayer wielder(GameTestHelper h) {
        var player = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "MoonlightTest"));
        player.setPos(h.absolutePos(new BlockPos(1, 2, 1)).getCenter());
        var data = MagicData.getPlayerMagicData(player);
        data.setServerPlayer(player);
        data.setSyncedData(new SyncedSpellData(player));
        data.setMana(100);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.DARK_MOON_GREATSWORD.get()));
        return player;
    }

    @GameTest(template = "empty")
    public static void innateSpell(GameTestHelper h) {
        var player = wielder(h);
        var spell = ModSpells.MOONLIGHT_GREATSWORD.get();
        var sword = player.getMainHandItem();
        h.assertTrue(ISpellContainer.get(sword).getSpellAtIndex(0).getSpell() == spell, "missing innate spell");
        h.assertTrue(spell.getCastStartSound().isEmpty()
                && spell.getCastFinishSound().orElseThrow() == ModSounds.SPELL_CAST_START.get(), "wrong buff sound");
        h.assertTrue(!spell.allowCrafting() && !spell.allowLooting() && !spell.canBeCraftedBy(player), "scroll enabled");
        var data = MagicData.getPlayerMagicData(player);
        spell.onCast(h.getLevel(), 1, player, CastSource.SCROLL, data);
        h.assertTrue(!player.hasEffect(ModEffects.MOONLIGHT_GREATSWORD), "scroll bypass");
        sword.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(data.isCasting() || player.hasEffect(ModEffects.MOONLIGHT_GREATSWORD), "use did not start cast");
        if (data.isCasting()) spell.castSpell(h.getLevel(), 1, player, CastSource.SWORD, true);
        h.assertTrue(player.hasEffect(ModEffects.MOONLIGHT_GREATSWORD), "buff missing");
        sword.inventoryTick(h.getLevel(), player, 0, true);
        h.assertTrue(sword.has(ModDataComponents.MOONLIT), "missing glow");
        player.removeEffect(ModEffects.MOONLIGHT_GREATSWORD);
        sword.inventoryTick(h.getLevel(), player, 0, true);
        h.assertTrue(!sword.has(ModDataComponents.MOONLIT), "stale glow");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void cancelAndRelease(GameTestHelper h) {
        var player = wielder(h);
        var sword = player.getMainHandItem();
        player.addEffect(new MobEffectInstance(ModEffects.MOONLIGHT_GREATSWORD, 600));
        sword.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.hasData(ModAttachments.MOONLIGHT_SWING), "windup missing");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        DarkMoonGreatswordItem.releaseWave(new PlayerTickEvent.Post(player));
        h.assertTrue(!player.hasData(ModAttachments.MOONLIGHT_SWING), "swap failed to cancel");
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        player.getCooldowns().removeCooldown(sword.getItem());
        sword.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        var target = h.spawn(EntityType.IRON_GOLEM, new BlockPos(1, 2, 4));
        target.setNoAi(true);
        target.setNoGravity(true);
        float health = target.getHealth();
        player.tickCount += 10;
        DarkMoonGreatswordItem.releaseWave(new PlayerTickEvent.Post(player));
        var waves = h.getLevel().getEntitiesOfClass(MoonlightWaveProjectile.class, player.getBoundingBox().inflate(2));
        h.assertTrue(waves.size() == 1, "expected a single wave");
        var wave = waves.getFirst();
        for (int i = 0; i < 5 && !wave.isRemoved(); i++) wave.tick();
        h.assertTrue(target.getHealth() < health && target.isFullyFrozen(), "wave missed or did not apply frost");
        h.assertTrue(!(target.getVehicle() instanceof IceTombEntity), "wave triggered melee freeze");
        wave.discard();
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void expiredBuffStopsWindup(GameTestHelper h) {
        var player = wielder(h);
        var sword = player.getMainHandItem();
        player.addEffect(new MobEffectInstance(ModEffects.MOONLIGHT_GREATSWORD, 5));
        sword.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        player.tickCount += 9;
        DarkMoonGreatswordItem.releaseWave(new PlayerTickEvent.Post(player));
        h.assertTrue(player.hasData(ModAttachments.MOONLIGHT_SWING), "wave fired before hit frame");
        player.removeEffect(ModEffects.MOONLIGHT_GREATSWORD);
        player.tickCount++;
        DarkMoonGreatswordItem.releaseWave(new PlayerTickEvent.Post(player));
        h.assertTrue(!player.hasData(ModAttachments.MOONLIGHT_SWING), "stale windup");
        h.assertTrue(h.getLevel().getEntitiesOfClass(MoonlightWaveProjectile.class,
                player.getBoundingBox().inflate(2)).isEmpty(), "wave fired after buff ended");
        h.succeed();
    }

    private static void nextRoll(FakePlayer player, int value) {
        var random = player.getRandom();
        for (int seed = 0; seed < 10000; seed++) {
            random.setSeed(seed);
            if (random.nextInt(100) == value) {
                random.setSeed(seed);
                return;
            }
        }
        throw new AssertionError("Could not seed roll " + value);
    }

    @GameTest(template = "empty")
    public static void meleeFreeze(GameTestHelper h) {
        var player = wielder(h);
        var sword = player.getMainHandItem();
        var target = h.spawn(EntityType.COW, BlockPos.ZERO);
        target.setNoAi(true);
        target.setNoGravity(true);
        var item = sword.getItem();
        nextRoll(player, 0);
        item.hurtEnemy(sword, target, player);
        h.assertTrue(!target.isFullyFrozen(), "unbuffed freeze");
        player.addEffect(new MobEffectInstance(ModEffects.MOONLIGHT_GREATSWORD, 600));
        nextRoll(player, 30);
        item.hurtEnemy(sword, target, player);
        h.assertTrue(!target.isFullyFrozen(), "roll 30 should miss");
        nextRoll(player, 29);
        item.hurtEnemy(sword, target, player);
        h.assertTrue(target.isFullyFrozen(), "no melee proc");
        // 模板只有一格，显式推进一次目标 tick，避免随机测试位置跨区块影响效果结算。
        target.tick();
        h.assertTrue(target.getVehicle() instanceof IceTombEntity, "ice tomb missing");
        h.succeed();
    }
}
