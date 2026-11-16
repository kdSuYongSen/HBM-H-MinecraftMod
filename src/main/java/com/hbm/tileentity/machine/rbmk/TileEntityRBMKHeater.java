package com.hbm.tileentity.machine.rbmk;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.container.ContainerRBMKHeater;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.gui.GUIRBMKHeater;
import com.hbm.module.portmanager.ModulePortManFluidAdaptive;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "opencomputers"
   )})
public class TileEntityRBMKHeater
   extends TileEntityRBMKSlottedBase
   implements IFluidStandardTransceiverMK2,
   IRORValueProvider,
   SimpleComponent,
   CompatHandler.OCComponent {
   public FluidTank feed = new FluidTank(Fluids.COOLANT, 16000);
   public FluidTank steam = new FluidTank(Fluids.COOLANT_HOT, 16000);
   protected ModulePortManFluidAdaptive ports = new ModulePortManFluidAdaptive(this).setInputTanks(this.feed).setOutputTanks(this.steam);

   public TileEntityRBMKHeater() {
      super(1);
   }

   @Override
   public String getName() {
      return "container.rbmkHeater";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.ports
            .update(
               this.worldObj.getBlock(this.xCoord, this.yCoord - 2, this.zCoord) == ModBlocks.rbmk_loader
                  ? this.getPortsClassicLoader()
                  : (
                     this.worldObj.getBlock(this.xCoord, this.yCoord - 1, this.zCoord) == ModBlocks.rbmk_loader
                        ? this.getPortsCloseLoader()
                        : this.getPortsNoLoader()
                  )
            );
         if (this.heat <= 50.0 || this.feed.getFill() <= 0) {
            this.feed.setType(0, this.slots);
         }

         if (this.feed.getTankType().hasTrait(FT_Heatable.class)) {
            FT_Heatable trait = this.feed.getTankType().getTrait(FT_Heatable.class);
            FT_Heatable.HeatingStep step = trait.getFirstStep();
            this.steam.setTankType(step.typeProduced);
            double tempRange = this.heat - this.steam.getTankType().temperature;
            double eff = trait.getEfficiency(FT_Heatable.HeatingType.HEATEXCHANGER);
            if (tempRange > 0.0 && eff > 0.0) {
               double TU_PER_DEGREE = 2000.0 * eff;
               int inputOps = this.feed.getFill() / step.amountReq;
               int outputOps = (this.steam.getMaxFill() - this.steam.getFill()) / step.amountProduced;
               int tempOps = (int)Math.floor(tempRange * TU_PER_DEGREE / step.heatReq);
               int ops = Math.min(inputOps, Math.min(outputOps, tempOps));
               this.feed.setFill(this.feed.getFill() - step.amountReq * ops);
               this.steam.setFill(this.steam.getFill() + step.amountProduced * ops);
               this.heat = this.heat - step.heatReq * ops / TU_PER_DEGREE * trait.getEfficiency(FT_Heatable.HeatingType.HEATEXCHANGER);
            }

            if (eff <= 0.0) {
               this.feed.setTankType(Fluids.NONE);
               this.steam.setTankType(Fluids.NONE);
            }
         } else {
            this.feed.setTankType(Fluids.NONE);
            this.steam.setTankType(Fluids.NONE);
         }
      }

      super.updateEntity();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.feed.readFromNBT(nbt, "feed");
      this.steam.readFromNBT(nbt, "steam");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.feed.writeToNBT(nbt, "feed");
      this.steam.writeToNBT(nbt, "steam");
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.feed.serialize(buf);
      this.steam.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.feed.deserialize(buf);
      this.steam.deserialize(buf);
   }

   @Override
   public void onMelt(int reduce) {
      int count = 1 + this.worldObj.rand.nextInt(2);

      for (int i = 0; i < count; i++) {
         this.spawnDebris(EntityRBMKDebris.DebrisType.BLANK);
      }

      super.onMelt(reduce);
   }

   @Override
   public TileEntityRBMKConsole.ColumnType getConsoleType() {
      return TileEntityRBMKConsole.ColumnType.HEATEX;
   }

   @Override
   public NBTTagCompound getNBTForConsole() {
      NBTTagCompound data = new NBTTagCompound();
      data.setInteger("water", this.feed.getFill());
      data.setInteger("maxWater", this.feed.getMaxFill());
      data.setInteger("steam", this.steam.getFill());
      data.setInteger("maxSteam", this.steam.getMaxFill());
      data.setShort("type", (short)this.feed.getTankType().getID());
      data.setShort("hottype", (short)this.steam.getTankType().getID());
      return data;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.feed, this.steam};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.steam};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.feed};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_heater";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getHeat(Context context, Arguments args) {
      return new Object[]{this.heat};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFill(Context context, Arguments args) {
      return new Object[]{this.feed.getFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFillMax(Context context, Arguments args) {
      return new Object[]{this.feed.getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getExport(Context context, Arguments args) {
      return new Object[]{this.steam.getFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getExportMax(Context context, Arguments args) {
      return new Object[]{this.steam.getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFillType(Context context, Arguments args) {
      return new Object[]{this.feed.getTankType().getName()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getExportType(Context context, Arguments args) {
      return new Object[]{this.steam.getTankType().getName()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         this.heat,
         this.feed.getFill(),
         this.feed.getMaxFill(),
         this.steam.getFill(),
         this.steam.getMaxFill(),
         this.feed.getTankType().getName(),
         this.steam.getTankType().getName(),
         this.xCoord,
         this.yCoord,
         this.zCoord
      };
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCoordinates(Context context, Arguments args) {
      return new Object[]{this.xCoord, this.yCoord, this.zCoord};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerRBMKHeater(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIRBMKHeater(player.inventory, this);
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:in", "VAL:out"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:in".equals(name)) {
         return "" + this.feed.getFill();
      } else {
         return "VAL:out".equals(name) ? "" + this.steam.getFill() : null;
      }
   }
}
