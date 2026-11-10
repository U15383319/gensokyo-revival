# Gensokyo Past Mods → Minecraft 1.20.1 Forge 迁移计划

旧代码（只读参考）：`E:\Cosmos\projects\minecraft\Gensokyo-Past-Mods`
新工作区（本仓库）：`D:\Cosmos\projects\minecraft\Gensokyo-Past-Mods`

## 目标与范围

最终目标是把 **Grimoire of Alice (GoA)** 和 **Grimoire of Patchouli (GoP)** 迁移到 1.20.1 Forge。
两者依赖弹幕库，因此先用 Java 重写弹幕库 **kekkai 2.x**，它取代旧的 kekkai + DanmakuCore + Mirror 三件套。

GoA 和 GoP 完成后，**Journey to Gensokyo (JTG)** 也纳入了迁移（阶段 5，已完成）。

不在范围内：LunarCapitalFramework（1.12.2 开发模板，不是模组）。

## 已定的决策

| 决策 | 结论 |
|---|---|
| 弹幕库语言 | Java 17，不依赖 Scala 运行时 |
| 与 DanmakuCore rework 上游的关系 | 独立演进，不跟进上游 |
| kekkai 许可证 | LGPL-3.0-or-later，与 DanmakuCore 相同；Mirror 派生代码保留 MIT 声明（见 `kekkai/NOTICE`） |
| GoA / GoP / JTG 许可证 | 沿用各自原许可证（GoA 自定义许可证，GoP GPL-3.0，JTG 为 Katrix 的自定义许可证） |
| DanmakuCore 参考源码 | 旧代码目录 `kekkai/DanmakuCore` 的 `origin/master`（0.8.0-SNAPSHOT，即 JTG 依赖的版本），用 `git show` 只读 |
| 旧 kekkai（GPL-3.0）代码 | 不逐字复制，只参考其 API 设计 |
| 基线版本 | Minecraft 1.20.1，Forge 47.4.10，Parchment 2023.09.03，ForgeGradle 6，Gradle 8.8 |

## kekkai 2.x 的架构

rework 分支的实际完成度比预期低：渲染器只画两颗写死的测试弹幕，模拟器没有和渲染连起来，也没有网络同步，符卡未实现。
因此 kekkai 2.x 的**玩法模型沿用 DanmakuCore 1.12（master 分支）**，这正是 GoA/GoP 依赖的 API；
**渲染技术参考 rework**：用核心着色器在 GPU 上算出球形发光效果，而不是 1.12 的立即模式 GL。

| 模块 | 说明 | 对应的旧代码 |
|---|---|---|
| `math.Vector3` / `math.Quat` | 不可变 record，方法名与 Mirror 一致 | Mirror `data.Vector3` / `data.Quat` |
| `danmaku.data.*` | `ShotData` / `MovementData` / `RotationData` / `OrientedBoundingBox`，不可变，`setX` 返回新实例 | DC `data.*` |
| `danmaku.Danmaku` | 单颗弹幕，**可变对象**（旧版是不可变 `DanmakuState` + `DanmakuUpdate`） | DC `DanmakuState` |
| `danmaku.DanmakuTemplate` | 生成弹幕的模板和 Builder，方法名与旧版一致 | DC `DanmakuTemplate` |
| `danmaku.DanmakuManager` | 每个 Level 一个，服务端和客户端各自模拟；服务端按区块跟踪玩家并同步 | DC `DanmakuHandler` |
| `danmaku.form.*` | 形态注册表 `kekkai:form`，客户端通过 `FormRenderers` 注册渲染器 | DC `Form` / `IRenderForm` |
| `danmaku.subentity.*` | 行为注册表 `kekkai:sub_entity_type`，`SubEntity.tick(Danmaku)` 直接修改弹幕 | DC `SubEntity` |
| `event.DanmakuHitEntityEvent` | 命中实体前触发，可取消或改伤害 | DC `DanmakuHitBehavior` capability |
| `danmaku.DanmakuDamage` | 数据驱动的伤害类型 `kekkai:danmaku` | DC `DamageSourceDanmaku` |
| `lib.LibColor` / `lib.LibShotData` | 预设颜色和弹型 | DC `LibColor` / `LibShotData` |

### 网络同步

- 服务端和客户端运行同一套模拟，所以大部分时候不需要逐帧同步位置。
- 服务端在弹幕首次被玩家跟踪时发送完整快照，死亡或离开跟踪范围时发送移除包。
- 只有服务端才知道的变化（例如命中实体后改变状态）需要调用 `Danmaku.markDirty()` 重新下发。
- 另有一个可配置的周期性纠偏（默认 100 tick）。
- 实体命中只在服务端判定；方块碰撞两端都判定。

### 渲染

- 发光弹幕：每颗弹幕 4 个顶点（朝向相机的面片），片元着色器根据面片坐标计算法线与视线夹角，复刻旧版 `danmaku_fancy` 的核心/边缘辉光效果；长条弹幕（米弹、激光）沿飞行方向拉伸。
- 贴图弹幕：灰度贴图用旧版 `danmaku_textured` 的叠加混合算法上色。
- 所有弹幕按渲染类型合批，一次绘制，并按距离排序以正确处理半透明。

## 旧 API 对照（移植 GoA/GoP 时用）

