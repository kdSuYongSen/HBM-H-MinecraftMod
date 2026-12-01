// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityRadiator.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.IConfigurableMachine;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.IOException;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.tileentity.machine.TileEntityCondenser;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityRadiator extends TileEntityCondenser {
   public static int inputTankSize = 500;
   public static int outputTankSize = 500;
   AxisAlignedBB bb = null;

   public TileEntityRadiator() {
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.SPENTSTEAM, inputTankSize);
      this.tanks[1] = new FluidTank(Fluids.WATER, outputTankSize);
      // 主分支没有 vacuumOptimised 字段（Space 按配置决定），此处忽略
   }

   @Override
   public String getConfigName() {
      return "radiator";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      inputTankSize = IConfigurableMachine.grab(obj, "I:inputTankSize", inputTankSize);
      outputTankSize = IConfigurableMachine.grab(obj, "I:outputTankSize", outputTankSize);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:inputTankSize").value(inputTankSize);
      writer.name("I:outputTankSize").value(outputTankSize);
   }

   public void subscribeToAllAround(FluidType type, TileEntity te) {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[0].getTankType(), this.worldObj, this.xCoord - dir.offsetX + rot.offsetX, this.yCoord + 1, this.zCoord - dir.offsetZ + rot.offsetZ, dir);
      com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[0].getTankType(), this.worldObj, this.xCoord - dir.offsetX + rot.offsetX, this.yCoord - 1, this.zCoord - dir.offsetZ + rot.offsetZ, dir);
      com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[0].getTankType(), this.worldObj, this.xCoord - dir.offsetX - rot.offsetX, this.yCoord + 1, this.zCoord - dir.offsetZ - rot.offsetZ, dir);
      com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[0].getTankType(), this.worldObj, this.xCoord - dir.offsetX - rot.offsetX, this.yCoord - 1, this.zCoord - dir.offsetZ - rot.offsetZ, dir);
   }

   public void sendFluidToAll(FluidTank tank, TileEntity te) {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[1], this.worldObj, this.xCoord - dir.offsetX + rot.offsetX, this.yCoord + 1, this.zCoord - dir.offsetZ + rot.offsetZ, dir);
      com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[1], this.worldObj, this.xCoord - dir.offsetX + rot.offsetX, this.yCoord - 1, this.zCoord - dir.offsetZ + rot.offsetZ, dir);
      com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[1], this.worldObj, this.xCoord - dir.offsetX - rot.offsetX, this.yCoord + 1, this.zCoord - dir.offsetZ - rot.offsetZ, dir);
      com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[1], this.worldObj, this.xCoord - dir.offsetX - rot.offsetX, this.yCoord - 1, this.zCoord - dir.offsetZ - rot.offsetZ, dir);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 20, this.yCoord - 1, this.zCoord - 20, this.xCoord + 21, this.yCoord + 1, this.zCoord + 21);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
