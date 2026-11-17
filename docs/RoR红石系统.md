# HBM 的 RoR 红石系统实现

RoR = Redstone over Radio，用"无线频道 + 字符串消息"替代实体红石线。
核心不在方块里，而在一个全局广播总线 `com.hbm.tileentity.network.RTTYSystem`。

## 1. 总线：RTTYSystem

```java
public static ConcurrentHashMap<Tuple.Pair<World, String>, RTTYChannel> broadcast;
public static ConcurrentHashMap<Tuple.Pair<World, String>, Object>    newMessages;

class RTTYChannel { long timeStamp = -1; Object signal; }
```

键是 `(世界, 频道名)`，值是"该频道当前信号 + 时间戳"。

三个 API：

| 方法 | 作用 |
|---|---|
| `broadcast(world, channel, signal)` | 写入待发送队列 `newMessages` |
| `updateBroadcastQueue()` | 每个服务端 tick 把队列提升为 `broadcast`，并打上 `world.getTotalWorldTime()` |
| `listen(world, channel)` | 读取当前频道状态（可能为 null） |

两个设计细节很关键：

**数值信号会在一个 tick 内累加**。多个发送器向同一频道发数字时不是覆盖而是求和
（`first + second`），所以多路红石叠加的语义被保留了。非数字信号则后写覆盖。

**彩蛋频道**：`updateBroadcastQueue()` 里硬编码了频道 `"2012-08-06"`，
用 `NoteBuilder` 按世界时间合成一段旋律广播出去——这是官方的电台。

## 2. 四种"无线电火炬"方块

全部继承 `TileEntityRadioTorchBase`，公共字段：

```java
String channel;          // 频道名
boolean polling;         // true = 每 tick 都发/收，false = 仅变化时
boolean customMap;       // false = 数字模式，true = 自定义字符串表
String[] mapping = new String[16];  // 16 个槽位
```

### Sender（发送器）
读取**背面**方块的间接红石强度；若该方块有 `getComparatorInputOverride`，优先取比较器输出。

```java
int input = world.getIndirectPowerLevelTo(...);
if (b.hasComparatorInputOverride()) input = b.getComparatorInputOverride(...);

String toSend = customMap ? mapping[input] : input + "";
RTTYSystem.broadcast(world, channel, toSend);
```
只在 `input != lastState` 或 `polling` 时发送。

### Receiver（接收器）
监听频道，把消息翻译成 0-15 的红石强度，并 `notifyBlocksOfNeighborChange`：

```java
if (customMap) {              // 精确字符串匹配，命中第几个槽就用几档
    for (int i = 15; i >= 0; i--) if (msg.equals(mapping[i])) { nextState = i; break; }
} else {                      // 数字模式：解析失败按 0，夹到 0..15
    nextState = MathHelper.clamp_int(sig, 0, 15);
}
```
**超时归零**：`chan.timeStamp < lastUpdate - 1 && polling` 时输出被强制为 0，
即"频道静默 = 红石断开"，避免信号残留。

特殊载荷 `"selfdestruct"` 会让接收器自身炸掉（`ExplosionVNT` + 穿甲实体处理器）——防拆机制。

### Reader（读取器）
它不做红石，而是把**相邻机器的内部数值**推上频道：

```java
TileEntity tile = ...;                       // 背面方块
if (tile instanceof IRORValueProvider prov) {
    for (int i = 0; i < 8; i++) {            // 最多 8 组 (频道, 变量名)
        String value = prov.provideRORValue("VAL:" + names[i].toLowerCase());
        if (changed || polling) RTTYSystem.broadcast(world, channels[i], value);
    }
}
```

### Controller（控制器）
反向：它把频道消息转发成**函数调用**给相邻机器。

```java
if (tile instanceof IRORInteractive ror) {
    ror.runRORFunction("FUN:" + IRORInteractive.getCommand(rec),
                                IRORInteractive.getParams(rec));
}
```
同样有 `selfdestruct` 自毁载荷，并且只在"上次没在接收 / 消息变化 / polling"时执行，避免每 tick 重复调用。

### Logic（逻辑仪）与 Programmer（编程器）
- `TileEntityRadioTorchLogic`：16 个槽位带**条件运算符**，`conditions[i]` 取值 0..5，
  对应 `等于 / <= / >= / > / == / !=`，配合 `descending` 决定优先级方向，
  实现"信号 > 50 就输出 15 档"这类阈值判断。