| 旧代码 | 新代码 |
|---|---|
| `net.katsstuff.teamnightclipse.mirror.data.Vector3` | `io.github.teamgensouspark.kekkai.math.Vector3` |
| `new Vector3(entity)` | `Vector3.of(entity)`（生物取眼睛位置，与 Mirror 一致） |
| `Vector3.Zero` / `Vector3.Up` … | `Vector3.ZERO` / `Vector3.UP` … |
| `Quat.Identity` | `Quat.IDENTITY` |
| `LibForms.SPHERE` | `KekkaiForms.SPHERE.get()` |
| `LibSubEntities.DEFAULT_TYPE` | `KekkaiSubEntities.DEFAULT.get()` |
| `ShotData.DefaultShotData()` | `ShotData.defaultShot()` |
| `DanmakuTemplate.builder()...build()` | 相同 |
| `DanmakuCore.spawnDanmaku(...)` / `asEntity` | `DanmakuManager.get(level).spawn(template)` |
| `SubEntity.subEntityTick(state): DanmakuUpdate` | `SubEntity.tick(Danmaku)`，直接修改，需要时 `kill()` / `markDirty()` |
| `DanmakuUpdate.empty` | `danmaku.kill()` |
| `ConfigHandler.danmaku.danmakuLevel` / `EnumDanmakuLevel` | `KekkaiConfig.COMMON.danmakuLevel` / `KekkaiConfig.DanmakuLevel` |
| `MathUtil`（`helper` 包） | `io.github.teamgensouspark.kekkai.math.MathUtil` |
| `new ShapeWide(template, ...)` 等 `impl.shape.*` | `Shapes.wide(template, ...)` 等，返回 `Shape` |
| `ShapeResult.spawnedDanmaku`（`Set[DanmakuState]`） | `ShapeResult.spawnedDanmaku()`（`List<Danmaku>`，**尚未生成**） |
| `ShapeHandler.createShape(shape, entity)` | 相同，返回可 `cancel()` 的 `ShapeHandler.Entry` |
| `scalastuff.DanmakuCreationHelper.createXxxShot(...)` | `danmaku.DanmakuCreationHelper.createXxxShot(...)`，返回 `List<Danmaku>` |
| `DanmakuHelper.removeDanmaku(entity, range, RemoveMode.Enemy, true)` | `DanmakuHelper.removeDanmaku(entity, range, RemoveMode.ENEMY, true)` |
| `LibSubEntities.FIRE` / `SHIFTING_RAINBOW` … | `KekkaiSubEntities.FIRE.get()` / `SHIFTING_RAINBOW.get()` … |
| `TouhouCharacter` / `TouhouSpecies`（`entity.living` 包） | `io.github.teamgensouspark.kekkai.character.*`，名称不变 |
| `Spellcard` / `SpellcardEntity` / `EntitySpellcard` | `io.github.teamgensouspark.kekkai.spellcard.*`，**三者名称与分工不变** |
| `SpellcardEntity.onSpellcardUpdate()`、`time`、`user`、`target` | 相同；`user` → `getUser()`，`target` 为 `@Nullable` |
| `TouhouHelper.declareSpellcard(...)`（`Option` 参数） | `TouhouHelper.declareSpellcard(...)`（`@Nullable` 参数，返回 `Optional`） |
| `IDanmakuCoreData` / `CapabilityDanCoreDataJ.CORE_DATA` | `DanmakuCoreData` / `TouhouHelper.getDanmakuCoreData(entity)` |
| `EntityFallingData` + `FallingDataTypes.power` | `FallingDataEntity` + `DataType.POWER`，或 `TouhouHelper.createPower(...)` |
| `ItemSpellcard.createStack(card)` / `ItemDanmaku.createStack(variant)` | 相同 |
| `DanmakuVariantGeneric.withSpeed(name, shot, speed)` | `DanmakuVariant.withSpeed(shotSupplier, speed)`，名称由注册 id 决定 |
| `PhaseType` / `Phase` / `PhaseManager` | `io.github.teamgensouspark.kekkai.phase.*`；阶段挂在任意 `Mob` 上，或继承 `DanmakuMob` |
| `EntityDanmakuMob` / `EntityDanmakuCreature` / `EntityDanmakuBoss` | `io.github.teamgensouspark.kekkai.entity.living.DanmakuMob` / `DanmakuCreature` / `DanmakuBoss`（阶段由 `createPhases()` 提供） |
| `EntityAIWanderHover` / `EntityAIMoveRanged` / `EntityAIMoveTowardsTargetHover` / `FlyingRandomPositionGenerator` | `entity.living.ai.WanderHoverGoal` / `MoveRangedGoal` / `MoveTowardsTargetHoverGoal` / `FlyingRandomPos` |
| `EntityHoverHelper` / `PathNavigateHover` | `entity.living.ai.HoverMoveControl` / `HoverNavigation` |
| `AllyDanmakuHitBehavior` / `CallableEntity` capability | 接口 `entity.living.DanmakuAlly` / `CallableMob` |
| `TouhouHelper.createChargeSpherePacket(...)` | `TouhouHelper.chargeSphere(entity, amount, offset, divSpeed, r, g, b, lifetime)` |
| Mirror `ParticleUtil.spawnParticleGlow(...)` | 粒子 `kekkai:glow`（`GlowParticleOptions`） |
| `DanmakuHitBehavior` capability | `DanmakuHitEntityEvent`（Forge 事件总线） |

旧 kekkai 1.x 的便捷 API（GPL-3，未复制代码，按功能重新设计）：

| 旧 kekkai | 新 kekkai |
|---|---|
| `DanmakuBuilder.getBuilderWithEntity(entity)` | `DanmakuTemplate.builder().setUser(entity)` |
| `KekkaiHelper.applyTargetWithSpellcard(builder, spellcard)` | `spellcardEntity.danmakuBuilder()`，已填好使用者、来源和朝向目标的方向 |
| `KekkaiDanmakuCreationHelper` | `DanmakuCreationHelper`（原生支持 `int`/`float`，无需装箱类型） |
| `SpellCardBase(name, Class<T>, character)`（反射创建） | `SimpleSpellcard.builder(character).level(..).endTime(..).factory(MySpellcardEntity::new)` 或 `.onUpdate(card -> ...)` |
| `TouhouExCharacter` | 并入 `TouhouCharacter`（补充到 TH18.5） |
| `AtomColors` | `io.github.teamgensouspark.kekkai.lib.AtomColors`，常量名相同 |
| `TrackingTargetSubEntity` | `KekkaiSubEntities.HOMING`（可用 `homing_turn` 属性限制转向速度） |
| `KekkaiHelper.spawnTouhouScore/Capacity(...)` | `TouhouHelper.createScoreGreen/createPower/...` + `level.addFreshEntity` |

