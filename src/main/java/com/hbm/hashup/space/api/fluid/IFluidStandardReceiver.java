// 移植自 HBM: Space 1.0.27_X5645_H261: api/hbm/fluid/IFluidStandardReceiver.java（1:1，仅重写包名）
package com.hbm.hashup.space.api.fluid;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@Deprecated
public interface IFluidStandardReceiver extends IFluidStandardReceiverMK2 {
   default void subscribeToAllAround(FluidType type, TileEntity tile) {
      this.subscribeToAllAround(type, tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord);
   }

   default void subscribeToAllAround(FluidType type, World world, int x, int y, int z) {
      for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
         this.trySubscribe(type, world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, dir);
      }
   }

   default void tryUnsubscribe(FluidType type, World world, int x, int y, int z) {
      GenNode node = UniNodespace.getNode(world, x, y, z, type.getNetworkProvider());
      if (node != null && node.net != null) {
         node.net.removeReceiver(this);
      }
   }

   default void unsubscribeToAllAround(FluidType type, TileEntity tile) {
      for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
         this.tryUnsubscribe(type, tile.getWorldObj(), tile.xCoord + dir.offsetX, tile.yCoord + dir.offsetY, tile.zCoord + dir.offsetZ);
      }
   }

    // ===== 兼容层：主分支的 IFluidReceiverMK2 没有 trySubscribe 的 default 方法 =====
    default void trySubscribe(FluidType type, net.minecraft.world.World world, net.minecraft.util.Vec3 pos, net.minecraftforge.common.util.ForgeDirection dir) {
        this.trySubscribe(type, world, (int) pos.xCoord, (int) pos.yCoord, (int) pos.zCoord, dir);
    }

    default void trySubscribe(FluidType type, net.minecraft.world.World world, com.hbm.util.fauxpointtwelve.DirPos pos) {
        this.trySubscribe(type, world, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
    }

    default void trySubscribe(FluidType type, net.minecraft.world.World world, int x, int y, int z, net.minecraftforge.common.util.ForgeDirection dir) {
        net.minecraft.tileentity.TileEntity te = api.hbm.tile.ILoadedTile.TileAccessCache.getTileOrCache(world, x, y, z);
        if (te instanceof api.hbm.fluidmk2.IFluidConnectorMK2) {
            api.hbm.fluidmk2.IFluidConnectorMK2 con = (api.hbm.fluidmk2.IFluidConnectorMK2) te;
            if (!con.canConnect(type, dir.getOpposite())) {
                return;
            }
            com.hbm.uninos.GenNode node = com.hbm.uninos.UniNodespace.getNode(world, x, y, z, type.getNetworkProvider());
            if (node != null && node.net != null) {
                node.net.addReceiver(this);
            }
        }
    }

}
