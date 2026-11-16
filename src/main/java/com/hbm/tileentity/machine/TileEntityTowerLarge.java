package com.hbm.tileentity.machine;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.config.ClientConfig;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.IOException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityTowerLarge extends TileEntityCondenser {
   public static int inputTankSizeTL = 10000;
   public static int outputTankSizeTL = 10000;
   AxisAlignedBB bb = null;

   public TileEntityTowerLarge() {
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.SPENTSTEAM, inputTankSizeTL);
      this.tanks[1] = new FluidTank(Fluids.WATER, outputTankSizeTL);
   }

   @Override
   public String getConfigName() {
      return "condenserTowerLarge";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      inputTankSizeTL = IConfigurableMachine.grab(obj, "I:inputTankSize", inputTankSizeTL);
      outputTankSizeTL = IConfigurableMachine.grab(obj, "I:outputTankSize", outputTankSizeTL);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:inputTankSize").value(inputTankSizeTL);
      writer.name("I:outputTankSize").value(outputTankSizeTL);
   }

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.bigTower(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (this.worldObj.isRemote && ClientConfig.COOLING_TOWER_PARTICLES.get() && this.waterTimer > 0 && this.worldObj.getTotalWorldTime() % 4L == 0L) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "tower");
         data.setFloat("lift", 0.5F);
         data.setFloat("base", 1.0F);
         data.setFloat("max", 10.0F);
         data.setInteger("life", 750 + this.worldObj.rand.nextInt(250));
         data.setDouble("posX", this.xCoord + 0.5 + this.worldObj.rand.nextDouble() * 3.0 - 1.5);
         data.setDouble("posZ", this.zCoord + 0.5 + this.worldObj.rand.nextDouble() * 3.0 - 1.5);
         data.setDouble("posY", this.yCoord + 1);
         MainRegistry.proxy.effectNT(data);
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 4, this.yCoord, this.zCoord - 4, this.xCoord + 5, this.yCoord + 13, this.zCoord + 5);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