## 路线图

### 阶段 1：kekkai 核心

- [x] 工作区与构建（多项目 Gradle，ForgeGradle 6）
- [x] 数学库、弹幕数据类型、注册表
- [x] 弹幕模拟、碰撞、伤害、网络同步
- [x] 发光与贴图渲染器、调试杖
- [x] GameTest：移动、延迟、到期、命中实体、撞墙、序列化
- [x] 进游戏检查渲染效果（`gradlew :kekkai:runShowcase` 自动截图，见下文）
- [ ] 调色：`edgeGlow` 把边缘颜色乘 3 后逐通道截断，橙色会偏黄（老 DC 同样如此）
- [ ] 其余形态的专用渲染器：星弹、晶弹、鳞弹、心弹、音符、大玉（bubble）、激光、火弹粒子

### 阶段 2：kekkai 玩法层

- [x] 弹幕阵型：13 种内置阵型、`ShapeHandler`、`DanmakuCreationHelper`
- [x] 内置 SubEntity：fire、explosion、teleport、danmaku_explosion、rainbow、shifting_rainbow，另加 homing
- [x] 符卡：`Spellcard` / `SpellcardEntity` / `EntitySpellcard` / `ItemSpellcard`、`SimpleSpellcard`、符卡名 HUD、示例符卡「迷津慈航斩」
- [x] 东方角色与种族（173 个角色，补充到 TH18.5），阶段系统（`PhaseManager`、4 种内置阶段、`DanmakuMob`）
- [x] `DanmakuCoreData`（power、score、残机、bomb）、残机复活、东方道具掉落物、左下角 HUD
- [x] 死亡掉落（`DeathDrops`，配置 `gameplay.deathDrops`，默认开启）：被玩家击杀的 Boss（`forge:bosses` 标签）掉 4–8 个小 P、1 个大 P、3–5 个蓝点、1 个 1UP、1 个 Bomb；被玩家击杀的玩家掉 0–3 个小 P、1–3 个蓝点、1 个 Bomb（不掉 1UP，免得用小号刷残机）。掉落物飞向击杀者，碰到自动拾取。旧 kekkai 只有默认关闭的 `dropPower`（Boss 和玩家死亡掉 0–3 个小 P），残机和 Bomb 除了复活时重置以外没有任何来源。靠残机复活不算死亡，不掉落。
- [x] `DanmakuVariant`（25 种）、`ItemDanmaku`（6 种阵型），物品图标按 NBT 选择模型
- [x] 旧 kekkai 便捷 API 的对应功能（见上方对照表）
- [x] 老 DC 的生物层（为 JTG 补齐，见阶段 5）：
  - `DanmakuMob` 移到 `entity.living`，改为继承 `Monster`，和 DC 一样：悬浮飞行（离地即飞，不受重力和摔落伤害，空中的目标点更受青睐）；非弹幕伤害只受 40%；弹幕难度为和平时不索敌；每个阶段结束时掉落 P 点和蓝点（飞向击杀它的玩家，DC 里只是朝击杀者方向飞）；被弹幕击落时连锁爆炸，伤害附近的 `DanmakuAlly`（被炸死的也会继续连锁，记在原击杀者名下）。被死亡掉落覆盖的 `DanmakuMob` 不再重复掉落。
  - `DanmakuCreature`：非敌对的悬浮生物。`DanmakuBoss`：Boss 血条（符卡阶段为红色），阶段开始时计数为负则无敌，每个阶段掉 3–10 个 P 点、4–13 个蓝点，20% 掉 Bomb，5% 掉 1UP。
  - `DanmakuAlly`：双方都是友军时弹幕不造成伤害。`CallableMob`：DC 的 `CallableEntity` 从未被调用，现在 `DanmakuMob` 受伤时会叫附近同类一起攻击对方。
  - 悬浮 AI：移动控制（原版的飞行移动控制不支持侧移，这里补上；DC 侧移时在空中也检查脚下能否行走，结果远程怪在空中总是直冲目标，现在只在地面上检查）、飞行导航（空中跳过 6 格内能直线到达的节点）、悬浮游荡、远程走位（`MoveRangedGoal`，可覆盖 `stopApproaching`）、悬浮靠近目标。
  - 发光粒子 `kekkai:glow`（Mirror 的 `ParticleGlow`，叠加混合，贴图为 Mirror 的 `particle_mote.png`）和蓄力光球 `TouhouHelper.chargeSphere`（网络协议升到 3）。DC 的蓄力光球所有粒子从同一点出发，现在分布在球面上。蓄力音效用原版信标音效代替 DC 的东方音效。
- [ ] 东方音效（老 DC 的音效文件来源不明，暂用原版音效）

### 阶段 3：Grimoire of Patchouli（已完成）

子项目 `grimoireofpatchouli/`，modid 不变，GPL-3.0，版本 `2.0.0-alpha.1`，依赖 kekkai；JEI 为可选依赖。

| 内容 | 状态 |
|---|---|
| 7 张原生符卡：本我的解放、梦想封印、Milky Way、Master Spark、波与粒的境界、八坂之神风、Earth Light Ray | ✅ 已移植，带专属卡面 |
| 梦想封印（追踪 + 爆炸 + 失明/虚弱/缓慢）、Master Spark（逐 tick 变长的彩虹激光）两个自定义行为 | ✅ |
| 符卡袋、紫苑的碗、闪光三脚架、黑樱剑（冲刺、火焰扇形弹、对亡灵特效）、月相仪 | ✅ |
| 符卡台方块（对使用者宣言符卡，用于练习） | ✅ |
| 铁砧配方 API + 黑樱剑配方（装了 GoA 时用楼观剑+白楼剑，否则用钻石剑+下界之星），JEI 显示 | ✅ |
| 击杀生物 1% 概率（Boss 必定）掉落符卡袋 | ✅ |
| 「明珠暗投」（`pearl_dark_cast`）：发射 GoA 的博丽阴阳玉实体 | ✅ 只在装了 GoA 时注册（`compat/goa`） |

