package com.hbm.hashup.satellite;

import net.minecraft.nbt.NBTTagCompound;

/**
 * 卫星遥测的客户端缓存（普通类，服务端也会加载，所以不能引用任何客户端类型）。
 *
 * <p>
 * 面板打开时向服务端要一次数据：{@code SatQueryPacket} → 服务端 {@link SatDataCollector} 采集 →
 * {@code SatDataPacket} 回包写进这里 → GUI 每个 tick 读。用时间戳做节流，避免每帧都发请求。
 * </p>
 */
public final class SatDataCache {

    private static NBTTagCompound data;
    private static int freq = -1;
    private static long stamp;

    private SatDataCache() {}

    public static void put(int freq, NBTTagCompound tag) {
        SatDataCache.freq = freq;
        SatDataCache.data = tag;
        SatDataCache.stamp = System.currentTimeMillis();
    }

    public static NBTTagCompound get(int freq) {
        return SatDataCache.freq == freq ? SatDataCache.data : null;
    }

    public static long stamp() {
        return stamp;
    }

    public static void clear() {
        data = null;
        freq = -1;
        stamp = 0L;
    }
}
