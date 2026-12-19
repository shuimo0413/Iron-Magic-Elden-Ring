package com.eldenring.spells.registry;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.item.AstrologerArmorItem;
import com.eldenring.spells.item.AstrologerStaffItem;
import com.eldenring.spells.item.AzurGlintstoneArmorItem;
import com.eldenring.spells.item.AzurGlintstoneStaffItem;
import com.eldenring.spells.item.CelestialMageArmorItem;
import com.eldenring.spells.item.GlintstoneCrownArmorItem;
import com.eldenring.spells.item.LusatGlintstoneArmorItem;
import com.eldenring.spells.item.LusatGlintstoneStaffItem;
import com.eldenring.spells.item.OriginPotionItem;
import com.eldenring.spells.item.RayaLucariaRobeArmorItem;
import com.eldenring.spells.config.EldenRingServerConfig;
import com.eldenring.spells.item.talisman.MageSphereItem;
import com.eldenring.spells.item.talisman.PrimalGlintstoneBladeItem;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.item.UpgradeOrbItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import java.util.function.Supplier;

/**
 * 本模组物品注册入口。辉石法术不单独注册卷轴物品。
 * <p>
 * 创造栏只用铁魔法通用卷轴 {@code irons_spellbooks:scroll}，法术写在
 * {@link ISpellContainer} 里，因此抄写台可以直接抄。外观由客户端
 * {@code ScrollModel} mixin 切到 {@code item/<spell>_scroll}。
 * <p>
 * 三色辉石碎片与起源辉石是学派触媒（Focus）：放入卷轴锻造台焦点槽可抄对应辉石咒
 *（见 {@link com.eldenring.spells.recipe.GlintstoneScrollRecipes}；取出成品时消耗焦点）。
 * 星星法典 / 起源秘典是辉石学派魔法书，走铁魔法原生 {@link SpellBook}（Curios spellbook 槽）。
 * 观星杖（辉石强度 +10%）/ 亚兹勒的辉石杖（通用法术强度 +10%）是铁魔法 {@link io.redspace.ironsspellbooks.item.weapons.StaffItem} 触媒。
 */