与 1.12 版的差异：
- 月相仪不再只在装了 GoA 时才注册：它只用到了月相名称，现在由 GoP 自己提供。
- 黑樱剑的"潜行右键"改为检查玩家是否潜行，原先检查的是客户端 LSHIFT 按键，在服务端上不可靠。
- 旧版英文语言文件里写的是中文，现在补上了正式的英文名称。
- 旧 kekkai 通过"在使用者身上写临时 NBT"来指定追踪目标，现在改用 kekkai 的 `homing_target` 属性。
- 幽幽子的扇子只有贴图 `yuyukos_fan`，1.12 的代码里没有这个物品，照旧保留贴图、不注册。

移植过程中发现并修复了 kekkai 的一个性能问题：长条弹幕的碰撞检测原先按"能包住任意朝向的立方体"搜索，Master Spark 长到 200 多格时，每 tick 要检查数千万个方块。现在把碰撞盒沿长轴切段，每段单独搜索。

### 阶段 4：Grimoire of Alice（已完成）

子项目 `grimoireofalice/`，modid 和包名 `arekkuusu.grimoireofalice` 不变，版本 `4.0.0-alpha.1`，依赖 kekkai。
GoA 许可证要求注明作者并标出修改，所以子项目带有原 `LICENSE.md` 和列出改动的 `NOTICE`，每个移植后的源文件头部也保留原作者声明，并注明已修改。

资源由脚本从 1.12 版转换：贴图目录 `items/blocks` → `item/block`，.lang → JSON（新的翻译键），物品模型的 predicate 改成带命名空间的小写名（如 `grimoireofalice:taking_photo`），
矿物词典 → 标签，`data` 元数据 → 拆分后的物品，动画贴图的 `.mcmeta` 去掉了 1.12 能容忍的多余逗号，`textures/model/block` 通过 `assets/minecraft/atlases/blocks.json` 加入方块图集。

| 批次 | 内容 | 状态 |
|---|---|---|
| A | 骨架、资源、方块（含小神社祭坛与石球）、材料、食物、面具、帽子与护甲、不依赖实体的武器、创造标签页、箱子/钓鱼战利品 | ✅ |
| B | 19 个实体（阴阳玉、魔法阵、云山拳头、隙间、妖怪书等）、GoA 的 5 种粒子，以及用到它们的 30 多个物品（两把御币和奇迹、秒表、冰剑、艾丽的镰刀、草薙剑等）；物品相关事件 | ✅ |
| C | 客户端：25 个 Tabula 模型由脚本转成 LayerDefinition；护甲模型（帽子、面具、翅膀、第三只眼、云山等）、18 个实体渲染器、小神社的光束 | ✅ |
| D | 弹幕物品（三把乐器、天狗扇、莱瓦汀、寅丸星的宝塔、蓬莱玉枝、绯想之剑、核能棒、两台相机、阿贾的红石），GoA 自己的弹幕：风（形状 + 子实体）、太阳（子实体） | ✅ |
| E | 蓬莱人与万宝槌 capability、网络包、飞行物品、蓬莱药、万宝槌、魔理沙帽子与符卡袋的界面、时停反色 | ✅ |
| F | JEI 祭坛配方分类（显示合成条件）、9 个成就 → 进度、世界生成（非想非非想石矿、蘑菇、京丸牡丹）、妖怪书的自然生成 | ✅ |
| G | 恢复 GoP 的「明珠暗投」：GoP 对 GoA 是 `compileOnly` 依赖，联动类只在装了 GoA 时加载；在第 10、30、60 tick 各扔出一个 4 倍大的阴阳玉（1.12 用反射调用 `setSize`，现在直接调用） | ✅ |

批次 A 尚未移植的物品先注册为普通物品（有贴图和名字，没有行为），在对应批次换成正式的类；到批次 E 为止所有物品都有了正式的类。

