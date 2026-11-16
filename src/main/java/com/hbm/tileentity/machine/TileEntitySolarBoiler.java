package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.lib.Library;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashSet;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;

public class TileEntitySolarBoiler extends TileEntityLoadedBase implements IFluidStandardTransceiverMK2, IBufPacketReceiver, IFluidCopiable {
   private FluidTank water;
   private FluidTank steam;
   public int display;
   public int heat;
   public HashSet<ChunkCoordinates> primary = new HashSet<>();
   public HashSet<ChunkCoordinates> secondary = new HashSet<>();
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntitySolarBoiler() {
      this.water = new FluidTank(Fluids.WATER, 100);
      this.steam = new FluidTank(Fluids.STEAM, 10000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 2, this.zCoord, Library.POS_Y)
         };
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         int process = this.heat / 50;
         this.display = process;
         process = Math.min(process, this.water.getFill());
         process = Math.min(process, (this.steam.getMaxFill() - this.steam.getFill()) / 100);
         if (process < 0) {
            process = 0;
         }

         this.water.setFill(this.water.getFill() - process);
         this.steam.setFill(this.steam.getFill() + process * 100);
         this.heat = 0;
         this.networkPackNT(15);
      } else {
         this.secondary.clear();
         this.secondary.addAll(this.primary);
         this.primary.clear();
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.water.readFromNBT(nbt, "water");
      this.steam.readFromNBT(nbt, "steam");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.water.writeToNBT(nbt, "water");
      this.steam.writeToNBT(nbt, "steam");
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 3, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.steam};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.water};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.water, this.steam};
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeInt(this.display);
      this.water.serialize(buf);
      this.steam.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.display = buf.readInt();
      this.water.deserialize(buf);
      this.steam.deserialize(buf);
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }
}
