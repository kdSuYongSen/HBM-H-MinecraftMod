package com.hbm.tileentity.machine.oil;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.recipes.FractionRecipes;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.Tuple;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityMachineFractionTower extends TileEntityLoadedBase implements IBufPacketReceiver, IFluidStandardTransceiverMK2, IFluidCopiable {
   public FluidTank[] tanks;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineFractionTower() {
      this.tanks = new FluidTank[3];
      this.tanks[0] = new FluidTank(Fluids.HEAVYOIL, 4000);
      this.tanks[1] = new FluidTank(Fluids.BITUMEN, 4000);
      this.tanks[2] = new FluidTank(Fluids.SMEAR, 4000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.flare(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         TileEntity stack = this.worldObj.getTileEntity(this.xCoord, this.yCoord + 3, this.zCoord);
         if (stack instanceof TileEntityMachineFractionTower) {
            TileEntityMachineFractionTower frac = (TileEntityMachineFractionTower)stack;

            for (int i = 0; i < 3; i++) {
               frac.tanks[i].setTankType(this.tanks[i].getTankType());
            }

            int oil = Math.min(this.tanks[0].getFill(), frac.tanks[0].getMaxFill() - frac.tanks[0].getFill());
            int left = Math.min(frac.tanks[1].getFill(), this.tanks[1].getMaxFill() - this.tanks[1].getFill());
            int right = Math.min(frac.tanks[2].getFill(), this.tanks[2].getMaxFill() - this.tanks[2].getFill());
            this.tanks[0].setFill(this.tanks[0].getFill() - oil);
            this.tanks[1].setFill(this.tanks[1].getFill() + left);
            this.tanks[2].setFill(this.tanks[2].getFill() + right);
            frac.tanks[0].setFill(frac.tanks[0].getFill() + oil);
            frac.tanks[1].setFill(frac.tanks[1].getFill() - left);
            frac.tanks[2].setFill(frac.tanks[2].getFill() - right);
         }

         this.setupTanks();
         if (this.worldObj.getTotalWorldTime() % 10L == 0L) {
            this.fractionate();
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      for (int i = 0; i < 3; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      for (int i = 0; i < 3; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   private void setupTanks() {
      Tuple.Pair<FluidStack, FluidStack> quart = FractionRecipes.getFractions(this.tanks[0].getTankType());
      if (quart != null) {
         this.tanks[1].setTankType(quart.getKey().type);
         this.tanks[2].setTankType(quart.getValue().type);
      } else {
         this.tanks[0].setTankType(Fluids.NONE);
         this.tanks[1].setTankType(Fluids.NONE);
         this.tanks[2].setTankType(Fluids.NONE);
      }
   }

   private void fractionate() {
      Tuple.Pair<FluidStack, FluidStack> quart = FractionRecipes.getFractions(this.tanks[0].getTankType());
      if (quart != null) {
         int left = quart.getKey().fill;
         int right = quart.getValue().fill;
         if (this.tanks[0].getFill() >= 100 && this.hasSpace(left, right)) {
            this.tanks[0].setFill(this.tanks[0].getFill() - 100);
            this.tanks[1].setFill(this.tanks[1].getFill() + left);
            this.tanks[2].setFill(this.tanks[2].getFill() + right);
         }
      }
   }

   private boolean hasSpace(int left, int right) {
      return this.tanks[1].getFill() + left <= this.tanks[1].getMaxFill() && this.tanks[2].getFill() + right <= this.tanks[2].getMaxFill();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 3; i++) {
         this.tanks[i].readFromNBT(nbt, "tank" + i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 3; i++) {
         this.tanks[i].writeToNBT(nbt, "tank" + i);
      }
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
      return new FluidTank[]{this.tanks[1], this.tanks[2]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }
}