与 1.12 版的差异：
- 元数据物品被拆分：16 色的蘑菇和蘑菇粉变成 `shroom_<颜色>` / `shroom_powder_<颜色>`（`silver` 改名 `light_gray`）。旧配方把蘑菇的颜色顺序和染料的颜色顺序弄混了（例如淡蓝色蘑菇磨出棕色粉），现在同色对应。
- 祭坛配方从代码注册改为数据包配方 `grimoireofalice:altar`（`data/grimoireofalice/recipes/altar/`），月相、维度、雨天、雷雨条件写在 `condition` 里。1.12 配置里默认关闭的配方（简易 UFO、阿燐的头骨、妖怪书）没有生成。合成配置开关因此去掉，想改配方用数据包。
- 小神社以前只在区块加载时查找周围的石球，之后放的石球要重新加载区块才算数；现在每次合成时查找。合成成功会播放原来没用上的 `crafting_spell` 音效。
- Forge 删掉了 `ISpecialArmor`，改为 `LivingHurtEvent` 里调用护甲自己的 `ISpecialArmor` 接口：面具的弱点伤害（受到十倍伤害，面具也掉十倍耐久）、心的面具的伤害吸收、火鼠皮衣、八坂的注连绳。
- 楼观剑和幽灵船锚的冲刺伤害改为在服务端根据玩家实际移动的距离判断（玩家的运动在客户端计算，服务端拿不到 1.12 用的 motion）。服务端每 tick 结束时记录玩家位置，用它和下一 tick 的位置相减；不能用 `xo`，服务端在玩家的移动包到达之前就重置了它。入道云山连打时把玩家按在原地也用这个位置。
- "怪物"统一为所有敌对生物（`Enemy`）：第三只眼、咒术的替身人偶、绯想之剑、天丛云剑、丰聪耳的圣剑在 1.12 只认 `EntityMob`，漏掉了史莱姆、岩浆怪、恶魂、幻翼等。死神镰刀保持只对亡灵生物，与它的定位一致。
- 万宝槌的使用不再手动挥手：客户端会先发出挥手包、再发出使用包，服务端会先把挥手当成攻击并进入冷却，导致不潜行时"使用"变成攻击、无法变小。
- 治愈护符按满时长也会生效（1.12 只有提前松开才治疗）；觉之眼闭合时让怪物清除仇恨（1.12 调用了一个无效的方法）；核能靴原本想检查手持核能棒，实际检查的是手上有无物品，保持后者。
- 村庄铁匠箱子在 1.14 拆分了，原来塞进铁匠箱子的战利品现在放在武器匠箱子里。
- 1.12 的 `updateBlocked` 字段没有了。秒表和冰块改用 `FreezeHelper`：生物直接跳过 tick，其他实体（弹射物、掉落物）照常 tick 但被按在原位。冻结要每 tick 续期，来源消失后自动解除。1.12 的弹幕是实体，会被秒表冻住；kekkai 2 的弹幕不是实体，改用 kekkai 的 `Danmaku.freeze(ticks)`：秒表每 tick 把范围内的弹幕冻结 2 tick，冻结中的弹幕不移动、不碰撞、不增加存活时间。冻结只在服务端计时，开始和结束时把状态同步给客户端（弹幕快照多了 `frozen` 字段，kekkai 网络协议版本升到 2）。
- 魔法阵、结界、秒表这类跟随使用者的效果实体不再存盘（1.12 里它们存盘后也会因为找不到使用者而消失）。
- 纳兹琳的摆锤原来按矿物词典名查找指定矿石，现在用方块标签（如 `forge:ores/iron`）。
- 绯色金属矿石按新版金属矿的方式掉落：挖掘掉粗绯色金属（时运增加数量），精准采集掉矿石本身；粗绯色金属和矿石都能烧炼或高炉得到绯色金属，9 个粗绯色金属可以合成粗绯色金属块。1.12 挖掘掉矿石本身，时运直接增加矿石数量。挖矿的经验照旧。矿石贴图从 1.12 的石头换成新版石头（脚本把矿点从旧石头上分离出来，再叠到新版石头和深板岩上），粗绯色金属及其块按原版粗金的形状、用绯色金属锭的颜色重新上色。
- 16 色蘑菇的方块贴图按新版原版风格重画：各自保留 1.12 的造型，菌盖按原版同色羊毛取色、光源在左上，茎统一用同一套棕色。所以粉、绿、青、淡蓝几种和 1.12 的颜色差别较大。
- 隙间可以用任何染料染色（原来要求矿物词典里的 dye 名）。
- GoA 的 5 种粒子注册成了粒子类型，服务端也能发送；少名针的挥击粒子由服务端发出，所有人都能看到。
- 1.12 的模型由脚本 `port_goa_models.py` 从旧模型类的构造函数生成（`AliceModelLayers`，部件名是字段名的蛇形写法）。护甲里被 `bipedHead = hat` 这类写法替换的部件，直接成为玩家模型对应的部件，由 Forge 的 `IClientItemExtensions` 提供。
- 1.12 渲染器手动设置的 GL 混合改成了自定义 RenderType：`additive`（SRC_ALPHA, ONE）和 `screen`（ONE, ONE_MINUS_SRC_COLOR）；原来的 bright 着色器只是忽略光照，现在用满亮度光照代替。小神社的光束用三角形 RenderType（原版龙死亡光线用四边形模式画三角形，顶点对不齐）。
- 护甲渲染器给的缓冲区固定是不透明的镂空类型。云山半透明的云要在最后另外取一个半透明缓冲区来画；云按 1.12 的实际比例（0.05 而不是 1/16）缩小了。
- DanmakuCore 联动（`compat/danmakucore`）改为 `common/danmaku`，因为 kekkai 是必需依赖：风的形状只显示爆炸粒子（不渲染本体），风的子实体只推开周围的生物、不造成伤害；太阳（泡泡形状）点燃周围的生物并在方块上反弹。1.12 里风想让伤害逐 tick 增长、想在撞到方块时消失，但写法无效（ShotData 不可变，`end()` 只是读取），所以保持实际表现：伤害不变，撞到方块按默认规则消失。没用上的变体注册表去掉了。
- 万宝槌变小改用 `EntityEvent.Size`（1.20.1 里已标记弃用，但仍是给玩家改尺寸的唯一办法）：缩小动画的 10 个 tick 里碰撞箱不变、视线高度跟着缩，结束后变成 0.3×0.3、视线 0.2；变回原样时碰撞箱立刻恢复。动画在两端同时计算，服务端在变化、登录、重生、换维度和被看到时同步。1.12 死亡后复制状态的代码写错了（新旧都取了旧玩家），实际死后会变回原样；现在按本意保留。
- 蓬莱人等级和变小状态在从末地返回时也会保留（1.12 只在死亡时复制）。
- 飞行物品不再监听丢弃/扔出事件，改为服务端每 tick 检查，只在状态变化时同步能力；判断物品时忽略 NBT（蓬莱玉枝的宝石数存在 NBT 里，1.12 的比较会漏掉）。
- 魔理沙帽子和符卡袋的物品栏存在物品自己的标签里（1.12 是物品 capability，1.20 不会同步到客户端）；两个界面合成一个 `ItemInventoryMenu`。帽子不收容器类物品（`canFitInsideContainerItems` 为假或带物品栏 capability 的），符卡袋只收 kekkai 的符卡。帽子每次吸收最多 5 点伤害、按吸收量掉耐久，坏掉时里面的东西掉出来（1.12 的判断写成了耐久为 0 时，实际不会触发）。
- 蓬莱药不再是食物类，只是可以随时喝的物品（1.12 覆盖了进食逻辑，本来就不加饱食度）。
- 绯想之剑的红雾粒子飘回使用者当时的位置（粒子拿不到实体，把目标坐标当作速度参数传入）；高处树叶掉桃子的开关移到 `features.heavenlyPeach`。
- 时停反色用原版的 `shaders/post/invert.json`，受 `timeStopEffect` 配置控制。
- 世界生成改为数据：`worldgen/configured_feature`、`worldgen/placed_feature` 加上 `forge/biome_modifier`，只加到 `#minecraft:is_overworld` 的生物群系。三个特性是自定义的 Feature，每区块的尝试次数和矿脉大小仍然读配置。矿石按新版的地下深度调整：1.12 的 y 0–29 是世界最底部的 30 层，现在改为 y -64–29，石头里生成绯色金属矿石，深板岩里生成新增的深层绯色金属矿石（原来只替换纯石头，现在按原版的 `stone_ore_replaceables` / `deepslate_ore_replaceables` 标签）；高度范围约是原来的三倍，每区块的默认尝试次数从 5 改为 16 以保持密度（已有的配置文件不会自动更新这个值）。蘑菇和京丸牡丹保持 1.12 的 y 4–29。京丸牡丹照旧可能长在石头里面，但只替换空气和石头，不再覆盖任意方块；每个区块最多一株。1.12 为了避免连锁生成把位置偏移了 8 格，现在直接在本区块内。
- 妖怪书的自然生成用自定义的生物群系修改器 `grimoireofalice:youkai_book_spawns`：生物群系字典类型换成标签（MAGICAL → `#forge:is_magical`，SPOOKY → `#forge:is_spooky`，MOUNTAIN → `#minecraft:is_mountain`，PLAINS → `#forge:is_plains`，FOREST → `#minecraft:is_forest`，SNOWY → `#forge:is_snowy`），权重不变；是否生成和每群数量在服务端启动时读配置。
- 成就改为进度：根进度是获得小神社，其余 8 个是获得对应物品（1.12 的成就在合成时解锁，祭坛合成的物品出现在世界里，所以改成获得物品）。
- JEI 只有祭坛配方分类，布局照旧（内圈 8 个石球、外圈 8 根御柱、中间结果），合成条件写在下方。语言文件里的 `grimoire.jei.descriptions.*` 说明没有注册：1.12 最后的版本也没有注册，内容还停留在更早的版本（提到已删除的天之琼矛、萨丽爱尔之杖等）。天之琼矛用的 `boulder.nbt` 结构文件没有被任何代码引用，已删除。
- 龙之颈玉的号角声现在听得到（1.12 在客户端以空玩家播放，实际没有声音）；云山的拳头按 ±45° 分开（1.12 把角度当弧度传了进去）；早苗御币的"时间"奇迹保留天数（1.12 直接把时间设成 0 或 14000）。
- 1.12 就留着、但没注册或没做完的东西，照旧保留：
  - 只有贴图（部分还有物品模型），没有任何代码注册：`faith_item`、`star_item`、`holy_stone`、`holy_key_stone`、`patchy_book`、`enchanted_book`、蘑菇粉的底图 `shroom_powder` 和 `shroom_powder_layer`，方块贴图 `compact_stone_1`、`invisible_block`、`paper_0`、`paper_1`，以及弹幕形状的 `danmaku/sun`、`sun_center`、`wind`、`wind_center`（风不渲染本体，太阳用泡泡形状，1.12 的实际表现也是这样）。
  - 圣石、圣键石、帕秋莉的书看起来是更早版本的物品：语言文件里还有它们的说明，1.12 的配置里也还有"能否合成帕秋莉的书"的开关。
  - 阿燐的头骨使用后只播放声音并消耗掉；旧说明里"在玩家周围生成保护骷髅"在 1.12 标着未实现。
  - 蘑菇粉能给羊染色；"制作弹幕药水"是 1.12 对 DanmakuCore 的联动设想，同样标着未实现。
  - GoA 自己的铁粒贴图删掉了：原版 1.11 起就有铁粒，1.12 的配方用的也是 `minecraft:iron_nugget`。
