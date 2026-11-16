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

public class TileEntityTowerSmall extends TileEntityCondenser {
   public static int inputTankSizeTS = 1000;
   public static int outputTankSizeTS = 1000;
   AxisAlignedBB bb = null;

   public TileEntityTowerSmall() {
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.SPENTSTEAM, inputTankSizeTS);
      this.tanks[1] = new FluidTank(Fluids.WATER, outputTankSizeTS);
   }

   @Override
   public String getConfigName() {
      return "condenserTowerSmall";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      inputTankSizeTS = IConfigurableMachine.grab(obj, "I:inputTankSize", inputTankSizeTS);
      outputTankSizeTS = IConfigurableMachine.grab(obj, "I:outputTankSize", outputTankSizeTS);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:inputTankSize").value(inputTankSizeTS);
      writer.name("I:outputTankSize").value(outputTankSizeTS);
   }

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.auxTower(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (this.worldObj.isRemote && ClientConfig.COOLING_TOWER_PARTICLES.get() && this.waterTimer > 0 && this.worldObj.getTotalWorldTime() % 2L == 0L) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "tower");
         data.setFloat("lift", 1.0F);
         data.setFloat("base", 0.5F);
         data.setFloat("max", 4.0F);
         data.setInteger("life", 250 + this.worldObj.rand.nextInt(250));
         data.setDouble("posX", this.xCoord + 0.5);
         data.setDouble("posZ", this.zCoord + 0.5);
         data.setDouble("posY", this.yCoord + 18);
         MainRegistry.proxy.effectNT(data);
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 20, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
