# HBM 隐藏方块 / 物品清单

> 由运行期枚举 `Block`/`Item` registry 生成：命名空间以 `hbm:` 开头、且创造模式标签为 `null` 的条目。

> 共 **126 个方块**、**288 个物品**（其中 126 个是方块对应的 ItemBlock，实际独立物品 162 个）。


## 分类统计

| 类型 | 分类 | 数量 |
| --- | --- | --- |
| BLOCK | 机器/设备 | 30 |
| BLOCK | 铁轨 | 11 |
| BLOCK | 门 | 4 |
| BLOCK | 粉色木系列 | 5 |
| BLOCK | 电容(遗留) | 5 |
| BLOCK | 状态变体(开/关) | 6 |
| BLOCK | 技术/调试 | 8 |
| BLOCK | 未归类 | 57 |
| ITEM | ItemBlock(随方块) | 126 |
| ITEM | 枪械 | 28 |
| ITEM | 板状燃料 | 7 |
| ITEM | 材料 | 4 |
| ITEM | 遗留 | 15 |
| ITEM | 技术/调试 | 7 |
| ITEM | 未归类 | 101 |

## 未归类条目（没有明确所属逻辑）

这些条目靠名字无法判断应归入哪个标签页，还原时统一兜底：方块 → BlockTab，物品 → PartsTab。
如需单独指定分类，告诉我对应的目标标签页即可。

### 方块（57）

- `hbm:tile.crate_red` — 红色补给箱
- `hbm:tile.block_graphite_tritium` — 反应堆锂燃料（增殖）（遗留）
- `hbm:tile.block_graphite_drilled` — 钻孔石墨（遗留）
- `hbm:tile.brick_red` — 红房间砖块
- `hbm:tile.block_graphite_source` — 反应堆中子源（遗留）
- `hbm:tile.stone_keyhole` — 奇怪的石头
- `hbm:tile.block_graphite_rod` — 反应堆控制棒（遗留）
- `hbm:tile.corium_block` — 堆芯熔融物
- `hbm:tile.mud_block` — 毒泥
- `hbm:tile.ore_bedrock` — 基岩矿石
- `hbm:tile.obj_tester` — tile.obj_tester.name
- `hbm:tile.toxic_block` — 绿色软泥
- `hbm:tile.balefire` — tile.balefire.name
- `hbm:tile.piston_inserter` — 插入器
- `hbm:tile.floodlight_beam` — tile.floodlight_beam.name
- `hbm:tile.block_graphite_detector` — 反应堆中子探测棒（遗留）
- `hbm:tile.logic_block_invis` — tile.logic_block_invis.name
- `hbm:tile.mush_block` — tile.mush_block.name
- `hbm:tile.fusion_hatch` — 聚变反应堆端口
- `hbm:tile.acid_block` — 酸
- `hbm:tile.dummy_plate_launch_table` — tile.dummy_plate_launch_table.name
- `hbm:tile.skeleton_holder` — 哦，那家伙已经死了
- `hbm:tile.block_graphite_plutonium` — 反应堆燃料（增殖）（遗留）
- `hbm:tile.schrabidic_block` — Sa酸
- `hbm:tile.logic_block` — 地牢逻辑砖块
- `hbm:tile.fluid_pump` — 流量控制泵
- `hbm:tile.deco_loot` — 战利品堆
- `hbm:tile.dummy_block_blast` — tile.dummy_block_blast.name
- `hbm:tile.stone_keyhole_meta` — 奇怪的红房间砖块
- `hbm:tile.wand_tandem` — tile.wand_tandem.name
- `hbm:tile.dummy_port_compact_launcher` — tile.dummy_port_compact_launcher.name
- `hbm:tile.brick_forgotten_lock` — tile.brick_forgotten_lock.name
- `hbm:tile.fusion_heater` — 等离子加热器
- `hbm:tile.wand_jigsaw` — 结构魔杖方块（拼图）
- `hbm:tile.#undef` — tile.#undef.name
- `hbm:tile.pedestal` — 物品基座
- `hbm:tile.wand_logic` — 结构魔杖方块（逻辑）
- `hbm:tile.block_graphite_lithium` — 反应堆锂燃料（遗留）
- `hbm:tile.lantern_behemoth` — 旧路灯
- `hbm:tile.pwr_block` — PWR压水反应堆
- `hbm:tile.brick_forgotten` — 块
- `hbm:tile.mush_block_stem` — tile.mush_block_stem.name
- `hbm:tile.dummy_plate_compact_launcher` — tile.dummy_plate_compact_launcher.name
- `hbm:tile.rad_lava_block` — 放射性火山熔岩
- `hbm:tile.ntm_dirt` — 泥土
- `hbm:tile.taint` — 腐质
- `hbm:tile.wand_loot` — 结构魔杖方块（战利品）
- `hbm:tile.sulfuric_acid_block` — 硫酸
- `hbm:tile.wand_structure` — 结构保存方块
- `hbm:tile.seal_hatch` — 发射井舱门
- `hbm:tile.block_graphite_fuel` — 反应堆燃料（遗留）
- `hbm:tile.cable_diode` — 紫铜二极管
- `hbm:tile.slag` — tile.slag.name
- `hbm:tile.spotlight_beam` — tile.spotlight_beam.name
- `hbm:tile.dummy_port_launch_table` — tile.dummy_port_launch_table.name
- `hbm:tile.barrel_corroded` — 被腐蚀的桶
- `hbm:tile.structure_anchor` — tile.structure_anchor.name

