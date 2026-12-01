# RBMK 指令控制台（Terminal）逻辑

本文把「指令控制台」这条链路从上到下拆开：终端怎么发、无线电报怎么传、控制器怎么派发、
目标方块怎么执行、以及我们加的统一 5 条指令落在哪一行代码上。

先分清两个容易混的东西：

| 方块 | 玩家常叫 | 本质 | 能不能发 RoR 指令 |
| --- | --- | --- | --- |
| `rbmk_terminal` | 指令控制台 / 终端 | 一台"打字机"，把字符串广播到某个频道 | **能**（`send` / `start` / `FUN:submit`） |
| `rbmk_console` | 控制台 / 大屏幕 | 15×15 扫描整根柱子，纯显示 + 点按钮调棒位 | 不能（只有 OC 的 `setLevel` 等） |

下面主要讲前者，最后附后者的差异。

---

## 一、链路总览

```
玩家输入 (GUI 回车 / FUN:submit)
        │  {cmd:"send setrods!40"}
        ▼
TileEntityRBMKTerminal.eval()            解析 chan / start / stop / send / clear …
        │  RTTYSystem.broadcast(world, channel, "setrods!40")
        ▼
RTTYSystem  (按 world+channel 存本 tick 最新信号)
        │  updateBroadcastQueue() 每 tick 结算一次
        ▼
TileEntityRadioTorchController.updateEntity()      贴在目标方块上、同频道监听
        │  runRORFunction("FUN:setrods", ["40"])
        ▼
目标方块 (instanceof IRORInteractive)               RBMK 柱体 / 旧版反应堆 / 门 / 炮塔…
        │
        ▼
执行（改棒位 / 改热量 / 改阈值 …）或返回字符串给读取器
```

要点：**终端自己永远不碰反应堆**。它只广播字符串，真正"落到方块上"的是贴在方块上的
无线电红石控制器（Radio Torch Controller）。所以终端 ↔ 反应堆之间必须有一个控制器，
并且频道名要完全一致（区分大小写、前后空格都会导致收不到）。

---

## 二、终端本体的逻辑（`TileEntityRBMKTerminal`）

### 2.1 输入通路

1. GUI 里敲字，回车（keyTyped `b == 28`）→ 发 `NBTControlPacket{cmd: 文本}`；
2. 服务端 `receiveControl()` 取出 `cmd`，交给 `eval(cmd)`；
3. 也可以被别的 RoR 设备"代打"：`FUN:submit!command` 直接走同一个 `eval()`。

`hasPermission()` 限定 15 格内（`distSq < 225`），即近距离才能操作。

### 2.2 本地命令表（只有终端认，不会广播出去）

| 命令 | 行为 |
| --- | --- |
| `chan <freq>` | 设置广播频道（`<freq>` 是字符串，不是数字，`1200`、`rbmk1` 都行） |
| `chan` | 清空频道 |
| `start <cmd>` | 记住 `<cmd>`，**每 tick** 往当前频道广播一次（保位/持续压指令用） |
| `stop` | 停止重复广播 |
| `send <cmd>` | 广播一次 |
| `clear` | 清空 17 行历史 |
| `selfdestruct` | 移除终端并在原地放一次 5.0 当量爆炸（带穿甲/点燃） |
| `horse` | 彩蛋 |

未识别的输入会在历史里压一行 `Unrecognized command!`（该文本是硬编码英文，不走 lang）。
在 `start` 状态下如果没有设频道，`updateEntity` 不会广播；`send` 时没频道则提示
`Cannot send - no channel set`。

> 历史数组 17 行，`push()` 是整体下移、最新在最上面。

### 2.3 终端对外暴露的 RoR 接口（给别人控制它）

| 功能 | 说明 |
| --- | --- |
| `FUN:write!<文本>` | 追加一行（`:` 分隔的参数会被拼回空格） |
| `FUN:set<行号>!<文本>` | 直接改写第 1–17 行，用来做 HUD/仪表盘 |
| `FUN:clear` | 清屏 |
| `FUN:submit!<命令>` | 等价于玩家敲回车，走 `eval()` |

