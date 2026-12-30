package com.eldenring.spells.registry;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.entity.AdulasMoonbladeEntity;
import com.eldenring.spells.entity.MoonlightWaveProjectile;
import com.eldenring.spells.entity.AdulasMoonbladeWaveProjectile;
import com.eldenring.spells.entity.academy.AcademyClassroom;
import com.eldenring.spells.entity.academy.AcademyScholarEntity;
import com.eldenring.spells.entity.astrologer.AstrologerEntity;
import com.eldenring.spells.entity.CannonOfHaimaProjectile;
import com.eldenring.spells.entity.CarianGreatswordEntity;
import com.eldenring.spells.entity.CarianPiercerEntity;
import com.eldenring.spells.entity.CarianSlicerEntity;
import com.eldenring.spells.entity.CometProjectile;
import com.eldenring.spells.entity.CometAzurJetEntity;
import com.eldenring.spells.entity.FoundingRainDropEntity;
import com.eldenring.spells.entity.FoundingRainOfStarsEntity;
import com.eldenring.spells.entity.CrystalBarrageShardProjectile;
import com.eldenring.spells.entity.CrystalBurstShardProjectile;
import com.eldenring.spells.entity.GavelOfHaimaEntity;
import com.eldenring.spells.entity.GlintstoneArcProjectile;
import com.eldenring.spells.entity.GlintstoneCometProjectile;
import com.eldenring.spells.entity.LorettaGreatbowProjectile;
import com.eldenring.spells.entity.MagicGlintbladeEntity;
import com.eldenring.spells.entity.PhalanxGlintbladeEntity;
import com.eldenring.spells.entity.GlintstonePebbleProjectile;
import com.eldenring.spells.entity.GlintstoneStarProjectile;
import com.eldenring.spells.entity.GlintstoneStarVolleyEntity;
import com.eldenring.spells.entity.GravityBallProjectile;
import com.eldenring.spells.entity.MeteoriteProjectile;
import com.eldenring.spells.entity.MeteoriteVoidEntity;
import com.eldenring.spells.entity.RockSlingProjectile;
import com.eldenring.spells.entity.GreatGlintstoneShardProjectile;
import com.eldenring.spells.entity.GlintstoneIcecragProjectile;
import com.eldenring.spells.entity.SpiralShardProjectile;
import com.eldenring.spells.entity.StarShowerProjectile;
import com.eldenring.spells.entity.StarlightEntity;
import com.eldenring.spells.entity.StarsOfRuinProjectile;
import com.eldenring.spells.entity.SwiftGlintstoneShardProjectile;
import com.eldenring.spells.entity.TerraMagicaZoneEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, EldenRingSpellsMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<com.eldenring.spells.entity.MagicShieldEntity>> MAGIC_SHIELD =
            ENTITIES.register("magic_shield", () -> EntityType.Builder
                    .<com.eldenring.spells.entity.MagicShieldEntity>of(com.eldenring.spells.entity.MagicShieldEntity::new, MobCategory.MISC)
                    .sized(2.8f, 2.5f).clientTrackingRange(64).updateInterval(1).noSave()
                    .build(id("magic_shield")));

    public static final DeferredHolder<EntityType<?>, EntityType<GlintstonePebbleProjectile>> GLINTSTONE_PEBBLE =
            // 碰撞箱与铁魔法 Magic Missile（0.5×0.5）对齐，命中搜索盒不再偏小
            ENTITIES.register("glintstone_pebble", () ->
                    EntityType.Builder.<GlintstonePebbleProjectile>of(GlintstonePebbleProjectile::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("glintstone_pebble"))
            );

    public static final DeferredHolder<EntityType<?>, EntityType<SwiftGlintstoneShardProjectile>> SWIFT_GLINTSTONE_SHARD =
            ENTITIES.register("swift_glintstone_shard", () ->
                    EntityType.Builder.<SwiftGlintstoneShardProjectile>of(SwiftGlintstoneShardProjectile::new, MobCategory.MISC)
                            .sized(0.32f, 0.32f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("swift_glintstone_shard"))
            );

    /**
     * 辉石弯弧：碰撞箱仅作追踪占位；横向命中体积在 Combat 里按当前半宽计算。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<GlintstoneArcProjectile>> GLINTSTONE_ARC =
            ENTITIES.register("glintstone_arc", () ->
                    EntityType.Builder.<GlintstoneArcProjectile>of(GlintstoneArcProjectile::new, MobCategory.MISC)
                            .sized(0.40f, 0.40f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("glintstone_arc"))
            );

    /**
     * 结晶连弹碎片：迅魔砾同尺寸针状弹，不追踪、短射程。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<CrystalBarrageShardProjectile>> CRYSTAL_BARRAGE_SHARD =
            ENTITIES.register("crystal_barrage_shard", () ->
                    EntityType.Builder.<CrystalBarrageShardProjectile>of(CrystalBarrageShardProjectile::new, MobCategory.MISC)
                            .sized(0.32f, 0.32f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("crystal_barrage_shard"))
            );

    /**
     * 结晶散射碎片：迅魔砾同尺寸针状弹，不追踪、短射程，一次齐射多发。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<CrystalBurstShardProjectile>> CRYSTAL_BURST_SHARD =
            ENTITIES.register("crystal_burst_shard", () ->
                    EntityType.Builder.<CrystalBurstShardProjectile>of(CrystalBurstShardProjectile::new, MobCategory.MISC)
                            .sized(0.32f, 0.32f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("crystal_burst_shard"))
            );

    public static final DeferredHolder<EntityType<?>, EntityType<GreatGlintstoneShardProjectile>> GREAT_GLINTSTONE_SHARD =
            ENTITIES.register("great_glintstone_shard", () ->
                    EntityType.Builder.<GreatGlintstoneShardProjectile>of(GreatGlintstoneShardProjectile::new, MobCategory.MISC)
                            .sized(0.85f, 0.85f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("great_glintstone_shard"))
            );

    public static final DeferredHolder<EntityType<?>, EntityType<GlintstoneIcecragProjectile>> GLINTSTONE_ICECRAG =
            ENTITIES.register("glintstone_icecrag", () ->
                    EntityType.Builder.<GlintstoneIcecragProjectile>of(GlintstoneIcecragProjectile::new, MobCategory.MISC)
                            .sized(0.85f, 0.85f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("glintstone_icecrag"))
            );

    public static final DeferredHolder<EntityType<?>, EntityType<GlintstoneCometProjectile>> GLINTSTONE_COMET =
            ENTITIES.register("glintstone_comet", () ->
                    EntityType.Builder.<GlintstoneCometProjectile>of(GlintstoneCometProjectile::new, MobCategory.MISC)
                            .sized(0.95f, 0.95f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("glintstone_comet"))
            );

    /** 罗蕾塔的大弓：高速追踪彗星箭，碰撞箱与辉石彗星相同。 */
    public static final DeferredHolder<EntityType<?>, EntityType<LorettaGreatbowProjectile>> LORETTA_GREATBOW =
            ENTITIES.register("loretta_greatbow", () ->
                    EntityType.Builder.<LorettaGreatbowProjectile>of(LorettaGreatbowProjectile::new, MobCategory.MISC)
                            .sized(0.95f, 0.95f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("loretta_greatbow"))
            );

    public static final DeferredHolder<EntityType<?>, EntityType<GlintstoneStarProjectile>> GLINTSTONE_STAR =
            ENTITIES.register("glintstone_star", () ->
                    EntityType.Builder.<GlintstoneStarProjectile>of(GlintstoneStarProjectile::new, MobCategory.MISC)
                            .sized(0.34f, 0.34f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("glintstone_star"))
            );

    public static final DeferredHolder<EntityType<?>, EntityType<StarShowerProjectile>> STAR_SHOWER =
            ENTITIES.register("star_shower", () ->
                    EntityType.Builder.<StarShowerProjectile>of(StarShowerProjectile::new, MobCategory.MISC)
                            .sized(0.32f, 0.32f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("star_shower"))
            );

    public static final DeferredHolder<EntityType<?>, EntityType<StarsOfRuinProjectile>> STARS_OF_RUIN =
            ENTITIES.register("stars_of_ruin", () ->
                    EntityType.Builder.<StarsOfRuinProjectile>of(StarsOfRuinProjectile::new, MobCategory.MISC)
                            .sized(0.36f, 0.36f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("stars_of_ruin"))
            );

    /**
     * 创星雨时序实体：不可见，位置即云心；驱动聚云预警、地面光圈与落星批次。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<FoundingRainOfStarsEntity>> FOUNDING_RAIN_OF_STARS =
            ENTITIES.register("founding_rain_of_stars", () ->
                    EntityType.Builder.<FoundingRainOfStarsEntity>of(FoundingRainOfStarsEntity::new, MobCategory.MISC)
                            .sized(0.1f, 0.1f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("founding_rain_of_stars"))
            );

    /**
     * 创星雨落星：细碰撞箱，视觉完全靠曲线光带；撞敌或落地时爆开一小圈。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<FoundingRainDropEntity>> FOUNDING_RAIN_DROP =
            ENTITIES.register("founding_rain_drop", () ->
                    EntityType.Builder.<FoundingRainDropEntity>of(FoundingRainDropEntity::new, MobCategory.MISC)
                            .sized(0.12f, 0.12f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("founding_rain_drop"))
            );

    /**
     * 辉石连发控制器：不可见，只按 tick 依次生成流星，避免 TickTask 把延迟发挤进同一帧。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<GlintstoneStarVolleyEntity>> GLINTSTONE_STAR_VOLLEY =
            ENTITIES.register("glintstone_star_volley", () ->
                    EntityType.Builder.<GlintstoneStarVolleyEntity>of(GlintstoneStarVolleyEntity::new, MobCategory.MISC)
                            .sized(0.1f, 0.1f)
                            .clientTrackingRange(16)
                            .updateInterval(1)
                            .build(id("glintstone_star_volley"))
            );

    public static final DeferredHolder<EntityType<?>, EntityType<CometProjectile>> COMET =
            ENTITIES.register("comet", () ->
                    EntityType.Builder.<CometProjectile>of(CometProjectile::new, MobCategory.MISC)
                            .sized(1.1f, 1.1f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("comet"))
            );

    /**
     * 旋飞魔砾：实体为双螺旋中心轴；两颗彗星在渲染/命中时按欧拉相位展开。
     * 碰撞箱略大于半径，便于客户端追踪与调试。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<SpiralShardProjectile>> SPIRAL_SHARD =
            ENTITIES.register("spiral_shard", () ->
                    EntityType.Builder.<SpiralShardProjectile>of(SpiralShardProjectile::new, MobCategory.MISC)
                            .sized(0.55f, 0.55f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("spiral_shard"))
            );

    /**
     * 星光头顶小星：跟随主人，碰撞箱仅作客户端追踪占位。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<StarlightEntity>> STARLIGHT =
            ENTITIES.register("starlight", () ->
                    EntityType.Builder.<StarlightEntity>of(StarlightEntity::new, MobCategory.MISC)
                            .sized(0.25f, 0.25f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("starlight"))
            );

    /**
     * 魔法之境法阵：静止圆形区域，尺寸由运行时 {@code setRadius} 刷新；
     * 此处初始碰撞箱仅作占位，实际以同步半径为准。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<TerraMagicaZoneEntity>> TERRA_MAGICA_ZONE =
            ENTITIES.register("terra_magica_zone", () ->
                    EntityType.Builder.<TerraMagicaZoneEntity>of(TerraMagicaZoneEntity::new, MobCategory.MISC)
                            .sized(9.0f, 1.2f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("terra_magica_zone"))
            );

    /**
     * 彗星亚兹勒星河喷流：每股从固定原点独立推进，不跨存档恢复。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<CometAzurJetEntity>> COMET_AZUR_JET =
            ENTITIES.register("comet_azur_jet", () ->
                    EntityType.Builder.<CometAzurJetEntity>of(CometAzurJetEntity::new, MobCategory.MISC)
                            .noSave()
                            .sized(0.6f, 0.6f)
                            .clientTrackingRange(96)
                            .updateInterval(1)
                            .build(id("comet_azur_jet"))
            );

    /**
     * 海摩炮弹：受重力的实心辉石球，碰撞箱约 1 格，用于落地与碰敌爆炸。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<CannonOfHaimaProjectile>> CANNON_OF_HAIMA =
            ENTITIES.register("cannon_of_haima", () ->
                    EntityType.Builder.<CannonOfHaimaProjectile>of(CannonOfHaimaProjectile::new, MobCategory.MISC)
                            .sized(0.95f, 0.95f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("cannon_of_haima"))
            );

    /**
     * 海摩大槌：锚在砸地点，视觉为立体巨锤，碰撞箱仅作追踪占位。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<GavelOfHaimaEntity>> GAVEL_OF_HAIMA =
            ENTITIES.register("gavel_of_haima", () ->
                    EntityType.Builder.<GavelOfHaimaEntity>of(GavelOfHaimaEntity::new, MobCategory.MISC)
                            .sized(1.2f, 2.0f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("gavel_of_haima"))
            );

    /**
     * 卡利亚迅剑：服务端斩击锚点，客户端绘制悬浮剑；跟施法者结算扇形伤害。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<CarianSlicerEntity>> CARIAN_SLICER =
            ENTITIES.register("carian_slicer", () ->
                    EntityType.Builder.<CarianSlicerEntity>of(CarianSlicerEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("carian_slicer"))
            );

    /**
     * 卡利亚大剑：服务端斩击锚点，客户端绘制悬浮剑；跟施法者结算扇形伤害。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<CarianGreatswordEntity>> CARIAN_GREATSWORD =
            ENTITIES.register("carian_greatsword", () ->
                    EntityType.Builder.<CarianGreatswordEntity>of(CarianGreatswordEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("carian_greatsword"))
            );

    /**
     * 亚杜拉的月光剑：服务端斩击锚点，客户端绘制悬浮剑；跟施法者结算扇形伤害并每刀射出剑气。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<AdulasMoonbladeEntity>> ADULAS_MOONBLADE =
            ENTITIES.register("adulas_moonblade", () ->
                    EntityType.Builder.<AdulasMoonbladeEntity>of(AdulasMoonbladeEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("adulas_moonblade"))
            );

    public static final DeferredHolder<EntityType<?>, EntityType<MoonlightWaveProjectile>> MOONLIGHT_WAVE =
            ENTITIES.register("moonlight_wave", () ->
                    EntityType.Builder.<MoonlightWaveProjectile>of(MoonlightWaveProjectile::new, MobCategory.MISC)
                            .sized(0.40f, 0.40f).clientTrackingRange(16).updateInterval(1)
                            .noSave().build(id("moonlight_wave")));

    /**
     * 月光剑剑气：碰撞箱仅作追踪占位；横向命中体积在 WaveCombat 里按当前半宽计算。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<AdulasMoonbladeWaveProjectile>> ADULAS_MOONBLADE_WAVE =
            ENTITIES.register("adulas_moonblade_wave", () ->
                    EntityType.Builder.<AdulasMoonbladeWaveProjectile>of(AdulasMoonbladeWaveProjectile::new, MobCategory.MISC)
                            .sized(0.40f, 0.40f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("adulas_moonblade_wave"))
            );

    /**
     * 卡利亚贯刺：服务端突刺锚点，客户端绘制悬浮剑；跟施法者结算扇形伤害。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<CarianPiercerEntity>> CARIAN_PIERCER =
            ENTITIES.register("carian_piercer", () ->
                    EntityType.Builder.<CarianPiercerEntity>of(CarianPiercerEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("carian_piercer"))
            );

    /**
     * 魔法辉剑：先漩涡凝结后飞出。碰撞箱绕凝结点，原点就是盘心。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<MagicGlintbladeEntity>> MAGIC_GLINTBLADE =
            ENTITIES.register("magic_glintblade", () ->
                    EntityType.Builder.<MagicGlintbladeEntity>of(MagicGlintbladeEntity::new, MobCategory.MISC)
                            .sized(0.40f, 0.40f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("magic_glintblade"))
            );

    /**
     * 圆阵辉剑：跟手半圆后自动射出。碰撞箱与魔法辉剑相同，模型复用。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<PhalanxGlintbladeEntity>> PHALANX_GLINTBLADE =
            ENTITIES.register("phalanx_glintblade", () ->
                    EntityType.Builder.<PhalanxGlintbladeEntity>of(PhalanxGlintbladeEntity::new, MobCategory.MISC)
                            .sized(0.40f, 0.40f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("phalanx_glintblade"))
            );

    /**
     * 重力球：无追踪直线紫球。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<GravityBallProjectile>> GRAVITY_BALL =
            ENTITIES.register("gravity_ball", () ->
                    EntityType.Builder.<GravityBallProjectile>of(GravityBallProjectile::new, MobCategory.MISC)
                            .sized(0.45f, 0.45f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("gravity_ball"))
            );

    /**
     * 岩石球：蓄力时悬停在施法者身前，满蓄后飞出。碰撞箱按满尺寸岩石取。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<RockSlingProjectile>> ROCK_SLING =
            ENTITIES.register("rock_sling", () ->
                    EntityType.Builder.<RockSlingProjectile>of(RockSlingProjectile::new, MobCategory.MISC)
                            .sized(0.7f, 0.7f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("rock_sling"))
            );

    /**
     * 陨石：从虚空黑洞倾斜砸下的不追踪石块。碰撞箱按满尺寸陨石取。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<MeteoriteProjectile>> METEORITE =
            ENTITIES.register("meteorite", () ->
                    EntityType.Builder.<MeteoriteProjectile>of(MeteoriteProjectile::new, MobCategory.MISC)
                            .sized(0.8f, 0.8f)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build(id("meteorite"))
            );

    /**
     * 陨石 / 艾斯提陨石的虚空裂缝：施法者前上方的锚点。由 {@code MeteoriteVoidRenderer} 画锯齿黑洞网格，另刷点缀粒子。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<MeteoriteVoidEntity>> METEORITE_VOID =
            ENTITIES.register("meteorite_void", () ->
                    EntityType.Builder.<MeteoriteVoidEntity>of(MeteoriteVoidEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .clientTrackingRange(96)
                            .updateInterval(1)
                            .build(id("meteorite_void"))
            );

    /**
     * 观星者：中立辉石商人法师。仅随观星台结构或生成蛋出现，不自然刷新。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<AstrologerEntity>> ASTROLOGER =
            ENTITIES.register("astrologer", () ->
                    EntityType.Builder.of(AstrologerEntity::new, MobCategory.CREATURE)
                            .sized(0.6f, 1.8f)
                            .clientTrackingRange(64)
                            .build(id("astrologer"))
            );

    /**
     * 学院学者：主动攻击玩家的辉石法师，四间教室各一种实体类型、共用 {@link AcademyScholarEntity}。
     * 目前只经刷怪蛋生成；学院建筑做好后再接结构刷怪。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<AcademyScholarEntity>> KAROLOS_SCHOLAR =
            registerAcademyScholar(AcademyClassroom.KAROLOS);
    public static final DeferredHolder<EntityType<?>, EntityType<AcademyScholarEntity>> TWINSAGE_SCHOLAR =
            registerAcademyScholar(AcademyClassroom.TWINSAGE);
    public static final DeferredHolder<EntityType<?>, EntityType<AcademyScholarEntity>> LAZULI_SCHOLAR =
            registerAcademyScholar(AcademyClassroom.LAZULI);
    public static final DeferredHolder<EntityType<?>, EntityType<AcademyScholarEntity>> OLIVINUS_SCHOLAR =
            registerAcademyScholar(AcademyClassroom.OLIVINUS);

    private ModEntities() {
    }

    /** 学者与观星者同为人形施法者：碰撞箱 0.6×1.8 方块，客户端同步距离 64 方块。 */
    private static DeferredHolder<EntityType<?>, EntityType<AcademyScholarEntity>> registerAcademyScholar(AcademyClassroom classroom) {
        return ENTITIES.register(classroom.entityPath(), () ->
                EntityType.Builder.<AcademyScholarEntity>of(
                                (entityType, level) -> new AcademyScholarEntity(entityType, level, classroom),
                                MobCategory.MONSTER
                        )
                        .sized(0.6f, 1.8f)
                        .clientTrackingRange(64)
                        .build(id(classroom.entityPath()))
        );
    }

    private static String id(String path) {
        return ResourceLocation.fromNamespaceAndPath(EldenRingSpellsMod.MOD_ID, path).toString();
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }
}
