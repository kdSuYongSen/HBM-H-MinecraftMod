package com.hbm.tileentity.machine.oil;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.recipes.CrackingRecipes;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.Tuple;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineCatalyticCracker extends TileEntityLoadedBase implements IBufPacketReceiver, IFluidStandardTransceiverMK2, IFluidCopiable {
   public FluidTank[] tanks;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineCatalyticCracker() {
      this.tanks = new FluidTank[5];
      this.tanks[0] = new FluidTank(Fluids.BITUMEN, 4000);
      this.tanks[1] = new FluidTank(Fluids.STEAM, 8000);
      this.tanks[2] = new FluidTank(Fluids.OIL, 4000);
      this.tanks[3] = new FluidTank(Fluids.PETROLEUM, 4000);
      this.tanks[4] = new FluidTank(Fluids.SPENTSTEAM, 800);
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.setupTanks();
         if (this.worldObj.getTotalWorldTime() % 5L == 0L) {
            this.crack();
         }

         this.networkPackNT(25);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      for (FluidTank tank : this.tanks) {
         tank.serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      for (FluidTank tank : this.tanks) {
         tank.deserialize(buf);
      }
   }

   private void crack() {
      Tuple.Pair<FluidStack, FluidStack> quart = CrackingRecipes.getCracking(this.tanks[0].getTankType());
      if (quart != null) {
         int left = quart.getKey().fill;
         int right = quart.getValue().fill;

         for (int i = 0; i < 2; i++) {
            if (this.tanks[0].getFill() >= 100 && this.tanks[1].getFill() >= 200 && this.hasSpace(left, right)) {
               this.tanks[0].setFill(this.tanks[0].getFill() - 100);
               this.tanks[1].setFill(this.tanks[1].getFill() - 200);
               this.tanks[2].setFill(this.tanks[2].getFill() + left);
               this.tanks[3].setFill(this.tanks[3].getFill() + right);
               this.tanks[4].setFill(this.tanks[4].getFill() + 2);
            }
         }
      }
   }

   private boolean hasSpace(int left, int right) {
      return this.tanks[2].getFill() + left <= this.tanks[2].getMaxFill()
         && this.tanks[3].getFill() + right <= this.tanks[3].getMaxFill()
         && this.tanks[4].getFill() + 2 <= this.tanks[4].getMaxFill();
   }

   private void setupTanks() {
      Tuple.Pair<FluidStack, FluidStack> quart = CrackingRecipes.getCracking(this.tanks[0].getTankType());
      if (quart != null) {
         this.tanks[1].setTankType(Fluids.STEAM);
         this.tanks[2].setTankType(quart.getKey().type);
         this.tanks[3].setTankType(quart.getValue().type);
         this.tanks[4].setTankType(Fluids.SPENTSTEAM);
      } else {
         this.tanks[2].setTankType(Fluids.NONE);
         this.tanks[3].setTankType(Fluids.NONE);
         this.tanks[4].setTankType(Fluids.NONE);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 5; i++) {
         this.tanks[i].readFromNBT(nbt, "tank" + i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 5; i++) {
         this.tanks[i].writeToNBT(nbt, "tank" + i);
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 3 + rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 3 + rot.offsetZ * 1, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 3 - rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 3 - rot.offsetZ * 2, dir),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 3 + rot.offsetX * 1, this.yCoord, this.zCoord - dir.offsetZ * 3 + rot.offsetZ * 1, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 3 - rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 3 - rot.offsetZ * 2, dir.getOpposite()
            ),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 + rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 2 + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 2 - rot.offsetX * 3, this.yCoord, this.zCoord + dir.offsetZ * 2 - rot.offsetZ * 3, rot.getOpposite()
            ),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 2 + rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 2 + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 2 - rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ * 2 - rot.offsetZ * 3, rot.getOpposite()
            )
         };
      }

      return this.cachedPorts;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 3, this.yCoord, this.zCoord - 3, this.xCoord + 4, this.yCoord + 16, this.zCoord + 4);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[2], this.tanks[3], this.tanks[4]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0], this.tanks[1]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank getTankToPaste() {
      return this.tanks[0];
   }
}
