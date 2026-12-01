package com.hbm.hashup.reactor;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import api.hbm.redstoneoverradio.IRORInteractive;
import net.minecraft.nbt.NBTTagCompound;

/**
 * 统一的反应堆指令状态：让所有反应堆（旧版 + HBM 本体）使用同一套 5 条 FUN 指令。
 *
 * <p>指令：{@code setmeltdown} / {@code setthreshold} / {@code setconduction} /
 * {@code setfuelrate} / {@code scram}；可读值：{@code threshold} / {@code conduction} /
 * {@code fuelrate} / {@code meltdown}（热量等原生值由各反应堆自己返回）。</p>
 */
public class ReactorCommandState {

    /** 是否允许融毁。 */
    public boolean meltdownEnabled = true;
    /** 融毁阈值；-1 表示使用反应堆原生阈值。 */
    public int threshold = -1;
    /** 热传导 0–100。 */
    public int conduction = 50;
    /** 燃料消耗速率 0–200。 */
    public int fuelRate = 100;

    private static final String[] FUN = new String[] {
        "FUN:setmeltdown!0:1",
        "FUN:setthreshold!0:100000",
        "FUN:setconduction!0:100",
        "FUN:setfuelrate!0:200",
        "FUN:scram" };

    private static final String[] VALS = new String[] { "VAL:threshold", "VAL:conduction", "VAL:fuelrate",
        "VAL:meltdown" };

    /** 把统一的 FUN / VAL 合并进原生的指令表，保持原有条目不变。 */
    public String[] merge(String[] base) {
        Set<String> set = new LinkedHashSet<String>();
        if (base != null) {
            for (String s : base) {
                set.add(s);
            }
        }
        for (String s : VALS) {
            set.add(s);
        }
        for (String s : FUN) {
            set.add(s);
        }
        return set.toArray(new String[0]);
    }

    /** 读取统一的可读值；不是本层的名字返回 null。 */
    public String value(String name) {
        if ("VAL:threshold".equals(name)) {
            return threshold < 0 ? "native" : String.valueOf(threshold);
        }
        if ("VAL:conduction".equals(name)) {
            return String.valueOf(conduction);
        }
        if ("VAL:fuelrate".equals(name)) {
            return String.valueOf(fuelRate);
        }
        if ("VAL:meltdown".equals(name)) {
            return meltdownEnabled ? "1" : "0";
        }
        return null;
    }

    /**
     * 处理统一指令；返回 null 表示不是本层的指令，调用方应继续走原生逻辑。
     *
     * @param scram 紧急停堆动作（由各反应堆提供：清空热量/燃料）
     */
    public String handle(String name, String[] params, Runnable scram) {
        try {
            if ("FUN:setmeltdown".equals(name) && params.length > 0) {
                meltdownEnabled = IRORInteractive.parseInt(params[0], 0, 1) == 1;
                return "OK meltdown=" + (meltdownEnabled ? 1 : 0);
            }
            if ("FUN:setthreshold".equals(name) && params.length > 0) {
                threshold = IRORInteractive.parseInt(params[0], 0, 100000);
                return "OK threshold=" + threshold;
            }
            if ("FUN:setconduction".equals(name) && params.length > 0) {
                conduction = IRORInteractive.parseInt(params[0], 0, 100);
                return "OK conduction=" + conduction;
            }
            if ("FUN:setfuelrate".equals(name) && params.length > 0) {
                fuelRate = IRORInteractive.parseInt(params[0], 0, 200);
                return "OK fuelrate=" + fuelRate;
            }
            if ("FUN:scram".equals(name)) {
                scram.run();
                return "OK scram";
            }
        } catch (Throwable t) {
            return "Exception: " + t.getMessage();
        }
        return null;
    }

    /** 每 tick 的额外散热系数：conduction=50 时约 1%/tick。 */
    public double coolingFactor() {
        return Math.max(0.0D, 1.0D - conduction * 0.0002D);
    }

    /** 燃料速率倍数。 */
    public double rateFactor() {
        return fuelRate / 100.0D;
    }

    public void read(NBTTagCompound nbt) {
        meltdownEnabled = !nbt.hasKey("hashupRorMeltdown") || nbt.getBoolean("hashupRorMeltdown");
        threshold = nbt.hasKey("hashupRorThreshold") ? nbt.getInteger("hashupRorThreshold") : -1;
        conduction = nbt.hasKey("hashupRorConduction") ? nbt.getInteger("hashupRorConduction") : 50;
        fuelRate = nbt.hasKey("hashupRorFuelRate") ? nbt.getInteger("hashupRorFuelRate") : 100;
    }

    public void write(NBTTagCompound nbt) {
        nbt.setBoolean("hashupRorMeltdown", meltdownEnabled);
        nbt.setInteger("hashupRorThreshold", threshold);
        nbt.setInteger("hashupRorConduction", conduction);
        nbt.setInteger("hashupRorFuelRate", fuelRate);
    }

    /** 调试/手册用：列出本层指令。 */
    public static List<String> functionList() {
        List<String> list = new ArrayList<String>();
        for (String s : FUN) {
            list.add(s);
        }
        return list;
    }
}
