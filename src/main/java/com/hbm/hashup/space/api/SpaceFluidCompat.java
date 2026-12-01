// 手工编写（非反编译产物）：流体网络订阅/推送的兼容层。
//
// 主分支的 api.hbm.fluidmk2 接口没有 Space 那批 default 方法。移植过来的机器有些直接继承
// HBM 的 TileEntityMachineBase / TileEntityCooledBase（它们实现的是主分支版本），
// 这些调用点改成走本类的静态方法，方法体与上游 default 实现一致。
package com.hbm.hashup.space.api;

import api.hbm.fluidmk2.IFluidConnectorMK2;
import api.hbm.fluidmk2.IFluidReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import api.hbm.tile.ILoadedTile;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public final class SpaceFluidCompat {

    private SpaceFluidCompat() {}

    /** 把所有输出罐推到指定方向（对应上游 {@code tryProvide(World,int,int,int,ForgeDirection)}）。 */
    public static void provideAll(net.minecraft.tileentity.TileEntity sender, World world, int x, int y, int z, ForgeDirection dir) {
        if (!(sender instanceof IFluidStandardSenderMK2)) {
            return;
        }
        IFluidStandardSenderMK2 s = (IFluidStandardSenderMK2) sender;
        for (FluidTank tank : s.getSendingTanks()) {
            provideTank(sender, tank, world, x, y, z, dir);
        }
    }

    public static void provideTank(net.minecraft.tileentity.TileEntity sender, FluidTank tank, World world, int x, int y, int z, ForgeDirection dir) {
        if (sender instanceof IFluidStandardSenderMK2) {
            provide((IFluidStandardSenderMK2) sender, tank.getTankType(), tank.getPressure(), world, x, y, z, dir);
        }
    }

    public static void provide(IFluidStandardSenderMK2 sender, FluidType type, int pressure, World world, int x, int y, int z, ForgeDirection dir) {
        TileEntity te = ILoadedTile.TileAccessCache.getTileOrCache(world, x, y, z);
        if (te instanceof IFluidConnectorMK2) {
            IFluidConnectorMK2 con = (IFluidConnectorMK2) te;
            if (con.canConnect(type, dir.getOpposite())) {
                GenNode node = UniNodespace.getNode(world, x, y, z, type.getNetworkProvider());
                if (node != null && node.net != null) {
                    node.net.addProvider(sender);
                }
            }
        }

        if (te != sender && te instanceof IFluidReceiverMK2) {
            IFluidReceiverMK2 rec = (IFluidReceiverMK2) te;
            if (rec.canConnect(type, dir.getOpposite())) {
                long provides = Math.min(sender.getFluidAvailable(type, pressure), sender.getProviderSpeed(type, pressure));
                long receives = Math.min(rec.getDemand(type, pressure), rec.getReceiverSpeed(type, pressure));
                long toTransfer = Math.min(provides, receives);
                toTransfer -= rec.transferFluid(type, pressure, toTransfer);
                sender.useUpFluid(type, pressure, toTransfer);
            }
        }
    }

    /** 订阅流体网络（对应上游 {@code trySubscribe(FluidType,World,int,int,int,ForgeDirection)}）。 */
    public static void subscribe(net.minecraft.tileentity.TileEntity receiver, FluidType type, World world, int x, int y, int z, ForgeDirection dir) {
        if (!(receiver instanceof IFluidReceiverMK2)) {
            return;
        }
        TileEntity te = ILoadedTile.TileAccessCache.getTileOrCache(world, x, y, z);
        if (te instanceof IFluidConnectorMK2) {
            IFluidConnectorMK2 con = (IFluidConnectorMK2) te;
            if (!con.canConnect(type, dir.getOpposite())) {
                return;
            }
            GenNode node = UniNodespace.getNode(world, x, y, z, type.getNetworkProvider());
            if (node != null && node.net != null) {
                node.net.addReceiver(receiver);
            }
        }
    }

    /** {@code subscribe} 的 DirPos 形式。 */
    public static void subscribe(TileEntity receiver, FluidType type, World world, com.hbm.util.fauxpointtwelve.DirPos pos) {
        subscribe(receiver, type, world, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
    }

    /** 对应上游 {@code tryProvide(FluidTank,World,int,int,int,ForgeDirection)}。 */
    public static void provideAny(TileEntity sender, FluidTank tank, World world, int x, int y, int z, ForgeDirection dir) {
        provideTank(sender, tank, world, x, y, z, dir);
    }

    /** 对应上游 {@code tryProvide(FluidType,World,int,int,int,ForgeDirection)}（压力按 0）。 */
    public static void provideAny(TileEntity sender, FluidType type, World world, int x, int y, int z, ForgeDirection dir) {
        if (sender instanceof IFluidStandardSenderMK2) {
            provide((IFluidStandardSenderMK2) sender, type, 0, world, x, y, z, dir);
        }
    }

    /** {@code provideAny} 的 DirPos 形式（FluidTank）。 */
    public static void provideAny(TileEntity sender, FluidTank tank, World world, com.hbm.util.fauxpointtwelve.DirPos pos) {
        provideTank(sender, tank, world, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
    }

    /** {@code provideAny} 的 DirPos 形式（FluidType）。 */
    public static void provideAny(TileEntity sender, FluidType type, World world, com.hbm.util.fauxpointtwelve.DirPos pos) {
        provideAny(sender, type, world, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
    }

    /** 对应上游已废弃接口 {@code api.hbm.fluid.IFluidStandardSender.sendFluid}。 */
    public static void sendFluid(TileEntity sender, FluidTank tank, World world, int x, int y, int z, ForgeDirection dir) {
        provideTank(sender, tank, world, x, y, z, dir);
    }

    /** 对应上游 {@code IFluidStandardSender.sendFluidToAll}：向六个面各推一次。 */
    public static void sendFluidToAll(TileEntity sender, FluidTank tank, TileEntity tile) {
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            provideTank(
                sender, tank, tile.getWorldObj(),
                tile.xCoord + dir.offsetX, tile.yCoord + dir.offsetY, tile.zCoord + dir.offsetZ, dir);
        }
    }

    /** 对应上游 {@code IFluidStandardReceiver.subscribeToAllAround}。 */
    public static void subscribeToAllAround(TileEntity receiver, FluidType type, TileEntity tile) {
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            subscribe(
                receiver, type, tile.getWorldObj(),
                tile.xCoord + dir.offsetX, tile.yCoord + dir.offsetY, tile.zCoord + dir.offsetZ, dir);
        }
    }
}