OpenComputers 侧（组件名 `rbmk_terminal`）：`enableOCMode(bool)`、`isOCMode()`、`write(str)`、
`writeln(str)`、`readInput()`、`getAllHistory()`、`clearScreen()`。开了 OC 模式后终端不再自己
广播 `repeatCmd`，改成由 OC 程序往里写文本。

---

## 三、无线电报（RTTY）的传输语义

`RTTYSystem`（`com/hbm/tileentity/network/RTTYSystem.java`）：

- 频道键是 `(世界, 频道名字符串)`，**不是数字**，所以 `12.00` 和 `1200` 是两个频道；
- `broadcast(world, channel, signal)` 只是把信号塞进「本 tick 待发布表」；
  **如果同一个频道在同一 tick 收到多个纯数字信号，会被相加**（`NumberUtils.isNumber` 分支），
  字符串信号则后者覆盖前者；
- `updateBroadcastQueue()` 每 tick 结算：把待发布表刷进 `broadcast`，并顺手塞一个
  彩蛋频道 `2012-08-06`（会"演奏"音乐）；
- 控制器侧用 `timeStamp >= worldTime - 1` 判断"信号还新鲜"，过期就不再重发，
  `polling = true` 时每 tick 都重发，`false` 时只在信号变化时发一次。

这条"数字相加"的规则很重要：多个读取器写同一频道会把数值求和，而不是覆盖，
做总量监控时可以故意利用它，但做单点控制时别让两条指令挤同一个频道。

---

## 四、派发与解析（控制器 → 目标方块）

`TileEntityRadioTorchController.updateEntity()`：

```java
String rec = "" + chan.signal;                     // 收到的原始字符串
if (rec.equals("selfdestruct")) { ...爆炸... }      // 特殊：控制器自杀
...
ror.runRORFunction("FUN:" + IRORInteractive.getCommand(rec),
                   IRORInteractive.getParams(rec));
```

- 目标方块取自控制器**背面**那一格，且必须 `instanceof IRORInteractive`；
- 命令名统一转小写；
- `getCommand/getParams` 规则：`名字!参数1:参数2`
  - `!` 只能出现一次，多个 → `Exception: Multiple Name Separators`
  - 名字为空 → `Exception: Null Command`
  - 没有 `!` 时参数数组为空（`scram`、`clear` 这类就是这么调的）；
  - 参数按 `:` 切分，**参数里不能出现 `:`**。
- 参数类型解析（`IRORInteractive`）：
  - `parseInt(v, min, max)`：先按整数解析，失败再按浮点四舍五入，越界/非法 →
    `Exception: Parameter in Invalid Format`；
  - `parseBool(v)`：`1/true/on`、`0/false/off`。
- 控制器**吞掉** `RORFunctionException`（catch 后什么都不做），所以参数写错不会崩，
  但也不会留下任何提示——调试时建议先用读取器确认频道通不通。

读取方向（`TileEntityRadioTorchReader`）：玩家填名字 `heat`，它内部拼成
`provideRORValue("VAL:heat")` 再广播数值；返回 `null` 表示该方块不认这个值，不会广播。

---

## 五、RBMK 本体各柱体的原生 RoR 表

| 方块 | 可读（VAL） | 可写（FUN） |
| --- | --- | --- |
| `rbmk_fuel_rod` 燃料棒 | `columnheat` `rodheat` `depletion` `xenon` `fastflux` `slowflux` `flux` | 无 |
| `rbmk_control_rod` 手动控制棒 | `extraction`（0–100） | `setrods!0..100`、`extendrods!-100..100` |
| `rbmk_control_auto` 自动控制棒 | `extraction` | 无（靠 GUI 里的上下限/函数自动调） |
| `rbmk_boiler` 锅炉 | `feed` `steam` `consumption` | 无 |
| `rbmk_heater` 加热器 | `in` `out` | 无 |
| `rbmk_console` 大屏幕 | —（不是 RoR 通道，见第六节） | — |

也就是说，**原版 RBMK 只能远程调棒位，不能远程调融毁/散热/燃烧速率**——这正是我们补的那一层。

---

## 六、我们补的统一 5 条指令（`ReactorCommandState`）

作用范围：HBM 本体 RBMK 柱体（基类 + 燃料棒）以及全部旧版反应堆。

