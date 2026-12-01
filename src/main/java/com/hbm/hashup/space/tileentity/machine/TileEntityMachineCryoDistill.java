// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineCryoDistill.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.FluidStack;
import com.hbm.hashup.space.inventory.container.ContainerMachineCryoDistill;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.inventory.gui.GUIMachineCryoDistill;
import com.hbm.hashup.space.inventory.recipes.CryoRecipes;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Tuple;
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

public class TileEntityMachineCryoDistill extends TileEntityMachineBase implements IEnergyReceiverMK2, IFluidStandardTransceiver, IPersistentNBT, IGUIProvider {
   public long power;
   public static final long maxPower = 1000000L;
   public FluidTank[] tanks;
   AxisAlignedBB bb = null;

   public TileEntityMachineCryoDistill() {
      super(11);
      this.tanks = new FluidTank[5];
      this.tanks[0] = new FluidTank(SpaceFluids.EARTHAIR, 64000);
      this.tanks[1] = new FluidTank(SpaceFluids.NITROGEN, 24000);
      this.tanks[2] = new FluidTank(Fluids.OXYGEN, 24000);
      this.tanks[3] = new FluidTank(SpaceFluids.KRYPTON, 24000);
      this.tanks[4] = new FluidTank(Fluids.CARBONDIOXIDE, 24000);
   }

   @Override
   public String getName() {
      return "container.cryoDistillator";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 1000000L);
         this.tanks[0].setType(7, this.slots);
         DirPos[] con = this.getConPos();
         com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, con[5].getX(), con[5].getY(), con[5].getZ(), con[5].getDir());
         com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[0].getTankType(), this.worldObj, con[0].getX(), con[0].getY(), con[0].getZ(), con[0].getDir());
         this.distill();
         this.tanks[1].unloadTank(1, 2, this.slots);
         this.tanks[2].unloadTank(3, 4, this.slots);
         this.tanks[3].unloadTank(5, 6, this.slots);
         this.tanks[4].unloadTank(8, 9, this.slots);

         for (int i = 1; i < 5; i++) {
            for (int o = 1; o < 5; o++) {
               if (this.tanks[i].getFill() > 0) {
                  com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[i], this.worldObj, con[o].getX(), con[o].getY(), con[o].getZ(), con[o].getDir());
               }
            }
         }

         this.networkPackNT(15);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeLong(this.power);

      for (int i = 0; i < 5; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.power = buf.readLong();

      for (int i = 0; i < 5; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   private void distill() {
      Tuple.Quartet<FluidStack, FluidStack, FluidStack, FluidStack> out = CryoRecipes.getOutput(this.tanks[0].getTankType());
      if (out == null) {
         this.tanks[1].setTankType(Fluids.NONE);
         this.tanks[2].setTankType(Fluids.NONE);
         this.tanks[3].setTankType(Fluids.NONE);
         this.tanks[4].setTankType(Fluids.NONE);
      } else {
         this.tanks[1].setTankType(out.getW().type);
         this.tanks[2].setTankType(out.getX().type);
         this.tanks[3].setTankType(out.getY().type);
         this.tanks[4].setTankType(out.getZ().type);
         if (this.power >= 20000L) {
            if (this.tanks[0].getFill() >= 100) {
               if (this.tanks[1].getFill() + out.getW().fill <= this.tanks[1].getMaxFill()) {
                  if (this.tanks[2].getFill() + out.getX().fill <= this.tanks[2].getMaxFill()) {
                     if (this.tanks[3].getFill() + out.getY().fill <= this.tanks[3].getMaxFill()) {
                        if (this.tanks[4].getFill() + out.getZ().fill <= this.tanks[4].getMaxFill()) {
                           this.tanks[0].setFill(this.tanks[0].getFill() - 100);
                           this.tanks[1].setFill(this.tanks[1].getFill() + out.getW().fill);
                           this.tanks[2].setFill(this.tanks[2].getFill() + out.getX().fill);
                           this.tanks[3].setFill(this.tanks[3].getFill() + out.getY().fill);
                           this.tanks[4].setFill(this.tanks[4].getFill() + out.getZ().fill);
                           this.power -= 20000L;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord + dir.offsetX * -1 + rot.offsetX * -3, this.yCoord - 2, this.zCoord + dir.offsetZ * -1 + rot.offsetZ * -3, rot.getOpposite()),
         new DirPos(this.xCoord + dir.offsetX * 4 + rot.offsetX * -2, this.yCoord - 2, this.zCoord + dir.offsetZ * 4 + rot.offsetZ * -2, dir),
         new DirPos(this.xCoord + dir.offsetX * 4 + rot.offsetX * -1, this.yCoord - 2, this.zCoord + dir.offsetZ * 4 + rot.offsetZ * -1, dir),
         new DirPos(this.xCoord + dir.offsetX * 4 + rot.offsetX * 1, this.yCoord - 2, this.zCoord + dir.offsetZ * 4 + rot.offsetZ * 1, dir),
         new DirPos(this.xCoord + dir.offsetX * 4 + rot.offsetX * 2, this.yCoord - 2, this.zCoord + dir.offsetZ * 4 + rot.offsetZ * 2, dir),
         new DirPos(this.xCoord + dir.offsetX * -2 + rot.offsetX * -3, this.yCoord - 2, this.zCoord + dir.offsetZ * -2 + rot.offsetZ * -3, rot.getOpposite())
      };
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tanks[0].readFromNBT(nbt, "input");
      this.tanks[1].readFromNBT(nbt, "o1");
      this.tanks[2].readFromNBT(nbt, "o2");
      this.tanks[3].readFromNBT(nbt, "o3");
      this.tanks[4].readFromNBT(nbt, "o4");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tanks[0].writeToNBT(nbt, "input");
      this.tanks[1].writeToNBT(nbt, "o1");
      this.tanks[2].writeToNBT(nbt, "o2");
      this.tanks[3].writeToNBT(nbt, "o3");
      this.tanks[4].writeToNBT(nbt, "o4");
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 4, this.yCoord - 2, this.zCoord - 4, this.xCoord + 6, this.yCoord + 5, this.zCoord + 4);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1], this.tanks[2], this.tanks[3], this.tanks[4]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && dir != ForgeDirection.DOWN;
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && dir != ForgeDirection.DOWN;
   }

   @Override
   public void writeNBT(NBTTagCompound nbt) {
      if (this.tanks[0].getFill() != 0
         || this.tanks[1].getFill() != 0
         || this.tanks[2].getFill() != 0
         || this.tanks[3].getFill() != 0
         || this.tanks[4].getFill() != 0) {
         NBTTagCompound data = new NBTTagCompound();

         for (int i = 0; i < 5; i++) {
            this.tanks[i].writeToNBT(data, "" + i);
         }

         nbt.setTag("persistent", data);
      }
   }

   @Override
   public void readNBT(NBTTagCompound nbt) {
      NBTTagCompound data = nbt.getCompoundTag("persistent");

      for (int i = 0; i < 5; i++) {
         this.tanks[i].readFromNBT(data, "" + i);
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineCryoDistill(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineCryoDistill(player.inventory, this);
   }
}