- 1.20 里有耐久的物品一创建就带着存 `Damage` 的标签，所以"没有标签就是默认值"的写法不再成立。博丽御币原来以此判断为攻击模式，移植后新御币读出 0，变成了被动模式：放在物品栏任意位置都会让玩家每 tick 的竖直速度乘 0.09，跳跃和上升都几乎没有。现在没有存过模式时才算攻击模式。

### 原模组之外的改进：让玩家知道道具和祭坛怎么用

1.12 删掉了道具说明，祭坛的搭法也只写在代码里，玩家很难发现这些功能。玩法规则保持原样，只增加说明：

- 道具说明：`tooltip.grimoireofalice.<id>` 是始终显示的一行简介，`tooltip.grimoireofalice.<id>.usage` 是按住 Shift 时显示的具体用法（`\n` 分行，过长会自动换行）。同一份文字也注册成 JEI 的信息页。文字对照移植后的代码写成，有英文和中文，韩文回落到英文。16 色蘑菇和蘑菇粉共用一份说明，蘑菇另外标出能不能吃。语言文件里旧的 `grimoire.jei.descriptions.*` 没有使用（内容过时）。石球补上了名字。
- 祭坛合成失败时，在快捷栏上方说明原因：附近没有石球、有几个石球的御柱不合格、石球上没有材料、材料合成不出东西、或者配方需要的天气/月相/维度不满足（为此 `AltarRecipe` 增加了只比较材料的 `matchesItems`）。
- 绯想之剑：短按标记成功后，被标记的怪物在整个窗口期内发光；窗口至少 5 秒（1.12 是怪物总生命 × 2 tick，一只僵尸只有 2 秒）；松开时机不对、附近没有怪物、或者不是剑的主人时，在快捷栏上方提示原因。其余规则不变。
- 其他会"悄悄失败"的道具也加了提示（`ItemHints`，只由服务端发送，显示在快捷栏上方）：早苗的御币（信仰不足、在水中召风、没受伤、没有药水、附近没有僵尸村民）、寅丸星的宝塔（松开时没潜行）、蓬莱玉枝（还没有宝石）、天丛云剑（按太久，只有约半秒的窗口）、万宝槌（太饿）、一轮的圆环（没穿入道云山）、娜兹玲的探知棒（两手没各拿一种、没有煤也不够 30 级）、莱瓦汀（没有火焰弹）、丰聪耳的圣剑和天丛云剑（不是主人）、娜兹玲的灵摆（调到哪种矿石）。早苗的奇迹改为声明所需信仰和受阻原因（`required`、`blocked`、`nothingDone`）。
- 原来看不见的数值改成物品下方的条：早苗的御币的信仰、寅丸星的宝塔的光芒、蓬莱玉枝的宝石。灵摆的提示框显示正在寻找的矿石。
- 博丽御币的光环操纵模式和阴阳玉在 1.12 几乎没有反馈：光环只在被推开的生物身上偶尔冒一颗粒子（而且只有使用者自己看得到），阴阳玉砸中后直接消失。现在光环边缘有一圈转动的红白粒子并不时响起风声，被推开的生物身上的粒子由服务端发出；阴阳玉炸开时按大小喷出红白粒子并有爆炸声，较快地撞到方块反弹时也有声音和粒子。光环的推开力度不变。
- 博丽阴阳玉改为范围伤害（玩法改动）：1.12 只沿着中心的飞行路线判定命中，只伤害线上的一个生物，不管它画得多大（随大小放大的碰撞箱只决定候选目标）。现在画出来的阴阳玉（半径约为大小 × 0.9 格）碰到任何生物就炸开，覆盖到的生物都受到同样的伤害，不伤害投掷者、投掷者的队友和宠物。1.12 的阴阳玉最大到 8（画出来 16 格宽），蓄力时停在头顶 4 格，长大后会把投掷者罩在里面；改成范围伤害后这样会一松手就炸到身边的生物，所以最大大小降到 4（约 8 格宽，按住 1.5 秒满），每单位大小的伤害翻倍（大小 × 4），满蓄力仍是 16 点，蓄力时停在头顶上方、随大小升高，不再罩住投掷者。移植时碰撞箱改成了从脚下往上长、画在碰撞箱中央，大号阴阳玉会画在实际位置上方好几格；现在碰撞箱照 1.12 向四周扩大，画在实际位置。
- 丰聪耳的圣剑按满 2.5 秒时，1.12 什么都不发生（使用结束不算松开）；现在按满等于在最远范围松开。
- 空手潜行使用小神社，显示 30 秒的推荐搭法（`AltarLayout`）：内外两圈共 16 根三格高的御柱，最下面一格和它四周的水都下沉一格，这样水不会流走。已经搭好的部分不显示，被其他方块挡住的位置显示为红色（需要挖开或移走）。JEI 祭坛页的结果格悬停时也会提示这个操作。