| 指令 | 参数 | 作用点 |
| --- | --- | --- |
| `FUN:setmeltdown!0/1` | 0 关、1 开 | 关掉时 `meltdown()` 在 HEAD 被取消，并把热量清零（等于"熔毁免疫"） |
| `FUN:setthreshold!0..100000` | 整数；`-1`/未设置 = 用原生阈值 | 直接替换 `maxHeat()` 的返回值（RBMK 原生默认 1500） |
| `FUN:setconduction!0..100` | 越高散热越快 | 每 tick 在 `updateEntity` 末尾乘 `1 - conduction × 0.0002`（默认 50 → 每 tick 额外掉 1%） |
| `FUN:setfuelrate!0..200` | 100 = 原速 | 按"本 tick 热量增量 × fuelRate/100"缩放（只缩放增量，不动已有热量） |
| `FUN:scram` | 无 | 紧急停堆：热量清零（RBMK 侧；旧版反应堆还会清燃烧时间） |

可读值：`VAL:threshold`（`native` 表示用原生值）、`VAL:conduction`、`VAL:fuelrate`、
`VAL:meltdown`；原生值（如 `VAL:columnheat`）继续走各自实现。

实现落点：

| 文件 | 关键注入 |
| --- | --- |
| `mixin/reactor/MixinRBMKBase.java` | `meltdown()` HEAD 取消；`maxHeat()` RETURN 换阈值；实现 `IRORInteractive/IRORValueProvider` 与 `getState/getHeat/setHeat` |
| `mixin/reactor/MixinRBMKRod.java` | `getFunctionInfo` 合并指令表；`updateEntity` TAIL 按 `rateFactor/coolingFactor` 修正热量 |
| `reactor/ReactorCommandState.java` | 参数范围、NBT 持久化（`hashupRor*`）、`merge()/value()/handle()` |
| `reactor/ReactorStateHolder.java` | 基类与子类之间转发 `state/heat`（因为 `heat` 只在基类里） |

注意语义差异：RBMK 的 `meltdown()` 不像旧版反应堆那样只炸自己——它会沿着整根柱子
（`columns` 集合）逐个 `onMelt()`，并把邻近的燃料棒变堆芯熔融物，所以 `setthreshold` 一定要
低于 `maxHeat()` 才安全，乱调等于把整堆拆了。

**推荐联锁写法**（读取器 → 外部逻辑 → 控制器）：

```
# 终端里一次配好
chan rbmk_a
send setthreshold!1200
send setconduction!60
send setfuelrate!100
start setrods!45        ← 保位，防止有人手动抽棒
# 需要紧急停堆时：send scram（或用 start scram 持续压住，直到手动 stop）
```

---

## 七、大屏幕控制台（`rbmk_console`）的不同之处

它不走 RoR，逻辑是"每 10 tick 扫一次 15×15 的柱子"：

- `rescan()`：以自身为中心 15×15（225 列）读每根 `TileEntityRBMKBase` 的
  `getConsoleType()` + `getNBTForConsole()`，额外补 `heat/maxHeat/indicator/moderated`，
  并把燃料棒的 `lastFluxQuantity` 累加成通量曲线（60 点环形缓冲）；
- `prepareScreenInfo()`：6 块可配置屏幕，按选定列集合算平均温度、燃耗、氙毒、通量等；
- 操作：GUI 里点列直接改对应控制棒的 `targetLevel`（0–1），没有"指令"概念；
- OpenComputers（组件名 `rbmk_console`）：`getColumnData(x,y)`、`setLevel(v)`（改全部手动棒）、
  `setColumnLevel(x,y,v)`、`setColorLevel(color,v)`、`getRBMKPos()`；
  坐标换算与屏幕朝向 `rotation` 有关（0–3 各一套映射）。

选型建议：批量/程序化控制用终端 + 控制器（字符串指令，能联锁、能远程）；
人肉盯着调棒位用大屏幕（直观，但一根一根点）。

---

## 八、代码索引（原版 + 我们的 5 条指令）