public final class ModItems {
    // Forge 1.20.1 没有 DeferredRegister.Items / createItems，改用普通 DeferredRegister<Item>。
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, EldenRingSpellsMod.MOD_ID);

    /** 学院学者生成蛋底色（RGB）：雷亚卢卡利亚长袍深蓝。 */
    private static final int ACADEMY_ROBE_EGG_COLOR = 0x22305E;

    /**
     * 星星法典：辉石学派魔法书。
     * <p>
     * 套用铁魔法原生 {@link SpellBook}（与烈焰书同类），10 个法术槽；
     * 装备后：辉石法术强度 +10%、最大法力 +200。
     * 物品模型走铁魔法 {@code template_spell_book_model}；客户端注册
     * {@code SpellBookCurioRenderer} 后腰侧显示立体书。
     * 须加入 {@code curios:spellbook} 物品标签才能装进魔法书槽。
     * <p>
     * 必须 {@code stacksTo(1)}：{@link SpellBook} 构造器不会自己限制堆叠，
     * 可堆叠时整叠共用一份法术容器，能拿来复制卷轴。与铁魔法原版魔法书一致。
     */
    public static final RegistryObject<Item> STAR_CODEX = ITEMS.register(
            "star_codex",
            () -> new SpellBook(EldenRingServerConfig.STAR_CODEX_BASE_SLOTS,
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE)).withSpellbookAttributes(
                    new AttributeContainer(
                            ModAttributes.GLINTSTONE_SPELL_POWER,
                            EldenRingServerConfig.STAR_CODEX_GLINTSTONE_POWER_BONUS,
                            AttributeModifier.Operation.MULTIPLY_BASE
                    ),
                    new AttributeContainer(
                            AttributeRegistry.MAX_MANA,
                            EldenRingServerConfig.STAR_CODEX_MAX_MANA_BONUS,
                            AttributeModifier.Operation.ADDITION
                    )
            )
    );

    /**
     * 起源秘典：高阶辉石学派魔法书。
     * <p>
     * 与星星法典同用铁魔法 {@link SpellBook} 模板（12 槽、立体书模型）；
     * 装备后：辉石法术强度 +25%、最大法力 +300。
     * 用起源晶体和传说墨水在锻造台升级星星法典，保留原书法术与扩容；需 {@code curios:spellbook} 标签。
     * 同星星法典必须 {@code stacksTo(1)}，防止堆叠复制卷轴。
     */
    public static final RegistryObject<Item> ORIGIN_CODEX = ITEMS.register(
            "origin_codex",
            () -> new SpellBook(EldenRingServerConfig.ORIGIN_CODEX_BASE_SLOTS,
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)).withSpellbookAttributes(
                    new AttributeContainer(
                            ModAttributes.GLINTSTONE_SPELL_POWER,
                            EldenRingServerConfig.ORIGIN_CODEX_GLINTSTONE_POWER_BONUS,
                            AttributeModifier.Operation.MULTIPLY_BASE
                    ),
                    new AttributeContainer(
                            AttributeRegistry.MAX_MANA,
                            EldenRingServerConfig.ORIGIN_CODEX_MAX_MANA_BONUS,
                            AttributeModifier.Operation.ADDITION
                    )
            )
    );

    /**
     * 观星杖：铁魔法 {@link io.redspace.ironsspellbooks.item.weapons.StaffItem} 触媒。
     * 手持时可右键施法（与铁魔法魔杖相同）；辉石法术强度 +10%。
     */
    public static final RegistryObject<Item> ASTROLOGER_STAFF = ITEMS.register(
            "astrologer_staff",
            AstrologerStaffItem::new
    );

    /**
     * 亚兹勒的辉石杖：铁魔法 {@link io.redspace.ironsspellbooks.item.weapons.StaffItem} 触媒。
     * 主手可右键施法；通用法术强度 +10%，额外吟唱属性与蓝耗由服务端配置决定。
     */
    public static final RegistryObject<Item> AZUR_GLINTSTONE_STAFF = ITEMS.register(
            "azur_glintstone_staff",
            AzurGlintstoneStaffItem::new
    );

    /**
     * 卢瑟特的辉石杖：铁魔法 {@link io.redspace.ironsspellbooks.item.weapons.StaffItem} 触媒。
     * 主手可右键施法；通用法术强度 +30%，主手持有时全学派蓝耗 +50%（倍率由服务端配置决定）。
     */
    public static final RegistryObject<Item> LUSAT_GLINTSTONE_STAFF = ITEMS.register(
            "lusat_glintstone_staff",
            LusatGlintstoneStaffItem::new
    );

    /**
     * 观星者套装：观星者 NPC 默认穿着。每件提供铁魔法原生学派护甲同级的护甲值、
     * 125 最大法力、10% 辉石法术强度与 5% 通用法术强度；长袍额外拥有一个可灌注法术槽。
     * 暂不可制作，不进创造栏（见 {@link ModCreativeTabs}）。
     */
    public static final RegistryObject<Item> ASTROLOGER_HAT = ITEMS.register(
            "astrologer_hat",
            () -> new AstrologerArmorItem(
                    ArmorItem.Type.HELMET,
                    schoolArmorProperties(ArmorItem.Type.HELMET)
            )
    );

    public static final RegistryObject<Item> ASTROLOGER_ROBE = ITEMS.register(
            "astrologer_robe",
            () -> new AstrologerArmorItem(
                    ArmorItem.Type.CHESTPLATE,
                    schoolArmorProperties(ArmorItem.Type.CHESTPLATE)
            )
    );

    public static final RegistryObject<Item> ASTROLOGER_LEGGINGS = ITEMS.register(
            "astrologer_leggings",
            () -> new AstrologerArmorItem(
                    ArmorItem.Type.LEGGINGS,
                    schoolArmorProperties(ArmorItem.Type.LEGGINGS)
            )
    );

    public static final RegistryObject<Item> ASTROLOGER_BOOTS = ITEMS.register(
            "astrologer_boots",
            () -> new AstrologerArmorItem(
                    ArmorItem.Type.BOOTS,
                    schoolArmorProperties(ArmorItem.Type.BOOTS)
            )
    );

    /** 学院辉石头冠：四种造型各自注册，沿用铁魔法学派头盔的耐久和法术属性。 */
    public static final RegistryObject<Item> KAROLOS_GLINTSTONE_CROWN = registerGlintstoneCrown("karolos_glintstone_crown");
    public static final RegistryObject<Item> LAZULI_GLINTSTONE_CROWN = registerGlintstoneCrown("lazuli_glintstone_crown");
    public static final RegistryObject<Item> OLIVINUS_GLINTSTONE_CROWN = registerGlintstoneCrown("olivinus_glintstone_crown");
    public static final RegistryObject<Item> TWINSAGE_GLINTSTONE_CROWN = registerGlintstoneCrown("twinsage_glintstone_crown");

    /** 学院长袍：整件占用胸甲槽，沿用学派胸甲属性，并提供一个可灌注法术槽。 */
    public static final RegistryObject<Item> RAYA_LUCARIA_ROBE = ITEMS.register(
            "raya_lucaria_robe",
            () -> new RayaLucariaRobeArmorItem(
                    schoolArmorProperties(ArmorItem.Type.CHESTPLATE)
            )
    );

    /**
     * 星辰法师套装：每件提供铁魔法原生学派护甲同级的护甲值、125 最大法力、
     * 10% 辉石法术强度与 5% 通用法术强度；长袍额外拥有一个可灌注法术槽。
     */
    public static final RegistryObject<Item> CELESTIAL_MAGE_HAT = ITEMS.register(
            "celestial_mage_hat",
            () -> new CelestialMageArmorItem(
                    ArmorItem.Type.HELMET,
                    schoolArmorProperties(ArmorItem.Type.HELMET)
            )
    );

    public static final RegistryObject<Item> CELESTIAL_MAGE_ROBE = ITEMS.register(
            "celestial_mage_robe",
            () -> new CelestialMageArmorItem(
                    ArmorItem.Type.CHESTPLATE,
                    schoolArmorProperties(ArmorItem.Type.CHESTPLATE)
            )
    );

    public static final RegistryObject<Item> CELESTIAL_MAGE_LEGGINGS = ITEMS.register(
            "celestial_mage_leggings",
            () -> new CelestialMageArmorItem(
                    ArmorItem.Type.LEGGINGS,
                    schoolArmorProperties(ArmorItem.Type.LEGGINGS)
            )
    );

    public static final RegistryObject<Item> CELESTIAL_MAGE_BOOTS = ITEMS.register(
            "celestial_mage_boots",
            () -> new CelestialMageArmorItem(
                    ArmorItem.Type.BOOTS,
                    schoolArmorProperties(ArmorItem.Type.BOOTS)
            )
    );

    /**
     * 亚兹勒套装四部位；每件提供铁魔法原生学派护甲同级的护甲值、125 最大法力、
     * 10% 辉石法术强度与 5% 通用法术强度；长袍额外拥有一个可灌注法术槽。
     */
    public static final RegistryObject<Item> AZUR_GLINTSTONE_CROWN = ITEMS.register(
            "azur_glintstone_crown",
            () -> new AzurGlintstoneArmorItem(
                    ArmorItem.Type.HELMET,
                    schoolArmorProperties(ArmorItem.Type.HELMET)
            )
    );

    public static final RegistryObject<Item> AZUR_GLINTSTONE_ROBE = ITEMS.register(
            "azur_glintstone_robe",
            () -> new AzurGlintstoneArmorItem(
                    ArmorItem.Type.CHESTPLATE,
                    schoolArmorProperties(ArmorItem.Type.CHESTPLATE)
            )
    );

    public static final RegistryObject<Item> AZUR_GLINTSTONE_LEGGINGS = ITEMS.register(
            "azur_glintstone_leggings",
            () -> new AzurGlintstoneArmorItem(
                    ArmorItem.Type.LEGGINGS,
                    schoolArmorProperties(ArmorItem.Type.LEGGINGS)
            )
    );

    public static final RegistryObject<Item> AZUR_GLINTSTONE_BOOTS = ITEMS.register(
            "azur_glintstone_boots",
            () -> new AzurGlintstoneArmorItem(
                    ArmorItem.Type.BOOTS,
                    schoolArmorProperties(ArmorItem.Type.BOOTS)
            )
    );

    /** 卢瑟特套装四部位；复用学派护甲耐久、属性和胸甲灌注机制。 */
    public static final RegistryObject<Item> LUSAT_GLINTSTONE_CROWN = ITEMS.register(
            "lusat_glintstone_crown",
            () -> new LusatGlintstoneArmorItem(
                    ArmorItem.Type.HELMET,
                    schoolArmorProperties(ArmorItem.Type.HELMET)
            )
    );

    public static final RegistryObject<Item> LUSAT_GLINTSTONE_ROBE = ITEMS.register(
            "lusat_glintstone_robe",
            () -> new LusatGlintstoneArmorItem(
                    ArmorItem.Type.CHESTPLATE,
                    schoolArmorProperties(ArmorItem.Type.CHESTPLATE)
            )
    );

    public static final RegistryObject<Item> LUSAT_GLINTSTONE_LEGGINGS = ITEMS.register(
            "lusat_glintstone_leggings",
            () -> new LusatGlintstoneArmorItem(
                    ArmorItem.Type.LEGGINGS,
                    schoolArmorProperties(ArmorItem.Type.LEGGINGS)
            )
    );

    public static final RegistryObject<Item> LUSAT_GLINTSTONE_BOOTS = ITEMS.register(
            "lusat_glintstone_boots",
            () -> new LusatGlintstoneArmorItem(
                    ArmorItem.Type.BOOTS,
                    schoolArmorProperties(ArmorItem.Type.BOOTS)
            )
    );

    /**
     * 青色辉石碎片。学院弹道 / 场地 / 海摩等咒的抄写材料（焦点槽，抄成消耗）。
     */
    public static final RegistryObject<Item> CYAN_GLINTSTONE_SHARD = ITEMS.register(
            "cyan_glintstone_shard",
            () -> new Item(new Item.Properties())
    );

    /**
     * 蓝色辉石碎片。卡利亚近战 / 辉剑阵等咒的抄写材料（焦点槽，抄成消耗）。
     */
    public static final RegistryObject<Item> BLUE_GLINTSTONE_SHARD = ITEMS.register(
            "blue_glintstone_shard",
            () -> new Item(new Item.Properties())
    );

    /**
     * 紫色辉石碎片。重力系咒的抄写材料（焦点槽，抄成消耗）。
     */
    public static final RegistryObject<Item> PURPLE_GLINTSTONE_SHARD = ITEMS.register(
            "purple_glintstone_shard",
            () -> new Item(new Item.Properties())
    );

    /**
     * 冰霜辉石精华：辉石冰块等冷辉石咒的铸卷焦点。
     * 工作台：冰封骨头 + 青/蓝/紫辉石碎片（三色等价）。抄卷时消耗。
     */
    public static final RegistryObject<Item> FROST_GLINTSTONE_ESSENCE = ITEMS.register(
            "frost_glintstone_essence",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE))
    );

    /**
     * 辉石符文：辉石学派材料符文，与铁魔法学派符文同级。
     * 合成：八个辉石碎片（青/蓝/紫均可）围一圈，中间放空白符文。
     */
    public static final RegistryObject<Item> GLINTSTONE_RUNE = ITEMS.register(
            "glintstone_rune",
            () -> new Item(new Item.Properties())
    );

    /**
     * 辉石升级法球：铁魔法奥术砧升级球。
     * <p>
     * 与火/冰等学派法球同机制：镶嵌后辉石法术强度 +5%（{@code MULTIPLY_BASE}；1.21 线写作 {@code add_multiplied_base}）。
     * 类型由 datapack {@code iss_elden_ring:glintstone_power} 定义；合成用空白升级法球 + 八枚辉石符文。
     * <p>
     * 1.20.1 没有数据组件（{@code ComponentRegistry} 是空壳），升级球类型改为构造器直传
     * {@link ResourceKey}，效果与旧 {@code .component(UPGRADE_ORB_TYPE, key)} 相同。
     */
    public static final RegistryObject<Item> GLINTSTONE_UPGRADE_ORB = ITEMS.register(
            "glintstone_upgrade_orb",
            () -> new UpgradeOrbItem(
                    new Item.Properties()
                            .rarity(Rarity.UNCOMMON)
                            .fireResistant(),
                    ResourceKey.create(
                            UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY,
                            new ResourceLocation(
                                    EldenRingSpellsMod.MOD_ID,
                                    "glintstone_power"
                            )
                    )
            )
    );

    /**
     * 起源晶体：八辉石晶簇围下界之星合成；投入炼药锅与粗制药水炼成起源药剂。
     */
    public static final RegistryObject<Item> ORIGIN_CRYSTAL = ITEMS.register(
            "origin_crystal",
            () -> new Item(new Item.Properties())
    );

    /**
     * 起源辉石：喝下起源药剂死亡后在原地悬浮掉落；不可合成。
     * 亦为毁灭流星 / 创星雨 / 彗星亚兹勒的抄写材料（焦点槽，抄成消耗）。
     */
    public static final RegistryObject<Item> ORIGIN_GLINTSTONE = ITEMS.register(
            "origin_glintstone",
            () -> new Item(new Item.Properties())
    );

    /**
     * 起源药剂：炼药锅装瓶产物；饮用后代码处死并掉落起源辉石；恒带附魔光。
     * 堆叠上限 16，与铁魔法 elixir 接近。
     */
    public static final RegistryObject<Item> ORIGIN_POTION = ITEMS.register(
            "origin_potion",
            () -> new OriginPotionItem(new Item.Properties().stacksTo(16))
    );

    // 灵药圣杯瓶未完成：保留实现，暂时注释注册，避免物品进入注册表 / 创造栏。
    /*
    public static final RegistryObject<Item> PHYSICK_FLASK = ITEMS.register(
            "physick_flask",
            () -> new PhysickFlaskItem(new Item.Properties().rarity(Rarity.RARE))
    );
    */

    // 下个版本暂不更新灵药露滴；保留实现，暂时注释注册，避免物品进入注册表。
    /*
    public static final RegistryObject<Item> BLUE_SECRET_TEAR = ITEMS.register(
            "blue_secret_tear",
            () -> new BlueSecretTear(new Item.Properties().rarity(Rarity.RARE))
    );

    public static final RegistryObject<Item> FIRE_PIERCING_TEAR = ITEMS.register(
            "fire_piercing_tear",
            () -> new FirePiercingTear(new Item.Properties().rarity(Rarity.RARE))
    );

    public static final RegistryObject<Item> LIGHTNING_PIERCING_TEAR = ITEMS.register(
            "lightning_piercing_tear",
            () -> new LightningPiercingTear(new Item.Properties().rarity(Rarity.RARE))
    );

    public static final RegistryObject<Item> HOLY_PIERCING_TEAR = ITEMS.register(
            "holy_piercing_tear",
            () -> new HolyPiercingTear(new Item.Properties().rarity(Rarity.RARE))
    );
    */

    /**
     * 卡利亚迅剑视觉用物品：只给挥砍时 {@code ItemRenderer} 绘制悬浮像素剑。
     * 不进创造栏，玩家不会当武器用。
     */
    public static final RegistryObject<Item> CARIAN_SLICER_SWORD = ITEMS.register(
            "carian_slicer_sword",
            () -> new Item(new Item.Properties())
    );

    /**
     * 卡利亚大剑视觉用物品：只给挥砍时绘制悬浮像素剑。
     * 贴图像素与迅剑相同，模型 JSON / display 是大剑自己的，改 JSON 不会动迅剑。
     * 不进创造栏。
     */
    public static final RegistryObject<Item> CARIAN_GREATSWORD_SWORD = ITEMS.register(
            "carian_greatsword_sword",
            () -> new Item(new Item.Properties())
    );

    /**
     * 亚杜拉的月光剑视觉用物品：挥砍时悬浮的冰蓝白像素剑。
     * 像素形状与卡利亚大剑相同（工具链脚本重染），模型 JSON / display 是自己的。不进创造栏。
     */
    public static final RegistryObject<Item> ADULAS_MOONBLADE_SWORD = ITEMS.register(
            "adulas_moonblade_sword",
            () -> new Item(new Item.Properties())
    );

    /**
     * 卡利亚贯刺视觉用物品：贴图从大剑拷出，模型 JSON / display 是贯刺自己的。
     * 不进创造栏。
     */
    public static final RegistryObject<Item> CARIAN_PIERCER_SWORD = ITEMS.register(
            "carian_piercer_sword",
            () -> new Item(new Item.Properties())
    );

    /**
     * 源辉石刀：Curios 护符。降低 15% 最大生命值，并减少 25% 全学派蓝耗。
     */
    public static final RegistryObject<Item> PRIMAL_GLINTSTONE_BLADE = ITEMS.register(
            "primal_glintstone_blade",
            () -> new PrimalGlintstoneBladeItem(
                    new Item.Properties().rarity(Rarity.EPIC)
            )
    );

    /**
     * 魔法师球护符：Curios 护符。佩戴时全局法术强度 +5%（铁魔法 {@code SPELL_POWER}）。
     * 须加入 {@code curios:charm} 物品标签才能装进护符槽。
     */
    public static final RegistryObject<Item> MAGE_SPHERE = ITEMS.register(
            "mage_sphere",
            () -> new MageSphereItem(
                    new Item.Properties().rarity(Rarity.UNCOMMON)
            )
    );

    /**
     * 观星者生成蛋：供旧存档补放与调试。主体色深紫、高亮金星。
     */
    public static final RegistryObject<Item> ASTROLOGER_SPAWN_EGG = ITEMS.register(
            "astrologer_spawn_egg",
            () -> new ForgeSpawnEggItem(
                    ModEntities.ASTROLOGER,
                    0x4B237A,
                    0xFFD85A,
                    new Item.Properties()
            )
    );

    /**
     * 学院学者生成蛋：底色统一为雷亚卢卡利亚长袍的深蓝，斑点色区分教室
     *（卡勒罗斯金、双贤青铜、拉兹利青金石蓝、奥利维尼斯橄榄绿）。
     */
    public static final RegistryObject<Item> KAROLOS_SCHOLAR_SPAWN_EGG = ITEMS.register(
            "karolos_scholar_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.KAROLOS_SCHOLAR, ACADEMY_ROBE_EGG_COLOR, 0xD9B44A, new Item.Properties())
    );

    public static final RegistryObject<Item> TWINSAGE_SCHOLAR_SPAWN_EGG = ITEMS.register(
            "twinsage_scholar_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TWINSAGE_SCHOLAR, ACADEMY_ROBE_EGG_COLOR, 0xB87333, new Item.Properties())
    );

    public static final RegistryObject<Item> LAZULI_SCHOLAR_SPAWN_EGG = ITEMS.register(
            "lazuli_scholar_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.LAZULI_SCHOLAR, ACADEMY_ROBE_EGG_COLOR, 0x3A6FD8, new Item.Properties())
    );

    public static final RegistryObject<Item> OLIVINUS_SCHOLAR_SPAWN_EGG = ITEMS.register(
            "olivinus_scholar_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.OLIVINUS_SCHOLAR, ACADEMY_ROBE_EGG_COLOR, 0x7FB241, new Item.Properties())
    );

    static {
        // BlockItem 与方块同 id；必须在 ModBlocks 已向总线注册之后再 register(ITEMS)。
        // NeoForge 的 registerSimpleBlockItem(DeferredBlock) 在 Forge 不存在，改为显式 new BlockItem。
        for (ModBlocks.ColorSet set : ModBlocks.BY_COLOR.values()) {
            ITEMS.register(set.color.idPrefix() + "_glintstone_block",
                    () -> new BlockItem(set.crystalBlock.get(), new Item.Properties()));
            ITEMS.register(set.color.idPrefix() + "_glintstone_cluster",
                    () -> new BlockItem(set.cluster.get(), new Item.Properties()));
        }
    }

    /** 黄金树树叶方块物品。 */
    public static final RegistryObject<Item> GOLDEN_TREE_LEAVES = ITEMS.register(
            "golden_tree_leaves",
            () -> new BlockItem(ModBlocks.GOLDEN_TREE_LEAVES.get(), new Item.Properties())
    );

    /** 魔法之境生成器物品。 */
    public static final RegistryObject<Item> TERRA_MAGICA_GENERATOR = ITEMS.register("terra_magica_generator",
            () -> new BlockItem(ModBlocks.TERRA_MAGICA_GENERATOR.get(), new Item.Properties()));

    private ModItems() {
    }

    /** 学派护甲耐久的基准值，与 1.21.1 分支调用 {@code armorType.getDurability(37)} 时传入的一致。 */
    private static final int SCHOOL_ARMOR_BASE_DURABILITY = 37;

    /**
     * 按 1.21.1 的 {@code ArmorItem.Type#getDurability(int)} 公式换算学派护甲耐久。
     * <p>
     * 为什么要本地算：1.20.1 的 {@link ArmorItem.Type} 只有 {@code getSlot()} / {@code getName()}，
     * 没有 1.21 才加入的 {@code getDurability(int)}；而 1.20.1 的 {@code ArmorItem} 构造器会用
     * {@code material.getDurabilityForType(type)} 走 {@code defaultDurability}，与 1.21.1 分支
     * 「按 37 × 部位倍率」的显式取值不是一回事。倍率取自 1.21.1 {@code ArmorItem$Type} 的常量定义。
     * 注：{@code Properties#durability} 会先占位，{@code defaultDurability} 只在未设置时生效，
     * 所以显式赋值能稳定压过材质默认值，两分支耐久完全一致。
     */
    private static int schoolArmorDurability(ArmorItem.Type armorType) {
        int durabilityMultiplier = switch (armorType) {
            case HELMET -> 11;
            case CHESTPLATE -> 16;
            case LEGGINGS -> 15;
            case BOOTS -> 13;
        };
        return SCHOOL_ARMOR_BASE_DURABILITY * durabilityMultiplier;
    }

    /** 注册使用独立几何和贴图的学派头盔，避免四份属性与耐久配置漂移。 */
    private static RegistryObject<Item> registerGlintstoneCrown(String crownName) {
        return ITEMS.register(crownName,
                () -> new GlintstoneCrownArmorItem(crownName, schoolArmorProperties(ArmorItem.Type.HELMET)));
    }

    /** 观星者 / 星辰法师 / 学院头冠共用学派护甲耐久与稀有度。 */
    private static Item.Properties schoolArmorProperties(ArmorItem.Type armorType) {
        return new Item.Properties()
                .stacksTo(1)
                .rarity(Rarity.RARE)
                .durability(schoolArmorDurability(armorType));
    }

    /**
     * 生成一张铁魔法通用卷轴并写入指定法术。
     *
     * @param spell      要写入的法术
     * @param spellLevel 法术等级（从 {@link AbstractSpell#getMinLevel()} 到 {@link AbstractSpell#getMaxLevel()}）
     */
    public static ItemStack createFilledScroll(Supplier<AbstractSpell> spell, int spellLevel) {
        ItemStack stack = new ItemStack(ItemRegistry.SCROLL.get());
        ISpellContainer.createScrollContainer(spell.get(), spellLevel, stack);
        return stack;
    }

    /** 创造栏图标用：1 级辉石魔砾通用卷轴。 */
    public static ItemStack createFilledScroll(int spellLevel) {
        return createFilledScroll(ModSpells.GLINTSTONE_PEBBLE, spellLevel);
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