### 阶段 5：Journey to Gensokyo（已完成）

JTG 是 DanmakuCore 的官方内容模组（Scala，约 6800 行）：妖精、鸦天狗、地狱鸦、幽灵、阴阳玉等会放弹幕的飞行生物，Boss 露米娅（简单难度），博丽灵梦 NPC 和对话系统，弹幕合成台（用 Score 设计弹幕），三种矿石与其物品，5 张符卡。用 Java 重写为子项目 `journeytogensokyo`，依赖 kekkai。未写完的部分（灵梦、对话）按现状移植，能看出原意的地方补全并注明。

| 批次 | 内容 | 状态 |
|---|---|---|
| A | kekkai 补齐老 DC 的生物层：悬浮飞行（移动控制、导航、游荡、远程走位、靠近目标）、`DanmakuMob` 的伤害减免/和平难度/阶段掉落、`DanmakuBoss`（Boss 血条、阶段切换、无敌时间）、可召唤实体、友军弹幕不互伤、发光粒子与蓄力光球 | 完成 |
| B | JTG 骨架：子项目、许可证与 NOTICE、注册表、物品、方块、矿石与世界生成、创造栏、语言、配方、战利品表 | 完成 |
| C | 普通生物：妖精（四种颜色、花朵）、鸦天狗、地狱鸦、幽灵，模型、渲染、自然生成、阶段 | 完成 |
| D | Boss 露米娅、5 张符卡（露米娅的「月光射线」「夜鸟」「境界线」，紫的「光与暗的网目」「梦与现实的诅咒」）、延迟追踪与延迟转向子实体、慢速扇形阵型 | 完成 |
| E | 弹幕合成台：容器、界面、配方（数据包配方类型 `journeytogensokyo:danmaku`）、JEI | 完成 |
| F | 博丽灵梦 NPC、对话系统 | 完成 |
| G | 展示截图、交互验证、说明文字（语言文件补齐、子弹核心提示）、生成群系测试、文档 | 完成 |