### 物品（101）

- `hbm:item.chlorine1` — item.chlorine1.name
- `hbm:item.structure_solid` — item.structure_solid.name
- `hbm:item.orange3` — item.orange3.name
- `hbm:item.door_red` — 红门
- `hbm:item.cloud6` — item.cloud6.name
- `hbm:item.holotape_damaged` — 损坏的全息卡带
- `hbm:item.euphemium_plate` — Ep胸甲
- `hbm:item.beta` — Beta测试版功能
- `hbm:item.ore_seared` — 灼热的铁矿
- `hbm:item.ingot_metal` — item.ingot_metal.scrap.name
- `hbm:item.cloud3` — item.cloud3.name
- `hbm:item.structure_single` — item.structure_single.name
- `hbm:item.watch` — 破旧怀表
- `hbm:item.clay_tablet` — 泥板
- `hbm:item.pc6` — item.pc6.name
- `hbm:item.chlorine7` — item.chlorine7.name
- `hbm:item.chlorine6` — item.chlorine6.name
- `hbm:item.nothing` — 没有东西
- `hbm:item.achievement_icon` — item.achievement_icon.gofish.name
- `hbm:item.mp_fuselage_10_long_kerosene_dash` — 10号长弹体[煤油]
- `hbm:item.waste_plate_sa326` — 枯竭高浓度Sa326 板状燃料
- `hbm:item.orange8` — item.orange8.name
- `hbm:item.burnt_bark` — 烧焦树皮
- `hbm:item.pc3` — item.pc3.name
- `hbm:item.pc2` — item.pc2.name
- `hbm:item.structure_randomly` — item.structure_randomly.name
- `hbm:item.missile_test` — item.missile_test.name
- `hbm:item.ore_separated` — 分离的铁矿
- `hbm:item.syringe_mkunicorn` — 独角兽
- `hbm:item.chlorine3` — item.chlorine3.name
- `hbm:item.waste_plate_u235` — 枯竭高浓度铀-235 板状燃料
- `hbm:item.orange5` — item.orange5.name
- `hbm:item.ore_centrifuged` — 离心铁矿
- `hbm:item.weapon_mod_test` — 射速升级
- `hbm:item.orange2` — item.orange2.name
- `hbm:item.mysteryshovel` — 易碎锹
- `hbm:item.euphemium_kit` — Ep工具箱
- `hbm:item.kit_custom` — item.kit_custom.name
- `hbm:item.cloud8` — item.cloud8.name
- `hbm:item.bottle2_empty` — 空瓶
- `hbm:item.coal_eternal` — 永恒之煤
- `hbm:item.ore_purified` — 净化铁矿
- `hbm:item.padlock_unbreakable` — 牢不可破的挂锁
- `hbm:item.broken_item` — 损坏的物品
- `hbm:item.euphemium_boots` — Ep靴子
- `hbm:item.cloud5` — item.cloud5.name
- `hbm:item.waste_plate_mox` — 枯竭MOX 板状燃料
- `hbm:item.mp_fuselage_15_kerosene_pip` — 15号弹体[煤油]
- `hbm:item.ingot_u238m2` — 亚稳铀238-2锭
- `hbm:item.structure_randomized` — item.structure_randomized.name
- `hbm:item.bismuth_tool` — 磁力提取器
- `hbm:item.ore_deepcleaned` — 深清洁铁矿
- `hbm:item.ore_nitrocrystalline` — 亚硝基结晶铁矿
- `hbm:item.scrap_plastic` — 塑料废料
- `hbm:item.ore_enriched` — 富集铁矿
- `hbm:item.pc8` — item.pc8.name
- `hbm:item.cloud2` — item.cloud2.name
- `hbm:item.card_aos` — 黑桃A
- `hbm:item.bottle_empty` — 空可乐瓶
- `hbm:item.pc5` — item.pc5.name
- `hbm:item.fluid_icon` — 无
- `hbm:item.waste_plate_pu238be` — 枯竭钚238-铍 板状燃料
- `hbm:item.chlorine5` — item.chlorine5.name
- `hbm:item.book_of_` — 车厢书
- `hbm:item.orange7` — item.orange7.name
- `hbm:item.train` — 平板载货电车
- `hbm:item.waste_plate_ra226be` — 枯竭镭226-铍 板状燃料
- `hbm:item.pc1` — item.pc1.name
- `hbm:item.holotape_image` — 全息卡带
- `hbm:item.chlorine2` — item.chlorine2.name
- `hbm:item.book_lore` — 测试
- `hbm:item.waste_plate_u233` — 枯竭高浓度铀-233 板状燃料
- `hbm:item.page_of_` — 书页之一
- `hbm:item.orange4` — item.orange4.name
- `hbm:item.book_lemegeton` — 所罗门之钥
- `hbm:item.ore_nitrated` — 硝化铁矿
- `hbm:item.cbt_device` — CBT装置
- `hbm:item.stamp_book` — 书页锻模之一
- `hbm:item.template_folder` — 机器模板文件夹
- `hbm:item.orange1` — item.orange1.name
- `hbm:item.ore_cleaned` — 清洁铁矿
- `hbm:item.cloud7` — item.cloud7.name
- `hbm:item.record_glass` — 音乐唱片
- `hbm:item.apple_euphemium` — Ep苹果
- `hbm:item.euphemium_helmet` — Ep头盔
- `hbm:item.missile_custom` — 定制导弹
- `hbm:item.card_qos` — 黑桃皇后
- `hbm:item.cloud4` — item.cloud4.name
- `hbm:item.ore_bedrock` — 基岩铁矿
- `hbm:item.structure_pattern` — item.structure_pattern.name
- `hbm:item.pc7` — item.pc7.name
- `hbm:item.ams_core_thingy` — Thingy[AMS/DFC核心]
- `hbm:item.cloud1` — item.cloud1.name
- `hbm:item.chlorine8` — item.chlorine8.name
- `hbm:item.bobmazon_hidden` — 隐藏目录
- `hbm:item.pc4` — item.pc4.name
- `hbm:item.euphemium_legs` — Ep护腿
- `hbm:item.waste_plate_pu239` — 枯竭高浓度钚-239 板状燃料
- `hbm:item.chlorine4` — item.chlorine4.name
- `hbm:item.ore_byproduct` — 铁晶体碎片
- `hbm:item.orange6` — item.orange6.name

