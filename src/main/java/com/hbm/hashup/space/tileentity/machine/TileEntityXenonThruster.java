// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityXenonThruster.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardReceiver;
import com.hbm.hashup.space.api.tile.IPropulsion;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.inventory.fluid.trait.FT_Rocket;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.api.SpaceEnergyCompat;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityXenonThruster extends TileEntityMachineBase implements IPropulsion, IFluidStandardReceiver, IEnergyReceiverMK2 {
   public FluidTank[] tanks;
   public long power;
   public static long maxPower = 20000000L;
   private static final int POWER_COST_MULTIPLIER = 5000;
   private boolean isOn;
   public float thrustAmount;
   private boolean hasRegistered;
   private int fuelCost;
   AxisAlignedBB bb = null;

   public TileEntityXenonThruster() {
      super(0);
      this.tanks = new FluidTank[1];
      this.tanks[0] = new FluidTank(Fluids.XENON, 4000);
   }

   @Override
   public String getName() {
      return "container.xenonThruster";
   }

   @Override
   public void updateEntity() {
      if (CelestialBody.inOrbit(this.worldObj)) {
         if (!this.worldObj.isRemote) {
            if (!this.hasRegistered) {
               if (this.isFacingPrograde()) {
                  this.registerPropulsion();
               }

               this.hasRegistered = true;
               this.isOn = false;
            }

            for (DirPos pos : this.getConPos()) {
               for (FluidTank tank : this.tanks) {
                  com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
                  com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, tank.getTankType(), this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
               }
            }

            this.networkPackNT(250);
         } else if (this.isOn) {
            this.thrustAmount = (float)(this.thrustAmount + 0.01);
            if (this.thrustAmount > 1.0F) {
               this.thrustAmount = 1.0F;
            }
         } else {
            this.thrustAmount = (float)(this.thrustAmount - 0.01);
            if (this.thrustAmount < 0.0F) {
               this.thrustAmount = 0.0F;
            }
         }
      }
   }

   private DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord - dir.offsetX - rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ - rot.offsetZ, dir),
         new DirPos(this.xCoord - dir.offsetX, this.yCoord, this.zCoord - dir.offsetZ, dir),
         new DirPos(this.xCoord - dir.offsetX + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ, dir)
      };
   }

   public void invalidate() {
      super.invalidate();
      if (this.hasRegistered) {
         this.unregisterPropulsion();
         this.hasRegistered = false;
      }
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      if (this.hasRegistered) {
         this.unregisterPropulsion();
         this.hasRegistered = false;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.isOn);
      buf.writeLong(this.power);
      buf.writeInt(this.fuelCost);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.isOn = buf.readBoolean();
      this.power = buf.readLong();
      this.fuelCost = buf.readInt();

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("on", this.isOn);
      nbt.setLong("power", this.power);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.isOn = nbt.getBoolean("on");
      this.power = nbt.getLong("power");

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }
   }

   public boolean isFacingPrograde() {
      return ForgeDirection.getOrientation(this.getBlockMetadata() - 10) == ForgeDirection.WEST;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord - 1, this.zCoord - 2, this.xCoord + 3, this.yCoord + 2, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public TileEntity getTileEntity() {
      return this;
   }

   @Override
   public boolean canPerformBurn(int shipMass, double deltaV) {
      FT_Rocket trait = this.tanks[0].getTankType().getTrait(FT_Rocket.class);
      int isp = trait != null ? trait.getISP() : 300;
      this.fuelCost = SolarSystem.getFuelCost(deltaV, shipMass, isp);
      if (this.power < this.fuelCost * 5000) {
         return false;
      } else {
         for (FluidTank tank : this.tanks) {
            if (tank.getFill() < this.fuelCost) {
               return false;
            }
         }

         return true;
      }
   }

   @Override
   public void addErrors(List<String> errors) {
      if (this.power < this.fuelCost * 5000) {
         errors.add(
            EnumChatFormatting.RED
               + I18nUtil.resolveKey(this.getBlockType().getUnlocalizedName() + ".name")
               + " - Insufficient power: needs "
               + SpaceMath.getShortNumber(this.fuelCost * 5000)
               + "HE"
         );
      }

      for (FluidTank tank : this.tanks) {
         if (tank.getFill() < this.fuelCost) {
            errors.add(
               EnumChatFormatting.RED
                  + I18nUtil.resolveKey(this.getBlockType().getUnlocalizedName() + ".name")
                  + " - Insufficient fuel: needs "
                  + this.fuelCost
                  + "mB"
            );
         }
      }
   }

   @Override
   public float getThrust() {
      return 1400000.0F;
   }

   @Override
   public int startBurn() {
      this.isOn = true;
      this.power = this.power - this.fuelCost * 5000;

      for (FluidTank tank : this.tanks) {
         tank.setFill(tank.getFill() - this.fuelCost);
      }

      return 200;
   }

   @Override
   public int endBurn() {
      this.isOn = false;
      return 200;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.tanks;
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
      return maxPower;
   }
}
