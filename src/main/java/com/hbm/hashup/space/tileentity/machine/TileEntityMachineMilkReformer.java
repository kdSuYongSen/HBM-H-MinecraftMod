// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineMilkReformer.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardTransceiver;
import com.hbm.hashup.space.inventory.container.ContainerMachineMilkReformer;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.inventory.gui.GUIMilkReformer;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceFluids;
import com.hbm.hashup.space.api.SpaceEnergyCompat;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityMachineMilkReformer extends TileEntityMachineBase implements IGUIProvider, IFluidStandardTransceiver, IEnergyReceiverMK2 {
   public FluidTank[] tanks;
   public long power;
   public static final long maxPower = 100000000L;
   AxisAlignedBB bb = null;

   public TileEntityMachineMilkReformer() {
      super(11);
      this.tanks = new FluidTank[4];
      this.tanks[0] = new FluidTank(SpaceFluids.MILK, 64000);
      this.tanks[1] = new FluidTank(SpaceFluids.EMILK, 32000);
      this.tanks[2] = new FluidTank(SpaceFluids.CMILK, 32000);
      this.tanks[3] = new FluidTank(SpaceFluids.CREAM, 32000);
   }

   @Override
   public String getName() {
      return "container.milkreformer";
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 100000000L;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1], this.tanks[2], this.tanks[3]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineMilkReformer(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMilkReformer(player.inventory, this);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.updateConnections();
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 100000000L);
         this.tanks[0].loadTank(1, 2, this.slots);
         this.refine();
         this.tanks[1].unloadTank(3, 4, this.slots);
         this.tanks[2].unloadTank(5, 6, this.slots);
         this.tanks[3].unloadTank(7, 8, this.slots);

         for (DirPos pos : this.getConPos()) {
            for (int i = 1; i < 4; i++) {
               if (this.tanks[i].getFill() > 0) {
                  com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[i], this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
               }
            }
         }

         this.networkPackNT(150);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);

      for (int i = 0; i < 4; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();

      for (int i = 0; i < 4; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   private void refine() {
      if (this.power >= 10000L) {
         if (this.tanks[0].getFill() >= 100) {
            if (this.tanks[1].getFill() + 50 <= this.tanks[1].getMaxFill()) {
               if (this.tanks[2].getFill() + 35 <= this.tanks[2].getMaxFill()) {
                  if (this.tanks[3].getFill() + 15 <= this.tanks[3].getMaxFill()) {
                     this.power -= 10000L;
                     this.tanks[0].setFill(this.tanks[0].getFill() - 100);
                     this.tanks[1].setFill(this.tanks[1].getFill() + 50);
                     this.tanks[2].setFill(this.tanks[2].getFill() + 35);
                     this.tanks[3].setFill(this.tanks[3].getFill() + 15);
                  }
               }
            }
         }
      }
   }

   private void updateConnections() {
      for (DirPos pos : this.getConPos()) {
         com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
         com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[0].getTankType(), this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
      }
   }

   public DirPos[] getConPos() {
      return new DirPos[]{
         new DirPos(this.xCoord + 2, this.yCoord, this.zCoord + 1, Library.POS_X),
         new DirPos(this.xCoord + 2, this.yCoord, this.zCoord - 1, Library.POS_X),
         new DirPos(this.xCoord - 2, this.yCoord, this.zCoord + 1, Library.NEG_X),
         new DirPos(this.xCoord - 2, this.yCoord, this.zCoord - 1, Library.NEG_X),
         new DirPos(this.xCoord + 1, this.yCoord, this.zCoord + 2, Library.POS_Z),
         new DirPos(this.xCoord - 1, this.yCoord, this.zCoord + 2, Library.POS_Z),
         new DirPos(this.xCoord + 1, this.yCoord, this.zCoord - 2, Library.NEG_Z),
         new DirPos(this.xCoord - 1, this.yCoord, this.zCoord - 2, Library.NEG_Z)
      };
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tanks[0].readFromNBT(nbt, "input");
      this.tanks[1].readFromNBT(nbt, "m1");
      this.tanks[2].readFromNBT(nbt, "m2");
      this.tanks[3].readFromNBT(nbt, "m3");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tanks[0].writeToNBT(nbt, "input");
      this.tanks[1].writeToNBT(nbt, "m1");
      this.tanks[2].writeToNBT(nbt, "m2");
      this.tanks[3].writeToNBT(nbt, "m3");
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 7, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && dir != ForgeDirection.DOWN;
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && dir != ForgeDirection.DOWN;
   }
}
