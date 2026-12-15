# 植物大战僵尸（Plant vs Zombies）

《面向对象开发技术》课程项目。用 Java 21 + JavaFX 实现一个完整可玩的 2D 塔防小游戏，重点演示**七大设计原则**与**九种设计模式**。

## 一、运行方式

- 环境：JDK 25（IDEA SDK）+ Maven（IDEA 自带），编译目标 `target 21`。
- 依赖：JavaFX 21.0.6（已本地缓存）。

```bash
# 命令行运行（使用 IDEA 自带 Maven）
mvn javafx:run

# 或在 IDEA 中：右键 Main → Run；或点击 Maven 面板的 javafx:run
```

操作：开始菜单点击「开始战斗」→ 点击顶部植物卡片选择植物 → 点击草坪格子种植；点击掉落的阳光收集；右上「重新开始」重开一局。

## 二、玩法与数值

| 植物 | 阳光 | 作用 |
|---|---|---|
| 向日葵 | 50 | 每 8s 产一颗阳光 |
| 豌豆射手 | 100 | 每 1.5s 射一发豌豆（20 伤害） |
| 寒冰射手 | 175 | 豌豆 + 3s 减速（速度减半） |
| 坚果墙 | 50 | 4000 血，纯防御 |
| 樱桃炸弹 | 150 | 1.2s 引信后 3×3 范围 1800 伤害，一次性 |

| 僵尸 | 说明 | 击杀得分 |
|---|---|---|
| 普通僵尸 | 200 血 | 100 |
| 路障僵尸 | 普通僵尸 + 200 护甲 | 150 |
| 铁桶僵尸 | 普通僵尸 + 800 护甲 | 250 |

共 10 波僵尸，波次逐渐增强，最后一波为「大波」；清空最后一波即胜利，僵尸走到最左端则失败。得分按击杀僵尸累计，顶部 HUD 实时显示波次/阳光/得分；植物按钮标注各自阳光价格。

## 三、包结构

```
com.pvz
├── Main                     入口（JavaFX Application）
├── config/GameConfig        全局常量（魔法数字集中管理）
├── core/                    内核：GameManager、SunManager、Lawn、Sun、Projectile、GameState
├── model/plant/             植物层：Plant + 5 种
├── model/zombie/            僵尸层：Zombie + 装饰者
├── attack/                  攻击层：Weapon、AttackStrategy + 具体实现
├── factory/                 工厂：PlantFactory、ZombieFactory + 3 具体工厂
├── damage/                  伤害责任链：Slow/Armor/Health
├── observer/                事件总线：GameEventBus、GameEventListener
├── render/                  渲染：Renderer + JavaFXRendererAdapter + AssetManager/Sprite
└── ui/                      界面：GameController
```

## 四、美术资源

游戏图片全部位于 `src/main/resources/images/`，运行时通过 `AssetManager` 从 classpath 读取；
GIF 会逐帧解码为 JavaFX 图像，由 `Sprite` 按每帧延迟循环播放。素材映射如下：

| 游戏对象 | 资源文件 |
|---|---|
| 草坪背景 | `background.jpg`（由素材库 `Map/map0.jpg` 裁切拼合为 900×600） |
| 向日葵 / 豌豆射手 / 寒冰射手 | `plants/sunflower.gif`、`plants/peashooter.gif`、`plants/snowpea.gif` |
| 坚果墙（完好 / 裂纹 / 严重裂纹） | `plants/wallnut.gif`、`plants/wallnut_cracked1.gif`、`plants/wallnut_cracked2.gif` |
| 樱桃炸弹（待机 / 爆炸） | `plants/cherrybomb.gif`、`plants/cherrybomb_boom.gif` |
| 普通 / 路障 / 铁桶僵尸（行走 / 啃食） | `zombies/{zombie,conehead,buckethead}_{walk,attack}.gif` |
| 豌豆 / 寒冰豌豆 | `bullets/pea_normal.png`、`bullets/pea_ice.png` |
| 阳光 | `sun.gif` |
| 顶部植物卡片 | `cards/card_*.png` |
| 开始菜单 / 失败 / 胜利 / 开始按钮 | `screen/MainMenu.png`、`screen/GameLoose.png`、`screen/GameVictory.png`、`screen/StartButton.png` |

替换美术时保持上述文件名即可，无需改动代码；新增植物或僵尸时，在 `JavaFXRendererAdapter`
里补充对应资源名和 `AssetManager` 加载分支即可。

## 五、九种设计模式 → 代码映射

| 模式 | 位置 | 说明 |
|---|---|---|
| **简单工厂** | `factory/PlantFactory` | `createPlant(type, row, col)` 按类型返回具体植物 |
| **工厂方法** | `factory/ZombieFactory`（+3 具体工厂） | 抽象工厂方法 `createZombie()`，波次生成时按时间选择工厂 |
| **单例** | `core/GameManager`、`core/SunManager` | 全局唯一游戏总控 / 阳光账户，私有构造 + `getInstance()` |
| **桥梁** | `Plant`(Abstraction) ↔ `Weapon`(Implementor) | 植物种类 × 攻击方式两个维度独立变化（豌豆/寒冰/爆炸/无） |
| **装饰者** | `ConeheadZombie`、`BucketheadZombie` 包裹 `NormalZombie` | 叠加护甲，`absorbArmor` 正确转发到内层 |
| **适配器** | `JavaFXRendererAdapter` 把 `GraphicsContext` 适配成 `Renderer` | 游戏逻辑与 UI 框架解耦 |
| **观察者** | `observer/GameEventBus` ↔ `GameEventListener` | 种植/击杀/收集阳光/胜负等事件广播 |
| **责任链** | `SlowHandler → ArmorHandler → HealthHandler` | 伤害按「减速→护甲→生命」链式处理 |
| **策略** | `Weapon`(Context) ↔ `AttackStrategy` | 攻击算法可替换（单发直射 / 范围爆炸） |

## 六、七大设计原则 → 体现点

| 原则 | 体现 |
|---|---|
| **SRP 单一职责** | `GameManager`(调度)、`SunManager`(阳光)、`Lawn`(格子)、`Renderer`(绘制) 各司其职 |
| **OCP 开闭** | 新增植物/僵尸只需加子类 + 工厂分支，不改已有逻辑 |
| **LSP 里氏替换** | 装饰僵尸可替换普通僵尸；`CherryBomb` 一次性爆炸不塞进持续射击接口 |
| **DIP 依赖倒置** | `GameManager` 依赖 `Renderer`/`Weapon`/`DamageHandler` 等抽象，而非具体类 |
| **ISP 接口隔离** | `Weapon`/`AttackStrategy`/`Renderer` 接口小而专 |
| **LoD 迪米特** | 实体间通过 `GameManager` 中介协作，不深链调用 |
| **CRP 共同重用** | 类按“一起变化”组织（攻击类聚在 `attack` 包等） |

## 七、关键设计说明

- **装饰者正确转发**：`ZombieDecorator.takeHealthDamage()` 转发给 `inner`；`ConeheadZombie.absorbArmor()` 先消耗本层护甲、耗尽后再 `inner.absorbArmor(rest)`，保证“护甲打穿才掉血”。
- **LSP 教学点**：`CherryBomb` 覆写 `update()`，引信燃尽触发一次 `BombWeapon.attack()` 后自我销毁，不参与“冷却→持续射击”节奏。
- **桥梁 vs 策略**：桥梁解决“植物与攻击方式”的结构解耦（组合两个类层次）；策略解决“攻击算法”的行为替换（武器持有可替换的 `AttackStrategy`）。
