package com.hbm.tileentity.machine.rbmk;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.blocks.machine.rbmk.RBMKBase;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityRBMKInlet extends TileEntityLoadedBase implements IFluidStandardReceiverMK2, IBufPacketReceiver {
   public FluidTank water = new FluidTank(Fluids.WATER, 32000);
   protected TilePort.PortDef[] cachedPorts;

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         if (RBMKDials.getReasimBoilers(this.worldObj)) {
            for (int i = 2; i < 6; i++) {
               ForgeDirection dir = ForgeDirection.getOrientation(i);
               Block b = this.worldObj.getBlock(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ);
               if (b instanceof RBMKBase) {
                  int[] pos = ((RBMKBase)b).findCore(this.worldObj, this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ);
                  if (pos != null) {
                     TileEntity te = this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
                     if (te instanceof TileEntityRBMKBase) {
                        TileEntityRBMKBase rbmk = (TileEntityRBMKBase)te;
                        int prov = Math.min(16000 - rbmk.reasimWater, this.water.getFill());
                        rbmk.reasimWater += prov;
                        this.water.setFill(this.water.getFill() - prov);
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.water.readFromNBT(nbt, "tank");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.water.writeToNBT(nbt, "tank");
   }

   @Override
   public void serialize(ByteBuf buf) {
      this.water.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.water.deserialize(buf);
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.water};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.water};
   }
}
