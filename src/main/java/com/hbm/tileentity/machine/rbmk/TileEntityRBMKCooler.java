package com.hbm.tileentity.machine.rbmk;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.module.portmanager.ModulePortManFluidAdaptive;
import com.hbm.util.Compat;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityRBMKCooler extends TileEntityRBMKBase implements IFluidStandardTransceiverMK2, SimpleComponent, CompatHandler.OCComponent {
   protected int timer = 0;
   private FluidTank[] tanks;
   protected TileEntityRBMKBase[] neighborCache = new TileEntityRBMKBase[25];
   protected ModulePortManFluidAdaptive ports;

   public TileEntityRBMKCooler() {
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.PERFLUOROMETHYL_COLD, 4000);
      this.tanks[1] = new FluidTank(Fluids.PERFLUOROMETHYL, 4000);
      this.ports = new ModulePortManFluidAdaptive(this).setInputTanks(this.tanks[0]).setOutputTanks(this.tanks[1]);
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
         if (this.timer <= 0) {
            this.timer = 60;

            for (int i = 0; i < 25; i++) {
               int x = this.xCoord - 2 + i / 5;
               int z = this.zCoord - 2 + i % 5;
               TileEntity tile = Compat.getTileStandard(this.worldObj, x, this.yCoord, z);
               if (tile instanceof TileEntityRBMKBase) {
                  this.neighborCache[i] = (TileEntityRBMKBase)tile;
               } else {
                  this.neighborCache[i] = null;
               }
            }
         } else {
            this.timer--;
         }

         if (this.tanks[0].getFill() >= 50 && this.tanks[1].getMaxFill() - this.tanks[1].getFill() >= 50) {
            this.tanks[0].setFill(this.tanks[0].getFill() - 50);
            this.tanks[1].setFill(this.tanks[1].getFill() + 50);

            for (TileEntityRBMKBase neighbor : this.neighborCache) {
               if (neighbor != null) {
                  neighbor.heat -= 200.0;
                  if (neighbor.heat < 20.0) {
                     neighbor.heat = 20.0;
                  }
               }
            }
         }
      }

      super.updateEntity();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "t0");
      this.tanks[1].readFromNBT(nbt, "t1");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "t0");
      this.tanks[1].writeToNBT(nbt, "t1");
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   @Override
   public TileEntityRBMKConsole.ColumnType getConsoleType() {
      return TileEntityRBMKConsole.ColumnType.COOLER;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1]};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_cooler";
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
   public Object[] getCoolant(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getFill(), this.tanks[0].getMaxFill(), this.tanks[1].getFill(), this.tanks[1].getMaxFill()};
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

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         this.heat,
         this.tanks[0].getFill(),
         this.tanks[0].getMaxFill(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill(),
         this.xCoord,
         this.yCoord,
         this.zCoord
      };
   }
}