| 位置 | 内容 |
| --- | --- |
| `TileEntityRBMKTerminal.java:59` | `eval()` 本地命令分发 |
| `TileEntityRBMKTerminal.java:105` | `push()` 历史栈 |
| `TileEntityRBMKTerminal.java:321` | `getFunctionInfo()`（write/set/submit/clear） |
| `TileEntityRBMKTerminal.java:326` | `runRORFunction()` |
| `RTTYSystem.java:17` | `broadcast()`（数字相加） |
| `RTTYSystem.java:39` | `updateBroadcastQueue()`（每 tick 结算 + 彩蛋频道） |
| `TileEntityRadioTorchController.java:65` | 派发 `runRORFunction("FUN:" + …)` |
| `TileEntityRadioTorchReader.java:64` | 取值 `provideRORValue("VAL:" + name)` |
| `api/hbm/redstoneoverradio/IRORInteractive.java` | `!` / `:` 分隔符、`getCommand/getParams/parseInt/parseBool` |
| `TileEntityRBMKRod.java:147` | `heat > maxHeat()` → `meltdown()` |
| `TileEntityRBMKBase.java:75` | `maxHeat()` 默认 1500（被 `setthreshold` 覆盖） |
| `TileEntityRBMKBase.java:367` | `meltdown()` 整柱连锁 |
| `TileEntityRBMKConsole.java:78` | `rescan()` 15×15 扫描 |
| `TileEntityRBMKConsole.java:420/561/588` | OC `getColumnData/setLevel/setColumnLevel` |

---

## 九、控制台的 RoR 双向收发（封套报文）

原版终端只会「广播一串字」，看不出这条指令发给谁、也收不到任何回报。现在加了一层**封套**：

```
[时间][目标机器][上一条指令]:"内容"
```

例：`[128400][冷凝泵@12,64,-3][setrods!40]:"setrods!55"`

