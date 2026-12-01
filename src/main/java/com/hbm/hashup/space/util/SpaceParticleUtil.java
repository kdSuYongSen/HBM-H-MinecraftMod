// 手工编写（非反编译产物）：Space 往 ParticleUtil 里新增的粒子方法。
// 主分支的 ParticleUtil 没有 spawnFlare，方法体照抄上游。
package com.hbm.hashup.space.util;

import com.hbm.main.MainRegistry;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.packet.toclient.AuxParticlePacketNT;

import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public final class SpaceParticleUtil {

    private SpaceParticleUtil() {}

    /** 对应上游 {@code ParticleUtil.spawnDustFlame}（沙尘暴粒子）。 */
    public static void spawnDustFlame(World world, double x, double y, double z, double mX, double mY, double mZ) {
        NBTTagCompound data = new NBTTagCompound();
        data.setString("type", "duststorm");
        data.setDouble("mX", mX);
        data.setDouble("mY", mY);
        data.setDouble("mZ", mZ);
        data.setFloat("scale", 4.0F);
        if (world.isRemote) {
            data.setDouble("posX", x);
            data.setDouble("posY", y);
            data.setDouble("posZ", z);
            MainRegistry.proxy.effectNT(data);
        } else {
            PacketThreading.createAllAroundThreadedPacket(
                new AuxParticlePacketNT(data, x, y, z), new TargetPoint(world.provider.dimensionId, x, y, z, 150.0));
        }
    }

    /** 对应上游 {@code ParticleUtil.spawnFlare}。 */
    public static void spawnFlare(World world, double x, double y, double z, double mX, double mY, double mZ, float scale) {
        NBTTagCompound data = new NBTTagCompound();
        data.setString("type", "flare");
        data.setDouble("mX", mX);
        data.setDouble("mY", mY);
        data.setDouble("mZ", mZ);
        data.setFloat("scale", scale);
        if (world.isRemote) {
            data.setDouble("posX", x);
            data.setDouble("posY", y);
            data.setDouble("posZ", z);
            MainRegistry.proxy.effectNT(data);
        } else {
            PacketThreading.createAllAroundThreadedPacket(
                new AuxParticlePacketNT(data, x, y, z), new TargetPoint(world.provider.dimensionId, x, y, z, 150.0));
        }
    }
}
