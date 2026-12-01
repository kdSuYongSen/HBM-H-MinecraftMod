// 手工编写（非反编译产物）：Space 内容的网络通道。
//
// 上游用的是 HBM 本体的 PacketDispatcher.wrapper，但那个 wrapper 的 discriminator
// 已被 HBM 自己占满，不能安全插入新包。这里按 SatNetwork 的既有做法单开一个通道。
package com.hbm.hashup.space.net;

import com.hbm.hashup.space.packet.TransporterLinkerPacket;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public final class SpaceNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("hbmhashupspace");

    private static boolean initialized;

    private SpaceNetwork() {}

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        CHANNEL.registerMessage(TransporterLinkerPacket.Handler.class, TransporterLinkerPacket.class, 0, Side.CLIENT);
    }
}