## 其余分类明细

### BLOCK · 机器/设备（30）

- `hbm:tile.field_disturber` — 高能场干扰机
- `hbm:tile.oil_pipe` — 原油抽取管
- `hbm:tile.machine_electric_furnace_on` — 电炉
- `hbm:tile.machine_controller` — 反应堆遥控模块
- `hbm:tile.zirnox_destroyed` — 损毁的ZIRNOX
- `hbm:tile.icf_block` — ICF激光器
- `hbm:tile.crystal_pulsar` — 脉动水晶
- `hbm:tile.barricade` — 沙袋
- `hbm:tile.pile_block` — 芝加哥反应堆
- `hbm:tile.conveyor` — 输送带
- `hbm:tile.machine_schrabidium_battery` — Sa326蓄电池（遗留）
- `hbm:tile.machine_difurnace_on` — 高炉（遗留）
- `hbm:tile.machine_rtg_furnace_off` — 放射性同位素热力炉[RTG]
- `hbm:tile.conveyor_double` — 双轨道输送带
- `hbm:tile.machine_dineutronium_battery` — Spark蓄电池（遗留）
- `hbm:tile.machine_rtg_furnace_on` — 放射性同位素热力炉[RTG]
- `hbm:tile.crystal_hardened` — 硬化黑水晶
- `hbm:tile.machine_furnace_brick_on` — 砖砌炉
- `hbm:tile.conveyor_triple` — 三轨道输送带
- `hbm:tile.machine_puf6_tank` — 六氟化钚储罐
- `hbm:tile.machine_boiler_off` — 锅炉
- `hbm:tile.machine_difurnace_rtg_on` — 核高炉（遗留）
- `hbm:tile.machine_battery` — 蓄电池（遗留）
- `hbm:tile.conveyor_chute` — 输送带滑槽
- `hbm:tile.machine_lithium_battery` — 锂蓄电池（遗留）
- `hbm:tile.crystal_virus` — 黑水晶
- `hbm:tile.machine_battery_potato` — 马铃薯电池组（遗留）
- `hbm:tile.conveyor_lift` — 垂直输送带
- `hbm:tile.machine_uf6_tank` — 六氟化铀储罐
- `hbm:tile.conveyor_express` — 快速输送带

