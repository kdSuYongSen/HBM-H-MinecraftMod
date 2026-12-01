package com.hbm.hashup.mixin.ror;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.hashup.ror.HashUPRorTerminal;
import com.hbm.hashup.ror.RorEnvelope;
import com.hbm.hashup.ror.RorTerminalView;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKTerminal;
import com.hbm.tileentity.network.RTTYSystem;

import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.util.BufferUtil;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * 指令控制台（{@code rbmk_terminal}）的 RoR 双向收发逻辑。
 *
 * <p>
 * 目标：让控制台不只是一个「广播一串字」的打字机，而是能<b>寻址</b>地发指令、并能<b>接收</b>
 * 频道上的回报，收发记录统一成 {@code [时间][目标机器][上一条指令]:"内容"} 的格式。
 * </p>
 *
 * <p>
 * 三种发送方式：
 * </p>
 * <ul>
 *   <li>{@code send <载荷>} / {@code start <载荷>}：目标为 {@code *} 时发<b>裸报文</b>（和原版完全一致，
 *       任何设备都认）；设了具体目标时发<b>封套报文</b>，由本模组的无线电红石控制器解包后再派发。</li>
 *   <li>{@code target <x,y,z>} / {@code target <名称> <x,y,z>} / {@code target <名称>} / {@code target *}：
 *       设定当前目标，{@code target} 单独一个词=清空（恢复 {@code *}）。</li>
 *   <li>直接把一整行 {@code [时间][目标][上一条]:"内容"} 粘进控制台：按报文里的目标/上下文发送内容。</li>
 * </ul>
 *
 * <p>
 * 接收侧每 tick 监听自己的频道，收到新信号就按同一格式压进历史：封套原样显示（发给本机的
 * 加 {@code >>} 前缀），裸报文则以 {@code [时间][?][上一条]:"内容"} 的形式补全。
 * 控制台只做记录与展示，不转译也不中继——真正的执行者是贴在方块上的无线电红石控制器。
 * </p>
 */
@Mixin(value = TileEntityRBMKTerminal.class, remap = false)
public abstract class MixinRBMKTerminalControl implements HashUPRorTerminal, IRORValueProvider, RorTerminalView {

    @Shadow
    public String channel;
    @Shadow
    public String repeatCmd;
    @Shadow
    public boolean ocMode;
    @Shadow
    public String[] history;
    @Shadow
    public abstract void eval(String cmd);
    @Shadow
    public abstract void push(String msg);

    private static final Pattern COORDS = Pattern.compile("^-?\\d+\\s*,\\s*-?\\d+\\s*,\\s*-?\\d+$");

    /** 当前目标：{@code *}、{@code x,y,z} 或 {@code 名称@x,y,z}。 */
    @Unique
    private String hashup$rorTarget = RorEnvelope.WILDCARD;
    /** 给当前目标发过的上一条载荷。 */
    @Unique
    private String hashup$rorPrev = "-";
    /** 最近一条收到的原始报文（给 VAL:last 用）。 */
    @Unique
    private String hashup$rorLast = "";
    /** 上一次处理过的频道信号，用来去重。 */
    @Unique
    private String hashup$rorSeen = "";
    /** 自己最后一次广播出去的文本，避免把自己的发送又当成收到。 */
    @Unique
    private String hashup$rorSent = "";
    /** 是否把频道上的流量记进历史。 */
    @Unique
    private boolean hashup$rorRecv = true;
    /** {@code target <名称>} 用到的别名表。 */
    @Unique
    private Map<String, String> hashup$rorAliases = new HashMap<String, String>();

    /** tick 时缓存的世界（{@code eval} 在包处理里跑，拿不到 worldObj）。 */
    @Unique
    private World hashup$rorWorld;

    // ------------------------------------------------------------------ tick / 收包