- `RadioTorchProgrammer`：手持/放置的配置方块，打开 GUI 设置频道、映射表、polling、customMap。

## 3. 文本协议

机器与无线电之间传递的是字符串，格式定义在 `api.hbm.redstoneoverradio`：

| 前缀 | 含义 |
|---|---|
| `VAL:<name>` | 查询值（Provider 侧），返回字符串 |
| `FUN:<cmd>` | 调用函数（Interactive 侧） |

参数用 `!` 分隔命令与参数表，参数之间用 `:`：

```
setmode!2:1        → 命令 setmode，参数 ["2", "1"]
```

解析与校验全在接口的静态方法里（`getCommand` / `getParams` / `parseInt(min,max)` /
`parseLong` / `parseBool`），失败抛 `RORFunctionException`，错误文案固定为
`Exception: Null Command` / `Multiple Name Separators` / `Parameter in Invalid Format`。
Controller 侧 `catch (RORFunctionException)` 直接吞掉，所以非法指令只是无效，不会崩服。

## 4. 机器怎么接入

实现两个接口即可，`getFunctionInfo()` 返回的字符串会被编程器 GUI 展示成"可用命令列表"：

```java
public class TileEntityMachineBattery implements IRORInteractive {
    public String[] getFunctionInfo() {
        return new String[]{
            "VAL:fill", "VAL:fillpercent", "VAL:delta",
            "FUN:setmode!mode (0-3)",
            "FUN:setredmode!mode:fallback (0-3)",
            "FUN:setpriority!priority (0-2)"
        };
    }
    public String runRORFunction(String name, String[] params) { ... }   // "FUN:setmode"
    public String provideRORValue(String name) { ... }                   // "VAL:fill"
}
```

目前 HBM 里实现 `IRORValueProvider` 的类有 20+ 个（反应堆、聚变、发射台、管道仪表、
电池、PWR 等），是最容易读懂、也最适合作为 HashUP 扩展点的子系统。

## 5. 对 HashUP 的意义

RoR 是**开放接口 + 字符串协议**，扩展时完全不需要 Mixin：

1. 给自己的 TileEntity 实现 `IRORValueProvider` / `IRORInteractive`；
2. 或在 Reader/Controller 附近放自己的方块读同一批频道；
3. 频道名是纯字符串，可以和 HBM 原生机器的频道共用一套命名规范。

真正需要 Mixin 的只有两处：想改 `RTTYSystem` 的广播语义（比如去掉数值累加），
或者想给已有机器补 `runRORFunction` 分支。

## 6. 卫星的 RoR 指令全集

卫星本身不是方块，RoR 的入口只有一个：**卫星链路方块** `TileEntityMachineSatLink`。
它把"频道里的字符串"翻译成"发给某颗卫星的命令数组"。

### 6.1 链路层（SatLink 暴露的 ROR 接口）

`getFunctionInfo()` 原文：

```java
{"VAL:connected", "VAL:freq", "VAL:rx", "VAL:type",
 "FUN:setfreq!freq", "FUN:tx!payload", "FUN:txrx!return freq:payload"}
```

| 指令 | 参数 | 作用 |
|---|---|---|
| `VAL:connected` | — | 链路是否已连上卫星，返回 `TRUE`/`FALSE` |
| `VAL:freq` | — | 当前频率（0–100000） |
| `VAL:type` | — | 该频率上卫星的类型标识 |
| `VAL:rx` | — | 该卫星上一次命令的回应（`SatelliteBase.tx`） |
| `FUN:setfreq` | `freq` | 设置监听频率，`IRORInteractive.parseInt(freq, 0, 100000)` |
| `FUN:tx` | `payload` | 向该频率的卫星发送命令 |
| `FUN:txrx` | `returnFreq` + `payload` | 发送命令并把卫星回应广播到 `returnFreq` 频道 |

**payload 的分词规则**（`FUN:tx` 的实现）：

```java
String[] cmd = String.join(":", params).split(" ");
sat.onCommand(world, cmd);          // cmd[0] 是命令名，其余是参数
```

也就是说 ROR 层用 `!` 分隔函数名与参数、`:` 分隔 ROR 参数，但**卫星命令内部用空格分词**。
实际写法举例：

```
FUN:tx!settarget 1200 -340         → cmd = [settarget, 1200, -340]
FUN:tx!survey                      → cmd = [survey]
FUN:txrx!my_channel:count          → 发送 count，并把结果广播到 my_channel
```

