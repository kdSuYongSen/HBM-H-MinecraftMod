// 移植自 HBM: Space 1.0.27_X5645_H261: api/hbm/fluid/IFluidStandardSender.java（1:1，仅重写包名）
package com.hbm.hashup.space.api.fluid;

import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.inventory.fluid.tank.FluidTank;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@Deprecated
public interface IFluidStandardSender extends IFluidStandardSenderMK2 {
   default void sendFluid(FluidTank tank, World world, int x, int y, int z, ForgeDirection dir) {
      this.tryProvide(tank, world, x, y, z, dir);
   }

   default void sendFluidToAll(FluidTank tank, TileEntity tile) {
      for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
         this.tryProvide(tank, tile.getWorldObj(), tile.xCoord + dir.offsetX, tile.yCoord + dir.offsetY, tile.zCoord + dir.offsetZ, dir);
      }
   }

    // ===== 兼容层：主分支的 IFluidStandardSenderMK2 没有 tryProvide 系列 default 方法 =====
    default void tryProvide(FluidTank tank, World world, int x, int y, int z, ForgeDirection dir) {
        this.tryProvide(tank.getTankType(), tank.getPressure(), world, x, y, z, dir);
    }

    default void tryProvide(FluidTank tank, World world, com.hbm.util.fauxpointtwelve.DirPos pos) {
        this.tryProvide(tank.getTankType(), tank.getPressure(), world, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
    }

    default void tryProvide(com.hbm.inventory.fluid.FluidType type, World world, com.hbm.util.fauxpointtwelve.DirPos pos) {
        this.tryProvide(type, 0, world, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
    }

    default void tryProvide(com.hbm.inventory.fluid.FluidType type, World world, int x, int y, int z, ForgeDirection dir) {
        this.tryProvide(type, 0, world, x, y, z, dir);
    }

    default void tryProvide(com.hbm.inventory.fluid.FluidType type, int pressure, World world, int x, int y, int z, ForgeDirection dir) {
        TileEntity te = api.hbm.tile.ILoadedTile.TileAccessCache.getTileOrCache(world, x, y, z);
        if (te instanceof api.hbm.fluidmk2.IFluidConnectorMK2) {
            api.hbm.fluidmk2.IFluidConnectorMK2 con = (api.hbm.fluidmk2.IFluidConnectorMK2) te;
            if (con.canConnect(type, dir.getOpposite())) {
                com.hbm.uninos.GenNode node = com.hbm.uninos.UniNodespace.getNode(world, x, y, z, type.getNetworkProvider());
                if (node != null && node.net != null) {
                    node.net.addProvider(this);
                }
            }
        }

        if (te != this && te instanceof api.hbm.fluidmk2.IFluidReceiverMK2) {
            api.hbm.fluidmk2.IFluidReceiverMK2 rec = (api.hbm.fluidmk2.IFluidReceiverMK2) te;
            if (rec.canConnect(type, dir.getOpposite())) {
                long provides = Math.min(this.getFluidAvailable(type, pressure), this.getProviderSpeed(type, pressure));
                long receives = Math.min(rec.getDemand(type, pressure), rec.getReceiverSpeed(type, pressure));
                long toTransfer = Math.min(provides, receives);
                toTransfer -= rec.transferFluid(type, pressure, toTransfer);
                this.useUpFluid(type, pressure, toTransfer);
            }
        }
    }

}