与 1.12 版的差异：
- 原版写了但从未注册进游戏的生物没有移植：下界妖精、末地妖精（Scala 的 `???` 占位，一创建就抛异常）、阴阳玉（抽象类，没有子类）。
- 矿粉、古符、笔记在原版就没有用途，只从箱子和怪物身上获得，照旧。矿石的世界生成改为数据，矿脉大小 8：主世界矿按新版的地下深度从 1.12 的 y 0–31 下延到 y -64–31，石头里生成幻想之矿，深板岩里生成新增的深层幻想之矿，高度范围变为三倍，每区块的矿脉也从 4 个改为 12 个以保持密度；魔界矿在 y 0–127 的下界岩里，天界矿在 y 0–127 的末地石里，每区块 4 个，照旧。矿石需要铁镐，末影龙破坏不了（`minecraft:dragon_immune`）。矿石按新版宝石矿（钻石、青金石、石英）的方式掉落：挖掘直接掉对应的水晶（时运增加数量）和 2–5 点经验，精准采集掉矿石本身；1.12 挖掘掉矿石本身，再烧炼成水晶，现在烧炼也照样可以。矿石贴图从 1.12 的石头、下界岩、末地石换成新版的（脚本把矿点从旧底图上分离出来再叠到新底图上），深层幻想之矿用新版深板岩。
- 生物的生成权重和群数改为数据 `data/journeytogensokyo/forge/biome_modifier/spawns.json`（自定义的修改器 `journeytogensokyo:spawns`，一个生物命中任意一组群系只加一次）。生物群系字典换成标签：HILLS → `#minecraft:is_hill`，PLAINS → `#forge:is_plains`，FOREST → `#minecraft:is_forest`，MOUNTAIN → `#minecraft:is_mountain`，NETHER → `#minecraft:is_nether`。幽灵在 1.12 用的是地狱鸦的生成设置（数值相同）。脚下方块的材质判断换成方块标签。只保留 `neutralFairies` 一个配置项。
- 妖精喜欢的花是 1.12 的 10 种小花。射击音效用原版雪球的声音代替 DC 的东方音效。
- 普通杂兵的阶段在弹幕难度为和平时会因 `nextInt(0)` 崩溃，现在至少 1 颗。地狱鸦的放弹方式现在会存盘（1.12 每次读档重新随机）。
- 露米娅（`DanmakuBoss`，40 点血一条，共 5 条，困难和疯狂难度多一张「月光射线」共 6 条）：第二、三个热身阶段在 1.12 就是空的，这两条血里她只移动不放弹，照旧。弹幕难度为和平时不生成（1.12 同样如此）。
- 「月光射线」在和平难度下会除以 0 崩溃，现在按 1 计。「境界线」「夜鸟」照 1.12 固定按普通难度放弹。JTG 的符卡也放进了 JTG 的创造栏，卡面沿用 1.12 的贴图。
- DC 的模板可以先不设弹型再逐个设置，kekkai 的模板必须有弹型，所以共用模板先放一个默认弹型。
- 弹幕合成台的规则照旧（界面布局、份数与弹数、九宫格阵型、阵型费用、各项数值的上下限、取出时扣 Score 并消耗材料和所有子弹核心），每次发射最多 32 颗（DC 配置的默认值）。1.12 写在代码里的 54 个材料改为数据包配方 `data/journeytogensokyo/recipes/danmaku/*.json`，矿物词典名换成 Forge 标签；颜色可以写 `LibColor` 的常量名（如 `saturated_green`）或数字。旧的 `JourneyToGensokyoAPI.addDanmakuRecipe` 没有保留，其他模组改用数据包添加配方。JEI 增加了「弹幕合成」分类和合成台的用法说明页，合成台物品有一行提示。
- 博丽灵梦（`DanmakuCreature`）和对话系统：1.12 的对话框架完整移植（聊天栏上方的文本框、按时间翻页、按住 Ctrl 快进、前进/后退键选择选项、攻击键确认或跳过、游戏暂停时不计时）；灵梦的台词是作者留下的测试对话（一个问题、两个回答、各自的回复），照旧保留并改为可翻译的文本，补了中文。改动：服务端的回答按玩家分开记录，回答后清除同一段对话的其他回答，玩家下线时清除（1.12 永远不清理）；对话显示时攻击键不再同时挥手攻击；灵梦用原版的无敌标记，`/kill` 和虚空仍然有效（1.12 连 `/kill` 都杀不死）。

## 开发

需要 JDK 17。本机有多个 JDK 时，可以这样指定：

```bash
JAVA_HOME=D:/Software/jdk/jdk17 ./gradlew :kekkai:build -Porg.gradle.java.installations.paths=D:/Software/jdk/jdk17
```

- 运行客户端：`./gradlew :kekkai:runClient`，创造模式物品栏的 Kekkai 标签页里有调试杖（右键发射一圈球弹，潜行右键发射符札）。
- 运行 GameTest：`./gradlew :kekkai:runGameTestServer`（注意：测试结构的地板在相对坐标 y=1，站在地上的实体放在 y=2）
- GoP：`./gradlew :grimoireofpatchouli:runClient`（同时加载 kekkai 和 JEI）、`:grimoireofpatchouli:runGameTestServer`、`:grimoireofpatchouli:runShowcase`（依次宣言每张 GoP 符卡并截图）。加 `-PwithGoA` 会同时加载 GoA，用来测试联动（「明珠暗投」、黑樱剑改用楼观剑+白楼剑的配方）；不加则测试没有 GoA 的情况，两种都应该通过。再加 `-PwithJTG` 会同时加载 JTG，`-PwithGoA -PwithJTG` 就是四个模组一起玩。
- GoA：`./gradlew :grimoireofalice:runGameTestServer`（祭坛配方、小神社合成、蘑菇、面具、实体、蓬莱人复活、万宝槌、飞行、弹幕物品、太阳反弹、物品栏、生物群系修改器、地下特性、进度等）、`:grimoireofalice:runShowcase`（摆出所有方块、所有物品的展示框墙、穿着每件护甲的盔甲架、每种实体和物品弹幕的客户端副本、变小的玩家、时停反色，再打开魔理沙帽子和符卡袋的界面以及 JEI 的祭坛配方页，截图到 `grimoireofalice/run-showcase/screenshots/`）、`:grimoireofalice:runInteractionTest`（在真实客户端里按游戏按键操作道具——按住/松开右键、潜行、跳跃、挥手——并在日志里记录结果，`-Ponly=mallet,lamp` 只跑指定场景）、`:grimoireofalice:runWorldgenShowcase`（用固定种子建一个正常地形的世界，在日志里统计出生点周围生成的矿石、蘑菇和京丸牡丹，并在洞穴里的蘑菇前截图）
- JTG：`./gradlew :journeytogensokyo:runClient`、`:journeytogensokyo:runGameTestServer`（矿石生成与挖掘、矿石掉落、烧炼、箱子战利品、生成群系、生物放弹、友军、连锁爆炸、呼叫同伴、伤害减免、悬浮、5 张符卡、露米娅的阶段、延迟追踪与转向、合成台、灵梦与对话）、`:journeytogensokyo:runShowcase`（方块、物品、生物、战斗、露米娅、每张符卡、合成台界面、JEI 页面、灵梦的对话，截图到 `journeytogensokyo/run-showcase/screenshots/`，`-Ponly=mobs,reimu` 只拍指定视角）
- 渲染截图：`./gradlew :kekkai:runShowcase`，自动建一个超平坦世界，在面前摆一排弹幕，从 4 个角度截图，再拍符卡、东方道具、HUD 和物品图标到 `kekkai/run-showcase/screenshots/` 后退出。代码在 `kekkai/src/devtools`，不会打进发布的 jar。