    @Override
    public void hashup$rorTick(World world, int x, int y, int z) {
        this.hashup$rorWorld = world;
        // OC 模式下终端的显示交给 OC 程序打理，我们不再往里塞行、也不再执行本地命令
        if (world == null || world.isRemote || this.ocMode || !this.hashup$rorRecv) {
            return;
        }

        String channel = this.channel;
        if (channel == null || channel.isEmpty()) {
            return;
        }

        RTTYSystem.RTTYChannel chan = RTTYSystem.listen(world, channel);
        if (chan == null || chan.timeStamp < world.getTotalWorldTime() - 1L || chan.timeStamp == -1L) {
            return;
        }
        if (!(chan.signal instanceof String)) {
            return;
        }

        String rec = (String) chan.signal;
        if (rec.isEmpty() || rec.equals(this.hashup$rorSeen)) {
            return;
        }
        this.hashup$rorSeen = rec;
        if (rec.equals(this.hashup$rorSent)) {
            // 自己刚广播的那条，不算收包
            return;
        }

        this.hashup$rorLast = rec;
        RorEnvelope envelope = RorEnvelope.tryParse(rec);
        long now = world.getTotalWorldTime();

        if (envelope != null) {
            boolean mine = envelope.matches(x, y, z);
            hashup$log((mine ? ">> " : "   ") + envelope.display());
            this.hashup$rorPrev = envelope.content;
        } else {
            hashup$log("   [" + now + "][?][" + this.hashup$rorPrev + "]:\"" + rec + "\"");
            this.hashup$rorPrev = rec;
        }
    }

    // ------------------------------------------------------------------ 指令拦截

    @Inject(method = "eval", at = @At("HEAD"), cancellable = true, require = 0)
    private void hashup$eval(String cmd, CallbackInfo ci) {
        if (cmd == null) {
            return;
        }
        if (this.ocMode) {
            return; // OC 模式下原版只把文本写进历史，不解析命令，保持一致
        }
        String text = cmd.trim();
        if (text.isEmpty()) {
            return; // 原版会压一行空行，保持不动
        }

        // 0) 帮助：? / ？ / / / help，可带一个命令名看细节
        String helpArg = hashup$helpArg(text);
        if (helpArg != null) {
            hashup$printHelp(helpArg);
            ci.cancel();
            return;
        }

        // 也接受斜杠前缀（/send ... 之类），方便习惯聊天命令的手感
        if (text.startsWith("/") && text.length() > 1) {
            text = text.substring(1)
                .trim();
            if (text.isEmpty()) {
                return;
            }
        }

        // 1) 直接粘一整条报文
        RorEnvelope envelope = RorEnvelope.tryParse(text);
        if (envelope != null) {
            String target = envelope.target == null || envelope.target.trim().isEmpty() ? RorEnvelope.WILDCARD
                : envelope.target.trim();
            String wire = RorEnvelope.WILDCARD.equals(target) ? envelope.content
                : RorEnvelope.format(envelope.time < 0L ? hashup$now() : envelope.time, target, envelope.prev,
                    envelope.content);
            hashup$dispatch(target, envelope.content, wire);
            ci.cancel();
            return;
        }

        // 2) 目标设定
        if (text.equals("target") || text.startsWith("target ")) {
            hashup$cmdTarget(text);
            ci.cancel();
            return;
        }

        // 3) 收包开关
        if (text.equals("recv") || text.startsWith("recv ")) {
            hashup$cmdRecv(text);
            ci.cancel();
            return;
        }

        // 4) 发送：包一层封套（目标是 * 时保持裸报文）
        boolean repeat = text.equals("start") || text.startsWith("start ");
        boolean send = text.equals("send") || text.startsWith("send ");
        if (!repeat && !send) {
            return;
        }

        String payload = text.substring(repeat ? 5 : 4)
            .trim();
        if (payload.isEmpty()) {
            hashup$log(repeat ? "Nothing to repeat" : "Nothing to send");
            ci.cancel();
            return;
        }

        if (repeat) {
            String wire = hashup$wire(payload);
            String target = hashup$targetField();
            String display = RorEnvelope.tryParse(wire) != null ? wire
                : RorEnvelope.format(hashup$now(), target, this.hashup$rorPrev, payload);
            this.repeatCmd = wire;
            this.hashup$rorSent = wire;
            this.hashup$rorPrev = payload;
            hashup$log("Repeating on " + hashup$channelName() + ": " + display);
        } else {
            hashup$dispatch(hashup$targetField(), payload, hashup$wire(payload));
        }
        ci.cancel();
    }

    // ------------------------------------------------------------------ 值接口

    @Inject(method = "getFunctionInfo", at = @At("RETURN"), cancellable = true, require = 0)
    private void hashup$info(CallbackInfoReturnable<String[]> cir) {
        Set<String> set = new LinkedHashSet<String>();
        String[] base = cir.getReturnValue();
        if (base != null) {
            for (String s : base) {
                set.add(s);
            }
        }
        set.add("VAL:channel");
        set.add("VAL:target");
        set.add("VAL:prev");
        set.add("VAL:last");
        set.add("VAL:recv");
        cir.setReturnValue(set.toArray(new String[0]));
    }