### BLOCK · 铁轨（11）

- `hbm:tile.rail_large_buffer` — 标准轨距缓冲停止轨道(5m)
- `hbm:tile.rail_narrow_curve` — tile.rail_narrow_curve.name
- `hbm:tile.rail_large_straight` — 标准轨距铁轨(5m)
- `hbm:tile.rail_large_curve` — 标准轨距弯曲轨道(5m)
- `hbm:tile.rail_large_switch_flipped` — 标准轨距铁路道岔(15m 右转)
- `hbm:tile.rail_large_straight_short` — 标准轨距铁轨(1m)
- `hbm:tile.rail_narrow_straight` — tile.rail_narrow_straight.name
- `hbm:tile.rail_large_curve_7` — 标准轨距弯曲轨道(7m)
- `hbm:tile.rail_large_ramp` — 标准轨距坡道铁轨(5m)
- `hbm:tile.rail_large_switch` — 标准轨距铁路道岔(15m 左转)
- `hbm:tile.rail_large_curve_9` — 标准轨距弯曲轨道(9m)

### BLOCK · 门（4）

- `hbm:tile.door_office` — 办公室门
- `hbm:tile.door_bunker` — 仓门
- `hbm:tile.door_metal` — 金属门
- `hbm:tile.door_red` — 红门

### BLOCK · 粉色木系列（5）

- `hbm:tile.pink_slab` — 粉色木半砖
- `hbm:tile.pink_log` — 粉色原木
- `hbm:tile.pink_double_slab` — tile.pink_double_slab.name
- `hbm:tile.pink_stairs` — 粉色木台阶
- `hbm:tile.pink_planks` — 粉色木板

### BLOCK · 电容(遗留)（5）

- `hbm:tile.capacitor_gold` — 金电容（遗留）
- `hbm:tile.capacitor_schrabidate` — Sa酸铁电容（遗留）
- `hbm:tile.capacitor_tantalium` — 钽电容器（遗留）
- `hbm:tile.capacitor_bus` — 电容总线（遗留）
- `hbm:tile.capacitor_niobium` — 铌电容（遗留）

### BLOCK · 状态变体(开/关)（6）

- `hbm:tile.spotlight_halogen_off` — tile.spotlight_halogen_off.name
- `hbm:tile.lamp_tritium_green_on` — 绿色氚灯
- `hbm:tile.spotlight_incandescent_off` — tile.spotlight_incandescent_off.name
- `hbm:tile.spotlight_fluoro_off` — tile.spotlight_fluoro_off.name
- `hbm:tile.lamp_tritium_blue_on` — 蓝色氚灯
- `hbm:tile.reinforced_lamp_on` — 强化红石灯

### BLOCK · 技术/调试（8）