| 字段 | 含义 |
| --- | --- |
| `时间` | 发送方的 `world.getTotalWorldTime()`，用于排序/去重 |
| `目标机器` | `*`（广播）、`x,y,z`、或 `名称@x,y,z` |
| `上一条指令` | 同一目标上一次发过的载荷（没有则 `-`），用于上下文关联 |
| `内容` | 真正的 RoR 载荷，如 `setrods!40`；里面的 `"` 与 `\` 会转义 |

### 9.1 新增命令（在终端 GUI 里输入）

| 命令 | 作用 |
| --- | --- |
| `target x,y,z` | 目标设为某个方块坐标 |
| `target 名称 x,y,z` | 起别名并记住（`target 名称` 以后可直接用） |
| `target 名称` | 用记住的别名 |
| `target *` / `target` | 恢复广播（默认） |
| `recv on` / `recv off` / `recv` | 开/关收包记录、查看当前状态 |
| 直接粘一整条封套 | 按报文里的目标与上下文发送它的 `内容` |

> OC 模式（`enableOCMode true`）下终端由 OC 程序接管：新命令不生效、也不会自动记录收包，
> 与原生「OC 模式下终端只负责显示」的语义保持一致。

`send` / `start` 的规则：

- **目标是 `*`**：线上发**裸报文**（`setrods!40`），和原版一模一样，任何设备都认；
- **目标是具体坐标**：线上发**封套**，由本模组的无线电红石控制器解包后再派发；
- 两种情况下**历史里显示的永远是封套格式**，所以日志读起来统一。
- `start` 会把已经包好的那条报文存进 `repeatCmd` 每 tick 重发，时间戳固定为按下 `start` 的那一刻
  （避免每 tick 变化导致下游「信号变了」而反复执行）。

### 9.2 控制器怎么解包

`TileEntityRadioTorchController` 在解析前先看报文是不是封套：

| 情况 | 行为 |
| --- | --- |
| 不是封套 | 原版行为，一个字节都不变 |
| 封套且目标 = `*` 或 = 控制器所连方块坐标 | 拆出 `内容` 正常派发（`runRORFunction("FUN:"+名字, 参数)`) |
| 封套但目标不是自己 | 派发一个不存在的指令名，等于**静默忽略**（不报错、不影响同频道其他设备） |

实现是重定向 `IRORInteractive.getCommand/getParams` 这两个静态接口方法，所以既不碰
`runRORFunction` 的接收者签名，也不会因为没装 OpenComputers 而验证失败。
控制器所连坐标在 tick 开头算好放进静态字段（服务端单线程逐个 tick，不会串台）。

### 9.3 接收侧

每 tick 监听自己频道上的最新信号：

- **封套**：原样显示；目标是 `*` 或本机坐标时前面加 `>>`，表示「这条是给本机的」；
- **裸报文**（例如读取器广播的数值）：补成 `[时间][?][上一条]:"内容"`——`目标机器` 未知，
  因为 RTTY 频道本身不携带发送者信息；
- 自己刚发出去的那条不算收到（按文本比对过滤）；
- `recv off` 可以关掉记录，免得频道繁忙时把 17 行历史刷满。

控制台**只记录不执行**：真正干活的是控制器；也没有「回复发送者」的能力，因为报文里没有发送者字段
（要双向对话，请让两端各自配一个控制台 + 控制器，用坐标互相寻址）。

### 9.4 可读值（新增）

| 名称 | 含义 |
| --- | --- |
| `VAL:channel` | 当前频道（空字符串=未设置） |
| `VAL:target` | 当前目标（`*` / `x,y,z` / `名称@x,y,z`） |
| `VAL:prev` | 上一条载荷 |
| `VAL:last` | 最近一条收到的原始报文 |
| `VAL:recv` | 收包记录是否开启（1/0） |

这几个值和原生的 `FUN:write/set/submit/clear` 一起出现在 `getFunctionInfo()` 里，
所以读取器填 `target`、`last` 就能远程监控控制台。

### 9.5 典型用法

```
chan rbmk_a                       ← 频道
target rod1 12 64 -3              ← 别名 + 坐标（逗号形式也认）
send setrods!40                   ← 线上：[t][rod1@12,64,-3][-]:"setrods!40"
send setrods!45                   ← 线上：[t][rod1@12,64,-3][setrods!40]:"setrods!45"
target *                          ← 恢复广播，下面这条以裸报文发出
send scram
recv off                          ← 频道太吵时关掉收包记录
```

### 9.6 实现位置

| 文件 | 作用 |
| --- | --- |
| `com/hbm/hashup/ror/RorEnvelope.java` | 封套的拼装/解析/目标匹配（含转义与宽松解析） |
| `com/hbm/hashup/ror/HashUPRorTerminal.java` | 两个 Mixin 之间的对接接口（状态只放一边） |
| `mixin/ror/MixinRBMKTerminal.java` | 挂原版方法：每 tick 转发、读档存档（走 refmap，dev/prod 通吃） |
| `mixin/ror/MixinRBMKTerminalControl.java` | 挂模组方法：`eval` 指令拦截、`getFunctionInfo` 合并、`provideRORValue` |
| `mixin/ror/MixinRadioTorchController.java` | 控制器解包：`getCommand/getParams` 重定向 + 目标匹配 |

> 注：`target` 的目标匹配只认坐标（`*` 或 `x,y,z`）；`名称@x,y,z` 里的名称纯属可读性，
> 因为方块本身没有名字，控制器只按坐标判断。

### 9.7 帮助与界面提示

两套入口，内容一致：

1. **游戏内输入 `?`**（也认 `？`、`/`、`/?`、`help`）：把速查表写进 17 行历史，
   于是**方块表面的 TESR 屏幕**和 OC 的 `getAllHistory()` 都能看到；`? <命令>` 只看一条的细节。
   帮助是**倒着 push** 的——历史索引 0 是最新行，倒着压才读得顺。
2. **GUI 里的常驻面板**：原版这个界面只有 6 行硬编码英文（chan/send/start/stop/clear），
   既没提寻址也没提封套；我们现在整块换成「标题 + 频道/目标/收包状态 + 9 行指令速查 +
   最近 3 条报文 + 输入行 + 底部提示」，文案走 `hbmhashup.terminal.*` 语言键（11 种语言，缺了自动回落 en_US）。

实现上有个坑：原版 `drawScreen` 里带着「终端被拆掉就自动关界面」的分支，所以注入时
**不能无脑取消**——先判断终端是否有效，无效就放行原版；另外终端引用是通过反射读
`GUIScreenRBMKTerminal.lastTerminal` 再转成 `RorTerminalView` 拿到的，避免编译期去解析 HBM TE 的
OpenComputers 继承链（那会让 javac 报「无法访问 SimpleComponent」）。
