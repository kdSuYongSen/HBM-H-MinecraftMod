// 手工编写（非反编译产物）：能量网络的订阅兼容层。
//
// Space 在 api.hbm.energymk2.IEnergyReceiverMK2 里加了 trySubscribe 系列 default 方法，
// 主分支没有。该接口是 HBM 本体的，不能改，所以把方法体搬到这里做成静态工具。
package com.hbm.hashup.space.api;

import api.hbm.energymk2.IEnergyConductorMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.energymk2.Nodespace;
import api.hbm.tile.ILoadedTile;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public final class SpaceEnergyCompat {

    private SpaceEnergyCompat() {}

    /** 对应上游 {@code IEnergyReceiverMK2.trySubscribe(World,int,int,int,ForgeDirection)}。 */
    public static void trySubscribe(net.minecraft.tileentity.TileEntity receiver, World world, int x, int y, int z, ForgeDirection dir) {
        if (!(receiver instanceof IEnergyReceiverMK2)) {
            return;
        }
        TileEntity te = ILoadedTile.TileAccessCache.getTileOrCache(world, x, y, z);
        if (te instanceof IEnergyConductorMK2) {
            IEnergyConductorMK2 con = (IEnergyConductorMK2) te;
            if (!con.canConnect(dir.getOpposite())) {
                return;
            }
            Nodespace.PowerNode node = Nodespace.getNode(world, x, y, z);
            if (node != null && node.net != null) {
                node.net.addReceiver((IEnergyReceiverMK2) receiver);
            }
        }
    }

    /** 对应上游 {@code IEnergyReceiverMK2.trySubscribe(World, DirPos)}。 */
    public static void trySubscribe(net.minecraft.tileentity.TileEntity receiver, World world, com.hbm.util.fauxpointtwelve.DirPos pos) {
        trySubscribe(receiver, world, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
    }

    /** 对应上游 {@code IEnergyProviderMK2.tryProvide(World,int,int,int,ForgeDirection)}。 */
    public static void provide(net.minecraft.tileentity.TileEntity provider, World world, int x, int y, int z, ForgeDirection dir) {
        if (!(provider instanceof api.hbm.energymk2.IEnergyProviderMK2)) {
            return;
        }
        api.hbm.energymk2.IEnergyProviderMK2 self = (api.hbm.energymk2.IEnergyProviderMK2) provider;
        TileEntity te = ILoadedTile.TileAccessCache.getTileOrCache(world, x, y, z);

        if (te instanceof IEnergyConductorMK2) {
            IEnergyConductorMK2 con = (IEnergyConductorMK2) te;
            if (con.canConnect(dir.getOpposite())) {
                Nodespace.PowerNode node = Nodespace.getNode(world, x, y, z);
                if (node != null && node.net != null) {
                    node.net.addProvider(self);
                }
            }
        }

        if (te instanceof IEnergyReceiverMK2 && te != provider) {
            IEnergyReceiverMK2 rec = (IEnergyReceiverMK2) te;
            // 上游还有 rec.allowDirectProvision() 的判断，主分支接口没有这个方法，按允许处理
            if (rec.canConnect(dir.getOpposite())) {
                long provides = Math.min(self.getPower(), self.getProviderSpeed());
                long receives = Math.min(rec.getMaxPower() - rec.getPower(), rec.getReceiverSpeed());
                long toTransfer = Math.min(provides, receives);
                toTransfer -= rec.transferPower(toTransfer);
                self.usePower(toTransfer);
            }
        }
    }

    /** 对应上游 {@code IEnergyProviderMK2.tryProvide(World, DirPos)}。 */
    public static void provide(net.minecraft.tileentity.TileEntity provider, World world, com.hbm.util.fauxpointtwelve.DirPos pos) {
        provide(provider, world, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
    }

}