- `hbm:tile.geysir_nether` — tile.geysir_nether.name
- `hbm:tile.wand_air` — 结构魔杖方块（空气）
- `hbm:tile.dungeon_spawner` — tile.dungeon_spawner.name
- `hbm:tile.volcanic_lava_block` — 火山熔岩
- `hbm:tile.digamma_matter` — tile.digamma_matter.name
- `hbm:tile.event_tester` — tile.event_tester.name
- `hbm:tile.geysir_chlorine` — tile.geysir_chlorine.name
- `hbm:tile.fire_digamma` — 挥之不去的迪伽马之火

### ITEM · 枪械（28）

- `hbm:item.gun_heavy_revolver_protege` — 门徒
- `hbm:item.gun_flamer_daybreaker` — 破晓之时
- `hbm:item.gun_maresleg_akimbo` — 双持杠杆式霰弹枪
- `hbm:item.gun_autoshotgun_sexy` — Sexy
- `hbm:item.gun_amat_penance` — 忏悔
- `hbm:item.gun_light_revolver_dani` — 日与夜
- `hbm:item.gun_minigun_dual` — 双联转管机枪
- `hbm:item.gun_maresleg_broken` — 支离破碎
- `hbm:item.gun_autoshotgun_heretic` — 异教徒
- `hbm:item.gun_amat_subtlety` — 明敏
- `hbm:item.gun_debug` — item.gun_debug.name
- `hbm:item.gun_hangman` — 刽子手
- `hbm:item.gun_henry_lincoln` — 林肯拉杆枪
- `hbm:item.gun_double_barrel_sacred_dragon` — 圣龙
- `hbm:item.gun_star_f_akimbo` — 打靶手枪
- `hbm:item.gun_minigun_lacunae` — 空白
- `hbm:item.gun_flamer_topaz` — “黄玉先生”喷射器
- `hbm:item.gun_autoshotgun_shredder` — 粉碎者
- `hbm:item.gun_folly` — Digamma原型“愚蠢”
- `hbm:item.gun_mas36` — 南方之星
- `hbm:item.gun_aberrator` — 离散者
- `hbm:item.gun_uzi_akimbo` — 双持乌兹冲锋枪
- `hbm:item.gun_aberrator_eott` — 暴风之眼
- `hbm:item.gun_laser_pistol_morning_glory` — 牵牛花
- `hbm:item.gun_laser_pistol_pew_pew` — 散射
- `hbm:item.gun_light_revolver_atlas` — Atlas
- `hbm:item.gun_heavy_revolver_lilmac` — 小麦金塔
- `hbm:item.gun_g3_zebra` — 斑马步枪

### ITEM · 板状燃料（7）

- `hbm:item.plate_fuel_u233` — 高浓度铀-233 板状燃料
- `hbm:item.plate_fuel_pu238be` — 钚238-铍 板状燃料
- `hbm:item.plate_fuel_ra226be` — 镭226-铍 板状燃料
- `hbm:item.plate_fuel_u235` — 高浓度铀-235 板状燃料
- `hbm:item.plate_fuel_mox` — MOX 板状燃料
- `hbm:item.plate_fuel_sa326` — 高浓度Sa326 板状燃料
- `hbm:item.plate_fuel_pu239` — 高浓度钚-239 板状燃料

### ITEM · 材料（4）

- `hbm:item.memory` — 记忆存储卡
- `hbm:item.circuit_star_piece` — SC-印刷电路板
- `hbm:item.circuit_star` — 星控制 电路板
- `hbm:item.circuit_star_component` — 星控制 芯片组

### ITEM · 遗留（15）

- `hbm:item.sat_laser` — 轨道死光炮（遗留）
- `hbm:item.pile_rod_uranium` — 芝加哥反应堆 铀棒（遗留）
- `hbm:item.sat_radar` — 雷达探测卫星（遗留）
- `hbm:item.pile_rod_source` — 芝加哥反应堆 镭226-铍中子源（遗留）
- `hbm:item.sat_resonator` — X晶体共振卫星（遗留）
- `hbm:item.pile_rod_pu239` — 芝加哥反应堆增殖铀棒（遗留）
- `hbm:item.sat_foeq` — 实验型核能PEAF-Mk.I FOEQ Duna探测器（遗留）
- `hbm:item.pile_rod_boron` — 芝加哥反应堆 控制棒（遗留）
- `hbm:item.pile_rod_plutonium` — 芝加哥反应堆 钚棒（遗留）
- `hbm:item.sat_miner` — 小行星采矿飞船（遗留）
- `hbm:item.sat_lunar_miner` — 月球采矿飞船（遗留）
- `hbm:item.sat_mapper` — 地表测绘卫星（遗留）
- `hbm:item.pile_rod_lithium` — 芝加哥反应堆锂燃料棒（遗留）
- `hbm:item.pile_rod_detector` — 芝加哥反应堆控制/探测棒（遗留）
- `hbm:item.sat_scanner` — 绘测和资源探测卫星（遗留）

