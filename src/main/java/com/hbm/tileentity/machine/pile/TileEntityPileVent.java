package com.hbm.tileentity.machine.pile;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Compat;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityPileVent extends TileEntityPileDeviceBase implements IFluidStandardReceiverMK2 {
   public FluidTank compair;
   public boolean isActive = false;
   public float fan;
   public float lastFan;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityPileVent() {
      this.compair = new FluidTank(Fluids.AIR, 4000).withPressure(1);
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.compair};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.compair};
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      if (type != this.compair.getTankType()) {
         return false;
      } else {
         ForgeDirection conDir = this.getOrientation();
         return dir == conDir;
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = this.getOrientation();
         this.cachedPorts = new TilePort.PortDef[]{TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, dir)};
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortFIFO();
         ForgeDirection dir = this.getOrientation();
         this.isActive = false;
         int x = this.xCoord - dir.offsetX;
         int y = this.yCoord;
         int z = this.zCoord - dir.offsetZ;
         if (this.worldObj.getBlock(x, y, z) == ModBlocks.pile_block && this.worldObj.getBlockMetadata(x, y, z) == 5) {
            TileEntity tile = Compat.getTileStandard(this.worldObj, x, y, z);
            if (tile instanceof TileEntityPileBaseMK2) {
               TileEntityPileBaseMK2 pile = (TileEntityPileBaseMK2)tile;
               TileEntityPileCore core = pile.getCore();
               if (core != null) {
                  TileEntityPileCore.PileChannel ventChan = core.getVentilationChannel(x, y, z);
                  if (ventChan != null) {
                     this.chanNum = core.getVentilationChannelNum(ventChan);
                     int toFill = BobMathUtil.min(this.compair.getFill(), 1000 - ventChan.air);
                     ventChan.air += toFill;
                     this.compair.setFill(this.compair.getFill() - toFill);
                     this.isActive = toFill > 0;
                  }
               }
            }
         }

         this.networkPackNT(35);
      } else {
         this.lastFan = this.fan;
         if (this.isActive) {
            this.fan += 45.0F;
            if (this.worldObj.rand.nextInt(20) == 0) {
               this.worldObj.spawnParticle("cloud", this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 0.0, 0.05, 0.0);
            }
         }

         if (this.fan >= 360.0F) {
            this.lastFan -= 360.0F;
            this.fan -= 360.0F;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.isActive);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.isActive = buf.readBoolean();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.compair.readFromNBT(nbt, "t");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.compair.writeToNBT(nbt, "t");
   }
}
