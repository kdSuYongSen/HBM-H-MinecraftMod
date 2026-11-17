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