### ITEM · 技术/调试（7）

- `hbm:item.ammo_secret` — 银弹
- `hbm:item.key_red` — 红色钥匙
- `hbm:item.key_red_cracked` — 破碎的钥匙
- `hbm:item.mech_key` — 大号银钥匙
- `hbm:item.ammo_debug` — item.ammo_debug.name
- `hbm:item.item_secret` — SB-26成分
- `hbm:item.book_secret` — 3-596-50802-9

## 还原方式

设置界面新增 **显示隐藏内容** 开关（`showHiddenContent`，默认关）：
- 开启：把上述隐藏项按下方规则放回 HBM 的创造标签页，并同步解除 NEI 隐藏；
- 关闭：恢复原始隐藏状态（内部记录了原始创造标签，可逆）；
- 创造标签页每次打开动态构建，切换后立即生效；配置写入 `config/hbmhashup-integrations.properties`。

> 实测还原 **124 个方块 + 162 个物品**：`floodlight_beam` / `spotlight_beam` 两个光束方块没有图标、
> 也没有实际用途，刻意跳过（否则创造栏里是两个空白格）；`kit_custom` 原本 `getSubItems` 为空，
> 由 `MixinItemKitCustom` 补一个默认工具包后才可见。诊断过程与 NEI 侧验证见
> [`NEI集成与隐藏物品补全.md`](./NEI集成与隐藏物品补全.md)。

### 分类规则（按名称 + 功能）

| 目标标签页 | 判定 |
| --- | --- |
| `MissileTab` | 名称含 `missile` / `launch_table` / `launchpad` / `mp_fuselage` |
| `NukeTab` | 名称含 `nuke` / `bomb` |
| `MachineTab` | 含 `machine` / `fusion` / `pwr` / `icf` / `pile` / `conveyor` / `piston` / `fluid_pump` / `cable` / `pedestal` / `seal_hatch` / `crate` / `barricade` / `controller` / `disturber` / `zirnox` / `oil_pipe` |
| `WeaponTab` | 物品含 `gun_` / `ammo_` / `weapon_mod` |
| `ConsumableTab` | 物品含 `apple` / `syringe` / `bottle` |
| `BlockTab` | 其余方块（建筑、自然、装饰、结构、技术占位） |
| `PartsTab` | 其余物品（材料、零件、燃料、彩蛋） |

### NEI 同步

HBM 的 `NEIConfig.loadConfig()` 用 `API.hideItem(...)` 把一批物品从 NEI 面板移除（秘密枪械、`ingot_metal`、开启状态机器、`dummy_*`、`conveyor`、粉木系列、`coal_eternal` 等）。
本模组用 `MixinNEIConfig` 拦截这些调用：**开关开启时跳过隐藏，关闭时反射恢复原行为**。
该 Mixin 放在独立的 `mixins.hbmhashup.nei.json`（`required:false`），NEI 未安装时自动跳过，不影响启动。

因此开启后：

- **图标**：NEI 直接读物品贴图显示；
- **配方**：HBM 未移除任何配方（源码中没有 `removeRecipe`），原有配方会在 NEI 中正常显示；
- **例外**：纯技术占位/调试项（`dummy_*`、`wand_*`、`obj_tester`、`tile.#undef`、`pc1~8`、`chlorine1~8` 等）本来就没有配方，NEI 会显示物品但无配方，这是 HBM 原始设计，不是还原造成的。

### 「正常工作」的边界

- 机器/枪械/材料等按 HBM 原有逻辑工作；
- `dummy_*`、`spotlight_beam`、`logic_block_invis` 等技术方块放置后可能没有实体碰撞或渲染，仅用于内部逻辑，拿取后请谨慎放置；
- 遗留方块（`block_graphite_*`、`capacitor_*`）保留旧版行为，不保证与新版本机器配套。
