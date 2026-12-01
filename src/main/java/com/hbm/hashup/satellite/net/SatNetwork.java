package com.hbm.hashup.satellite.net;

import com.hbm.hashup.HashUP;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/**
 * 卫星面板专用的网络通道。
 *
 * <p>
 * 不复用 HBM 的 {@code PacketDispatcher}：它的包 id 是写死的，加进去容易和上游更新撞号；
 * 自己开一个 {@code SimpleNetworkWrapper} 更干净，也方便以后加别的查询。
 * </p>
 */
public final class SatNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("hbmhashupsat");

    private static boolean initialised;

    private SatNetwork() {}

    public static void init() {
        if (initialised) {
            return;
        }
        initialised = true;
        CHANNEL.registerMessage(SatQueryPacket.Handler.class, SatQueryPacket.class, 0, Side.SERVER);
        CHANNEL.registerMessage(SatDataPacket.Handler.class, SatDataPacket.class, 1, Side.CLIENT);
        HashUP.LOG.info("[sat] satellite data channel registered");
    }
}