    @Override
    public String provideRORValue(String name) {
        String key = name == null ? "" : name.toLowerCase(Locale.US);
        if ("val:channel".equals(key)) {
            return this.channel == null ? "" : this.channel;
        }
        if ("val:target".equals(key)) {
            return this.hashup$rorTarget;
        }
        if ("val:prev".equals(key)) {
            return this.hashup$rorPrev;
        }
        if ("val:last".equals(key)) {
            return this.hashup$rorLast;
        }
        if ("val:recv".equals(key)) {
            return this.hashup$rorRecv ? "1" : "0";
        }
        return null;
    }

    // ------------------------------------------------------------------ NBT

    @Override
    public void hashup$rorReadFromNBT(NBTTagCompound nbt) {
        this.hashup$rorTarget = nbt.hasKey("hashupRorTarget") ? nbt.getString("hashupRorTarget") : RorEnvelope.WILDCARD;
        this.hashup$rorPrev = nbt.hasKey("hashupRorPrev") ? nbt.getString("hashupRorPrev") : "-";
        this.hashup$rorLast = nbt.hasKey("hashupRorLast") ? nbt.getString("hashupRorLast") : "";
        this.hashup$rorRecv = !nbt.hasKey("hashupRorRecv") || nbt.getBoolean("hashupRorRecv");
        if (this.hashup$rorTarget == null || this.hashup$rorTarget.trim().isEmpty()) {
            this.hashup$rorTarget = RorEnvelope.WILDCARD;
        }

        this.hashup$rorAliases.clear();
        String encoded = nbt.hasKey("hashupRorAliases") ? nbt.getString("hashupRorAliases") : "";
        // 编码：名称=值;名称=值（值里只有数字、逗号、@，不含 ; 和 =）
        for (String pair : encoded.split(";")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                this.hashup$rorAliases.put(pair.substring(0, eq), pair.substring(eq + 1));
            }
        }
    }

    @Override
    public void hashup$rorWriteToNBT(NBTTagCompound nbt) {
        nbt.setString("hashupRorTarget", this.hashup$rorTarget);
        nbt.setString("hashupRorPrev", this.hashup$rorPrev);
        nbt.setString("hashupRorLast", this.hashup$rorLast);
        nbt.setBoolean("hashupRorRecv", this.hashup$rorRecv);

        StringBuilder encoded = new StringBuilder();
        for (Map.Entry<String, String> entry : this.hashup$rorAliases.entrySet()) {
            if (encoded.length() > 0) {
                encoded.append(';');
            }
            encoded.append(entry.getKey())
                .append('=')
                .append(entry.getValue());
        }
        nbt.setString("hashupRorAliases", encoded.toString());
    }

    // ------------------------------------------------------------------ 内部

    @Unique
    private long hashup$now() {
        return this.hashup$rorWorld == null ? 0L : this.hashup$rorWorld.getTotalWorldTime();
    }

    @Unique
    private String hashup$channelName() {
        String channel = this.channel;
        return channel == null || channel.isEmpty() ? "<none>" : channel;
    }

    @Unique
    private String hashup$targetField() {
        String target = this.hashup$rorTarget;
        return target == null || target.trim().isEmpty() ? RorEnvelope.WILDCARD : target.trim();
    }

    /** 目标为 {@code *} 时保持裸报文（兼容所有设备），否则包成封套。 */
    @Unique
    private String hashup$wire(String payload) {
        String target = hashup$targetField();
        if (RorEnvelope.WILDCARD.equals(target)) {
            return payload;
        }
        return RorEnvelope.format(hashup$now(), target, this.hashup$rorPrev, payload);
    }

    /** 真正广播并记账；{@code wire} 是线上文本，{@code payload} 是载荷。 */
    @Unique
    private void hashup$dispatch(String target, String payload, String wire) {
        String channel = this.channel;
        if (channel == null || channel.isEmpty()) {
            hashup$log("Cannot send - no channel set");
            return;
        }
        if (this.hashup$rorWorld == null) {
            hashup$log("Cannot send - not initialised");
            return;
        }

        // 线上文本可能是裸报文（目标是 * 时，兼容所有设备），但日志一律按封套显示
        String display = RorEnvelope.tryParse(wire) != null ? wire
            : RorEnvelope.format(hashup$now(), target, this.hashup$rorPrev, payload);

        RTTYSystem.broadcast(this.hashup$rorWorld, channel, wire);
        this.hashup$rorSent = wire;
        this.hashup$rorPrev = payload;
        hashup$log(display);
    }

    @Unique
    private void hashup$log(String line) {
        this.push(line);
        ((TileEntityLoadedBase) (Object) this).markChanged();
    }

    @Unique
    private void hashup$cmdRecv(String text) {
        String arg = text.length() > 4 ? text.substring(4)
            .trim()
            .toLowerCase(Locale.US) : "";
        if (arg.isEmpty()) {
            hashup$log("Receive log is " + (this.hashup$rorRecv ? "on" : "off"));
            return;
        }
        if ("on".equals(arg) || "1".equals(arg)) {
            this.hashup$rorRecv = true;
            hashup$log("Receive log on");
        } else if ("off".equals(arg) || "0".equals(arg)) {
            this.hashup$rorRecv = false;
            hashup$log("Receive log off");
        } else {
            hashup$log("Usage: recv on|off");
        }
    }

    /**
     * {@code target} / {@code target *} / {@code target x,y,z} / {@code target x y z} /
     * {@code target 名称 x,y,z} / {@code target 名称 x y z} / {@code target 名称}。
     */
    @Unique
    private void hashup$cmdTarget(String text) {
        String arg = text.length() > 6 ? text.substring(6)
            .trim() : "";
        if (arg.isEmpty() || RorEnvelope.WILDCARD.equals(arg)) {
            this.hashup$rorTarget = RorEnvelope.WILDCARD;
            hashup$log("Target: * (broadcast)");
            return;
        }
        if (COORDS.matcher(arg).matches()) {
            this.hashup$rorTarget = arg.replaceAll("\\s+", "");
            hashup$log("Target: " + this.hashup$rorTarget);
            return;
        }

        String[] tokens = arg.split("\\s+");
        if (tokens.length == 3 && hashup$allInt(tokens, 0)) {
            this.hashup$rorTarget = tokens[0] + "," + tokens[1] + "," + tokens[2];
            hashup$log("Target: " + this.hashup$rorTarget);
            return;
        }
        if (tokens.length == 4 && hashup$allInt(tokens, 1)) {
            hashup$setLabelTarget(tokens[0], tokens[1] + "," + tokens[2] + "," + tokens[3]);
            return;
        }
        if (tokens.length == 2 && COORDS.matcher(tokens[1]).matches()) {
            hashup$setLabelTarget(tokens[0], tokens[1].replaceAll("\\s+", ""));
            return;
        }

        String alias = this.hashup$rorAliases.get(arg.toLowerCase(Locale.US));
        if (alias != null) {
            this.hashup$rorTarget = alias;
            hashup$log("Target: " + alias);
            return;
        }
        hashup$log("Unknown target: " + arg);
    }

    @Unique
    private void hashup$setLabelTarget(String label, String coords) {
        if (!COORDS.matcher(coords).matches()) {
            hashup$log("Unknown target: " + label + " " + coords);
            return;
        }
        String value = RorEnvelope.target(label, hashup$parseCoord(coords, 0), hashup$parseCoord(coords, 1),
            hashup$parseCoord(coords, 2));
        this.hashup$rorTarget = value;
        this.hashup$rorAliases.put(label.toLowerCase(Locale.US), value);
        hashup$log("Target: " + value);
    }

    @Unique
    private boolean hashup$allInt(String[] tokens, int from) {
        for (int i = from; i < tokens.length; i++) {
            try {
                Integer.parseInt(tokens[i]);
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }

    @Unique
    private int hashup$parseCoord(String coords, int index) {
        String[] parts = coords.split(",");
        try {
            return Integer.parseInt(parts[index].trim());
        } catch (Exception e) {
            return 0;
        }
    }

    // ------------------------------------------------------------------ 帮助

    @Unique
    private static final String[] HELP_ALL = { "== HASHUP ROR TERMINAL ==", "chan <ch>                       - set channel",
        "target <x,y,z>                  - address block", "target <name> <x,y,z>           - address + alias",
        "target <name> | target *        - recall / broadcast", "send <cmd> | start <cmd> | stop - send / repeat",
        "recv on|off | clear             - log toggle / clear", "? <cmd>                         - detail for one cmd",
        "wire [time][target][prev]:\"msg\"" };

    /** 命中帮助命令时返回其参数（可能是空串），否则返回 {@code null}。 */
    @Unique
    private static String hashup$helpArg(String text) {
        String[] heads = { "?", "？", "/", "help", "/?" };
        for (String head : heads) {
            if (text.equals(head)) {
                return "";
            }
            if (text.startsWith(head) && text.length() > head.length()
                && Character.isWhitespace(text.charAt(head.length()))) {
                return text.substring(head.length())
                    .trim();
            }
        }
        return null;
    }

    /** 帮助会写进历史（索引 0 最新），所以倒着 push，读起来才是正序。 */
    @Unique
    private void hashup$printHelp(String arg) {
        String[] lines = arg == null || arg.isEmpty() ? HELP_ALL : hashup$helpDetail(arg);
        for (int i = lines.length - 1; i >= 0; i--) {
            this.push(lines[i]);
        }
        ((TileEntityLoadedBase) (Object) this).markChanged();
    }

    @Unique
    private String[] hashup$helpDetail(String arg) {
        String key = arg.toLowerCase(Locale.US);
        if ("chan".equals(key) || "channel".equals(key)) {
            return new String[] { "chan <name>   - set channel (string, not a number)",
                "chan          - clear channel", "same name = same bus, case sensitive" };
        }
        if ("target".equals(key) || "to".equals(key)) {
            return new String[] { "target x,y,z        - address one block", "target <name> x,y,z - address + remember alias",
                "target <name>       - reuse alias", "target | target *   - back to broadcast" };
        }
        if ("send".equals(key)) {
            return new String[] { "send <cmd>  - broadcast once", "target * : raw 'name!params' (works with everything)",
                "addressed : wrapped as [t][target][prev]:\"cmd\"" };
        }
        if ("start".equals(key) || "stop".equals(key)) {
            return new String[] { "start <cmd> - repeat every tick (keeps rods in place)",
                "stop        - stop repeating", "repeats the same wire text, timestamp frozen" };
        }
        if ("recv".equals(key)) {
            return new String[] { "recv on|off - log traffic heard on the channel", "recv        - show current state",
                "own sends are filtered out" };
        }
        if ("clear".equals(key)) {
            return new String[] { "clear - wipe the 17 line log (block screen too)" };
        }
        if ("wire".equals(key) || "format".equals(key)) {
            return new String[] { "[time][target][prev]:\"content\"", "time  - sender world time", "target- * / x,y,z / name@x,y,z",
                "prev  - previous payload to that target", "content - real RoR payload" };
        }
        return new String[] { "Unknown command: " + arg, "type ? for the full list" };
    }

    // ------------------------------------------------------------------ 客户端视图

    @Override
    public String[] hashup$viewHistory() {
        return this.history;
    }

    @Override
    public String hashup$viewChannel() {
        return this.channel == null ? "" : this.channel;
    }

    @Override
    public String hashup$viewTarget() {
        return hashup$targetField();
    }

    @Override
    public String hashup$viewPrev() {
        return this.hashup$rorPrev;
    }

    @Override
    public boolean hashup$viewRecv() {
        return this.hashup$rorRecv;
    }

    @Override
    public int hashup$viewX() {
        return ((TileEntity) (Object) this).xCoord;
    }

    @Override
    public int hashup$viewY() {
        return ((TileEntity) (Object) this).yCoord;
    }

    @Override
    public int hashup$viewZ() {
        return ((TileEntity) (Object) this).zCoord;
    }

    // ------------------------------------------------------------------ 客户端同步

    @Inject(method = "serialize", at = @At("TAIL"), require = 0)
    private void hashup$pack(ByteBuf buf, CallbackInfo ci) {
        BufferUtil.writeString(buf, hashup$targetField());
        BufferUtil.writeString(buf, this.hashup$rorPrev);
        buf.writeBoolean(this.hashup$rorRecv);
    }

    @Inject(method = "deserialize", at = @At("TAIL"), require = 0)
    private void hashup$unpack(ByteBuf buf, CallbackInfo ci) {
        this.hashup$rorTarget = BufferUtil.readString(buf);
        this.hashup$rorPrev = BufferUtil.readString(buf);
        this.hashup$rorRecv = buf.readBoolean();
        if (this.hashup$rorTarget == null || this.hashup$rorTarget.trim().isEmpty()) {
            this.hashup$rorTarget = RorEnvelope.WILDCARD;
        }
    }
}