`tx` 与 `txrx` 都会在世界里触发一次 `RadioRayScan` 事件（"RADIO_WAVES"，半径 300），
也就是发卫星命令本身是会被探测到的。

### 6.2 所有卫星通用指令（`SatelliteBase.onCommandTarget`）

| 命令 | 参数 | 作用 |
|---|---|---|
| `settarget` | `x z` 或 `x <任意> z` | 设置目标点（4 个参数时取第 2、4 个） |
| `gettarget` | — | 返回 `"x;z"` |
| `gettargetx` | — | 返回目标的 x |
| `gettargetz` | — | 返回目标的 z |

坐标解析用 `IRORInteractive.parseInt`，非法值抛 `RORFunctionException` 并被吞掉，命令静默失效。

### 6.3 各卫星专属指令

| 卫星（`VAL:type`） | 命令 | 说明 |
|---|---|---|
| **DeathRay**<br>`ORBITAL_FUN_PLATFORM_:)` | `fire` | 对目标点开火（`deathBlast`） |
| | `canfire` | 冷却是否结束，`tx` 返回 `TRUE`/`FALSE` |
| **PrecisionLaser**<br>`ORBITAL_TATOO_REMOVER` | `fire` | 开火 |
| | `canfire` | 冷却状态 |
| | `setentitytarget` | 以实体为目标 |
| **Horizons**<br>`PAYLOAD_UNKNOWN` | `fire` | 触发地平线打击 |
| | `settarget` | 覆写基类目标设置 |
| **Detector**<br>`UWB_EMISSION_DETECTOR` | `survey` | 扫描辐射爆发（限定当前维度） |
| | `count` | 爆发数量 |
| | `gettype <i>` | 第 i 个爆发的强度等级 |
| | `getposition <i>` | 第 i 个爆发坐标，`"x;z"` |
| **Mapper**<br>`NOT_A_SPY_SATELLITE_:)` | `targetloaded` | 目标区块是否已加载，`TRUE`/`FALSE` |
| | `getsmog` | 目标点烟尘污染值（向上取整） |
| | `spotplayers` | 半径 250 格内暴露在地表的玩家名，`;` 连接，无则 `NONE` |
| | `findplayer <name>` | 在同样范围内查找指定玩家 |
| **Radar**<br>`LEO_RADAR` | `survey` | 以目标点为圆心、半径 1000 格扫描实体 |
| | `filter <类名片段>` | 按实体类名小写包含关系过滤 |
| | `count` | 过滤后数量 |
| | `gettargetid <i>` | 第 i 个结果的实体 ID |
| | `getname <i>` | 第 i 个结果的名称 |
| | `getposition <i>` | 第 i 个结果的坐标 |
| **RayScan**<br>`NB_RAY_SCANNER` | `survey` | 射线扫描 |
| | `count` | 结果数量 |
| | `getinfo <i>` | 第 i 条结果信息 |
| | `getposition <i>` | 第 i 条结果坐标 |
| **Relay**<br>`DIMENSIONAL_RELAY` | `relay <dim> <channel> <消息...>` | 跨维度中继：把剩余参数以空格拼回字符串，广播到目标维度的频道 |

### 6.4 没有 RoR 指令的卫星

`SatelliteMiner`（`ASTEROID_MINER`）、`SatelliteLunarMiner`（`LUNAR_MINER`）、
`SatelliteScanner`（`DEPTH_SCANNER`）、`SatelliteScience`（`SCIENCE_PROBE`）、
`SatelliteResonator`（`XEN_RELAY`）都没有覆写 `onCommandImpl`，继承的是空实现，
所以**对它们发任何命令都无效**——它们靠 cargo / 自动作业运行。

### 6.5 一个完整例子

用接收器把命令送出去，用另一个频道收回应：

```
1) Controller 监听频道 cmd_ch，背后放 SatLink
2) 某处向 cmd_ch 广播字符串 "setfreq!88"
   → SatLink.runRORFunction("FUN:setfreq", ["88"])
3) 向 cmd_ch 广播 "tx!survey"
   → 卫星执行 survey
4) 再广播 "txrx!radar_out:count"
   → 卫星返回数量，结果被广播到 radar_out 频道
5) Reader/Receiver 从 radar_out 读到数字
```

注意 ROR 参数里不能出现空格以外的分隔冲突：命令与参数之间用空格，ROR 的 `:` 只用于 `txrx` 的频道分隔。
