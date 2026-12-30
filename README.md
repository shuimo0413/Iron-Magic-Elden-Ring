# Iron's Spells 'n Spellbooks: Elden Ring（Iron的法术与魔法书：艾尔登法环）

Minecraft **1.21.1** / **NeoForge** 扩展模组。依赖 [Iron's Spells 'n Spellbooks](https://iron.wiki/developers/)，在铁魔法施法管线上加《艾尔登法环》风格法术、辉石学派、装备与地下辉石矿洞 / 观星台。
1.20.1-forge分支为纯ai产物

模组 ID：`iss_elden_ring`  
当前版本：`1.0.0`

> 这不是独立魔法系统。按键、扣蓝、冷却、法术书仍走铁魔法；本模组只补「出手之后干什么」。

## 需要什么

| 组件 | 版本 |
|------|------|
| Minecraft | 1.21.1 |
| NeoForge | ≥ 21.1.200（开发编译用 21.1.248） |
| JDK | **21**（不要用 24） |
| Iron's Spells 'n Spellbooks | 1.21.1-3.16.1 及以上 |
| Iron's Spellbooks Lib | 1.21.1-1.1.0 及以上（对齐 3.16.1） |

运行时还会拉 Curios、GeckoLib、PlayerAnimator（铁魔法自己的依赖）。把本模组 jar 和铁魔法一起放进 `mods/` 即可。

### 可选：Apotheosis x Iron's Spellbooks Compat

无兼容模组可正常游玩。完整施法向词缀 / 宝石加成请装 [Apotheosis x Iron's Spellbooks Compat](https://www.curseforge.com/minecraft/mc-mods/apotheosis-x-irons-spellbooks-compat)（内部 ID `irons_apothic`），并连带其依赖的 [Apotheosis](https://www.curseforge.com/minecraft/mc-mods/apotheosis) **≥ 8.5.2**。

本模组通过 datapack 往 `irons_apothic` 挂辉石学派：法术强度、蓝耗减免、法术等级词缀，以及「辉石棱晶」宝石。仅装神化本体时，护甲仍可参与神化重铸；杖 / 魔法书的施法词缀需要上述兼容模组。

---

## 内容一览

### 辉石学派与抄写材料

独立学派 `iss_elden_ring:glintstone`（显示名「辉石」），带自己的法术强度 / 抗性属性和伤害类型。

三色辉石碎片 / 起源辉石是学派触媒（Focus）：放进铁魔法**卷轴锻造台**的焦点槽抄写卷轴（取出成品时消耗焦点）。不同材料只能抄对应咒：

| 焦点 | 图标 | 可抄范围 |
|------|------|----------|
| 青色辉石碎片 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/cyan_glintstone_shard.png" width="32" alt="青色辉石碎片"> | 学院魔法、星光、魔法之境、海摩等 |
| 蓝色辉石碎片 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/blue_glintstone_shard.png" width="32" alt="蓝色辉石碎片"> | 卡利亚近战、辉剑 / 圆阵 |
| 紫色辉石碎片 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/purple_glintstone_shard.png" width="32" alt="紫色辉石碎片"> | 重力球、碎星 |
| 起源辉石 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/origin_glintstone.png" width="32" alt="起源辉石"> | 毁灭流星、创星雨、彗星亚兹勒 |

碎片可从地下辉石矿洞、观星台箱子、观星者交易获得；9 个碎片 ↔ 1 个同色辉石水晶块（可来回拆合）。

起源辉石获取：

- 普通模式：炼金锅用起源晶体 + 粗制药水炼成起源药剂 → 饮用后死亡，原地留下悬浮起源辉石
- **极限模式**：观星者直接出售（1 下界之星 + 64 绿宝石 → 1 起源辉石），避免极限下无法回档

卷轴用铁魔法通用卷轴物品，外观按法术切到本模组贴图。创造栏「艾尔登法环法术」里能拿到碎片、水晶和对应卷轴。

### 追踪排除（按键）

默认 **按住 X + 按下 C** 打开「辉石追踪排除」菜单（可在「控制」里改键）：可勾选不追踪玩家 / 和平 / 中立 / 敌对生物。

---

## 配方

下列配方均来自 `src/main/resources/data/iss_elden_ring/recipe/`。形状以游戏内 JEI / 工作台为准；这里只列材料与来源，不画易错的手写格子。

### 材料

| 产物 | 图标 | 配方文件 | 材料 |
|------|------|----------|------|
| 起源晶体 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/origin_crystal.png" width="32" alt="起源晶体"> | `origin_crystal.json` | 8×辉石水晶簇（`#iss_elden_ring:glintstone_clusters`）+ 1×下界之星 |
| 辉石符文 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/glintstone_rune.png" width="32" alt="辉石符文"> | `glintstone_rune.json` | 8×辉石碎片（`#iss_elden_ring:glintstone_shards`）+ 1×`irons_spellbooks:blank_rune` |
| 辉石升级法球 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/upgrade_orb_glintstone.png" width="32" alt="辉石升级法球"> | `glintstone_upgrade_orb.json` | 8×辉石符文 + 1×`irons_spellbooks:upgrade_orb`（镶嵌后辉石强度 +5%） |
| 起源药剂 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/origin_potion.png" width="32" alt="起源药剂"> | `alchemist_cauldron/brew_origin_potion.json` | 炼金锅：粗制药水 + 起源晶体 → 装瓶 |

三色碎片 ↔ 同色水晶块：`*_glintstone_block.json` / `*_glintstone_shard_from_block.json`（9 碎 ↔ 1 块）。

### 卡利亚骑士剑

主手持剑，点按右键直接劈斩，按住右键举剑蓄力，松开后向前下劈。每次升段时剑身变大并发出共鸣。战技 **伟哉卡利亚** 仅随剑获得，没有卷轴。

| 默认蓄力 | 基础伤害 | 前方距离 | 总宽度 |
|---|---:|---:|---:|
| 不足 0.8 秒 | 12 | 4 格 | 1.6 格 |
| 0.8 秒起 | 18 | 6 格 | 2.4 格 |
| 1.6 秒起 | 24 | 8 格 | 3.2 格 |

在工作台中列从上到下放蓝色辉石碎片、蓝色辉石碎片、钻石剑，再在中排左右各放一个奥术锭（`irons_spellbooks:arcane_ingot`）。也可使用 `/give @s iss_elden_ring:carian_knights_sword`。

服务器可在 `iss_elden_ring-server.toml` 的 `carian_grandeur` 段调节蓄力、伤害和范围。法力与冷却受铁魔法的武器施法设置影响。

### 法杖与魔法书

| 产物 | 图标 | 效果 | 配方文件 | 材料 |
|------|------|------|----------|------|
| 观星杖 | <img src="模型/预览/astrologer_staff.png" width="48" alt="观星杖"> | 主手施法；辉石强度 +10% | `astrologer_staff.json` | 4×辉石碎片（`#iss_elden_ring:glintstone_shards`）+ 1×`irons_spellbooks:arcane_ingot` + 2×木棍（`#c:rods/wooden`） |
| 亚兹勒的辉石杖 | <img src="模型/预览/azur_glintstone_staff.png" width="48" alt="亚兹勒的辉石杖"> | 辉石 +10%；吟唱 -15%；蓝耗 ×1.20 | `azur_glintstone_staff.json` | 6×青色辉石碎片 + 1×起源晶体 + 1×观星杖 + 1×`irons_spellbooks:arcane_ingot` |
| 星星法典 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/star_codex.png" width="32" alt="星星法典"> | 10 槽；辉石 +10%、最大法力 +200 | `star_codex.json` | 4×辉石碎片 + 2×`irons_spellbooks:arcane_ingot` + 1×`irons_spellbooks:ruined_book` |
| 起源秘典 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/origin_codex.png" width="32" alt="起源秘典"> | 12 槽；辉石 +25%、最大法力 +300 | `origin_codex.json` | 5×`irons_spellbooks:arcane_ingot` + 1×起源晶体 + 2×`irons_spellbooks:magic_cloth` + 1×星星法典 |

亚兹勒杖数值在 `iss_elden_ring-server.toml` → `equipment.azur_staff`：`castTimeReduction` 默认 `0.15`，`manaCostMultiplier` 默认 `1.20`。持续施法按铁魔法规则延长持续时间，不加速脉冲，也不缩短彗星亚兹勒自定义预热。

观星杖也可从观星者处购买（概率）；星星法典同理。

### 星辰法师套装

每件：护甲值对齐铁魔法学派护甲；+125 最大法力；+10% 辉石强度；+5% 通用法术强度。长袍额外 1 个可灌注法术槽。材料均为 `irons_spellbooks:magic_cloth` + 辉石符文。

| 部位 | 图标 | 配方文件 |
|------|------|----------|
| 宽檐帽 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/celestial_mage_hat.png" width="32" alt="星辰法师宽檐帽"> | `celestial_mage_hat.json` |
| 长袍 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/celestial_mage_robe.png" width="32" alt="星辰法师长袍"> | `celestial_mage_robe.json` |
| 护腿 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/celestial_mage_leggings.png" width="32" alt="星辰法师护腿"> | `celestial_mage_leggings.json` |
| 长靴 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/celestial_mage_boots.png" width="32" alt="星辰法师长靴"> | `celestial_mage_boots.json` |

观星者套装属性与星辰法师相同，为观星者 NPC 默认穿着，**暂不可制作**、不进创造栏。

### 护符（Curios charm 槽）

| 物品 | 图标 | 效果 | 获取 |
|------|------|------|------|
| 魔法师球 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/mage_sphere.png" width="32" alt="魔法师球"> | 法术强度 +5% | `mage_sphere.json`：3×青 + 2×蓝 + 2×紫碎片 + 1×`irons_spellbooks:arcane_ingot`；或观星台塔顶箱子 |
| 源辉石刀 | <img src="src/main/resources/assets/iss_elden_ring/textures/item/primal_glintstone_blade.png" width="32" alt="源辉石刀"> | 蓝耗 -25%；最大生命 -15%；法术攻击 +7% | 无合成配方；观星者出售（32–64 绿宝石） |

---

## 法术（27）

图标为游戏内法术图标。卷轴外观见 `textures/item/*_scroll.png`。

### 辉石弹道

| | 法术 | 抄写焦点 |
|---|------|----------|
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/glintstone_pebble.png" width="24" alt=""> | 辉石魔砾 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/swift_glintstone_shard.png" width="24" alt=""> | 辉石迅魔砾 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/great_glintstone_shard.png" width="24" alt=""> | 辉石大魔砾 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/glintstone_comet.png" width="24" alt=""> | 辉石彗星 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/glintstone_stars.png" width="24" alt=""> | 辉石流星 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/star_shower.png" width="24" alt=""> | 流星雨 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/stars_of_ruin.png" width="24" alt=""> | 毁灭流星 | 起源 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/comet.png" width="24" alt=""> | 帚星 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/spiral_shard.png" width="24" alt=""> | 旋飞魔砾 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/glintstone_arc.png" width="24" alt=""> | 辉石弯弧 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/crystal_barrage.png" width="24" alt=""> | 结晶连弹 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/crystal_burst.png" width="24" alt=""> | 结晶散射 | 青 |

### 持续 / 场地

| | 法术 | 抄写焦点 |
|---|------|----------|
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/starlight.png" width="24" alt=""> | 星光 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/terra_magica.png" width="24" alt=""> | 魔法之境 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/comet_azur.png" width="24" alt=""> | 彗星亚兹勒 | 起源 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/founding_rain_of_stars.png" width="24" alt=""> | 创星雨 | 起源 |

### 近战 / 卡利亚 / 海摩

| | 法术 | 抄写焦点 |
|---|------|----------|
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/gavel_of_haima.png" width="24" alt=""> | 海摩大槌 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/cannon_of_haima.png" width="24" alt=""> | 海摩炮弹 | 青 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/carian_slicer.png" width="24" alt=""> | 卡利亚迅剑 | 蓝 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/carian_greatsword.png" width="24" alt=""> | 卡利亚大剑 | 蓝 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/carian_piercer.png" width="24" alt=""> | 卡利亚贯刺 | 蓝 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/magic_glintblade.png" width="24" alt=""> | 魔法辉剑 | 蓝 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/glintblade_phalanx.png" width="24" alt=""> | 辉剑圆阵 | 蓝 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/carian_phalanx.png" width="24" alt=""> | 卡利亚圆阵 | 蓝 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/greatblade_phalanx.png" width="24" alt=""> | 巨剑阵 | 蓝 |

### 重力

| | 法术 | 抄写焦点 |
|---|------|----------|
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/gravity_ball.png" width="24" alt=""> | 重力球 | 紫 |
| <img src="src/main/resources/assets/iss_elden_ring/textures/gui/spell_icons/collapsing_stars.png" width="24" alt=""> | 碎星 | 紫 |

起源系法术伤害类型为**魔法伤害**（非独立起源伤害）。

---

## 世界

### 辉石矿洞

地下洞穴表面会刷三色辉石矿物：水晶块 + 完整水晶簇。一洞一色、不生长、没有矿石矿脉，也不新挖空洞。密度在 `config/iss_elden_ring-common.toml`。

| 青色 | 蓝色 | 紫色 |
|------|------|------|
| <img src="src/main/resources/assets/iss_elden_ring/textures/block/cyan_glintstone_cluster.png" width="48" alt="青簇"> <img src="src/main/resources/assets/iss_elden_ring/textures/block/cyan_glintstone_block.png" width="48" alt="青块"> | <img src="src/main/resources/assets/iss_elden_ring/textures/block/blue_glintstone_cluster.png" width="48" alt="蓝簇"> <img src="src/main/resources/assets/iss_elden_ring/textures/block/blue_glintstone_block.png" width="48" alt="蓝块"> | <img src="src/main/resources/assets/iss_elden_ring/textures/block/purple_glintstone_cluster.png" width="48" alt="紫簇"> <img src="src/main/resources/assets/iss_elden_ring/textures/block/purple_glintstone_block.png" width="48" alt="紫块"> |

### 观星台（星象观测台）

结构 ID：`iss_elden_ring:star_observation_platform`（jigsaw，地表 `surface_structures`）。模板为法环风格魔法师塔 NBT，贴地高度图 `WORLD_SURFACE_WG`，地形适配 `beard_box`。

| 项 | 值 | 来源 |
|----|-----|------|
| 生物群系 | `#minecraft:is_mountain`（山脉标签） | `tags/worldgen/biome/has_structure/star_observation_platform.json` |
| 间距 / 间隔 | `spacing` 30、`separation` 20（区块） | `worldgen/structure_set/star_observation_platform.json` |
| 放置类型 | `minecraft:random_spread`，salt `874215639` | 同上 |
| 模板池 | 单一 NBT：`structure/star_observation_platform.nbt` | `worldgen/template_pool/star_observation_platform_pool.json` |

查找可用 `/locate structure iss_elden_ring:star_observation_platform`。只在新生成区块生效；已探索区块不会补刷。

箱内战利品：

- 普通箱 `chests/star_observation_platform`：辉石碎片、墨水、杂物等
- 塔顶箱 `chests/star_observation_platform_tower_top`：同上，另有概率掉落魔法师球，以及本模组辉石卷轴

### 观星者

实体 ID：`iss_elden_ring:astrologer`。

- **不自然刷新**：没有生物群系刷怪表；只随观星台结构模板里的实体一并生成，或用创造栏刷怪蛋补放
- 结构 NBT 写入实体 ID 与持久化标记；生成后 `setPersistenceRequired()`，不会因距离卸载被清掉
- 在出生点约 16 格内巡逻；可交易、被攻击后反击（辉石系法术）

交易概要：三色碎片、白名单内普通辉石卷轴、源辉石刀；概率出售观星杖 / 星星法典。起源三法术 / 起源晶体 / 起源药剂等不卖。**极限模式**额外：1 下界之星 + 64 绿宝石 → 1 起源辉石。

尚未实现：地表星落坑、辉石粉尘装备、学院哨塔。

---

## 配置

进存档后生成：

| 文件 | 改什么 |
|------|--------|
| `config/iss_elden_ring-server.toml` | 伤害、蓝耗、弹速、转向、爆炸半径、亚兹勒杖 / 源辉石刀等玩法数字。整合包改这里，不用重编译。 |
| `config/iss_elden_ring-common.toml` | 辉石矿洞密度与扫描高度。改完要新区块或新世界才看得到。 |
| `config/irons_spellbooks_spell_config/iss_elden_ring/<法术id>.json` | 冷却、最大等级、法术开关（铁魔法自己的配置）。 |

视觉（粒子密度、动画、握点）写死在代码里，不进 toml。

---

## 构建

必须用 JDK 21 和仓库自带的 Gradle Wrapper，不要用系统全局 Gradle。

```powershell
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-21.0.12.8-hotspot"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\gradlew.bat compileJava
.\gradlew.bat build
.\gradlew.bat runClient
```

产物：`build/libs/iss_elden_ring-1.0.0.jar`

装备回归测试使用独立 GameTestServer，不操作玩家存档：

```powershell
.\gradlew.bat -I .\工具链\equipment-gametest.init.gradle runGameTestServer
```

测试源码和空场景位于 `src/gametest`，仅在这条开发命令中加载；脚本也明确将它们排除在 JAR 之外。模型结构可用 `node 工具链/validate_staff_models.mjs` 验证。

国内网络已配阿里云镜像。NeoForge 下载失败可重试：

```powershell
.\gradlew.bat build --refresh-dependencies
```

---

## 给协作者 / AI

改代码前先读这些，不要只靠这份 README：

- **[代码阅读路径.md](./代码阅读路径.md)** — 从哪个文件点进去、下一份打开谁
- **[AGENTS.md](./AGENTS.md)** — 技术栈、目录、加法术流程、命令与约束
- **[法术解耦架构.md](./法术解耦架构.md)** — Spell / Curve / Combat / Fx 拆分，以及数字写到哪
- **[.cursor/rules/elden-ring-spells.mdc](./.cursor/rules/elden-ring-spells.mdc)** — Cursor 常驻规则

卡利亚迅剑抬臂仍有未完成项，接着改动作前先读 **[卡利亚迅剑话题交接.md](./卡利亚迅剑话题交接.md)**。

近期玩家向变更摘要见 [`update_logs/`](./update_logs/)。

## 许可证

All Rights Reserved。
